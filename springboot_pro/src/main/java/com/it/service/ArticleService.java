package com.it.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import cn.hutool.core.util.StrUtil;
import com.it.common.ContentSafetyChecker;
import com.it.common.HtmlSanitizer;
import com.it.common.RedisKeys;
import com.it.entity.Article;
import com.it.exception.CustomException;
import com.it.mapper.ArticleMapper;
import jakarta.annotation.Resource;
import org.jsoup.Jsoup;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 文章业务
 * <p>
 * 状态：0 待审核 / 1 已通过 / 2 已驳回
 * 管理员只负责审核，不写文章；文章由员工投稿产生。
 */
@Service
public class ArticleService {

    private static final Logger log = LoggerFactory.getLogger(ArticleService.class);

    public static final int PENDING = 0;
    public static final int APPROVED = 1;
    public static final int REJECTED = 2;

    /** 基础内容校验的边界值：前端 MyArticle.vue 用同一套数字，改了记得两边一起改 */
    private static final int TITLE_MIN = 2;
    private static final int TITLE_MAX = 100;
    private static final int DESC_MAX = 200;
    private static final int CONTENT_MIN_TEXT = 20;
    private static final int CONTENT_MAX_HTML = 50000;

    @Resource
    private ArticleMapper articleMapper;

    @Resource
    private HtmlSanitizer htmlSanitizer;

    @Resource
    private ContentSafetyChecker contentSafetyChecker;

    @Resource
    private StringRedisTemplate redis;

    /** 同一员工两次投稿的最小间隔（秒），默认 60 */
    @Value("${article.submit-interval-seconds:60}")
    private long submitIntervalSeconds;

    /** 同一员工每天最多投稿篇数，默认 5 */
    @Value("${article.submit-daily-limit:5}")
    private long submitDailyLimit;

    /** 重复投稿检测窗口（分钟），默认 5 */
    @Value("${article.duplicate-window-minutes:5}")
    private long duplicateWindowMinutes;

    /** 重复判定阈值：标题和正文的相似度都达到该值才判重，默认 0.85 */
    @Value("${article.duplicate-threshold:0.85}")
    private double duplicateThreshold;

    public List<Article> selectAll(Article article) {
        return articleMapper.selectAll(article);
    }

    /** 文章总数（首页统计卡用，不查 content） */
    public Integer countAll() {
        return articleMapper.countAll();
    }

    public Integer countByStatus(Integer status) {
        return articleMapper.countByStatus(status);
    }

    /** 最新 N 篇已发布的文章（首页用，不含 content） */
    public List<Article> selectLatest(Integer limit) {
        return articleMapper.selectLatest(limit);
    }

    public Article selectById(Integer id) {
        return articleMapper.selectById(id);
    }

    /**
     * 员工投稿：进入待审核，发布时间留空，等审核通过再写
     * <p>
     * 入口顺序：基础校验（含敏感词） → 重复投稿检测 → 1 分钟间隔锁 → 每日上限 → 写库。
     * 前两步只读不写，失败不占用频率；写库失败会释放间隔锁，避免用户改完要干等一分钟。
     *
     * @return 内容风险提示（联系方式/外链等），没有则为 null；不影响投稿成功，只给前端提示 + 管理员标记
     */
    public String submit(Article article, Integer authorId, String authorName) {
        validateAndClean(article);
        // 联系方式/外链只提示不拦截：提示给作者，同时随文章入库让管理员重点审核
        String riskTip = contentSafetyChecker.detectContact(
                article.getTitle(), article.getDescription(), plainText(article.getContent()));
        article.setRiskTip(riskTip);
        checkDuplicate(article, authorId);

        String lockKey = RedisKeys.ARTICLE_SUBMIT_LOCK + authorId;
        if (!acquireSubmitLock(lockKey)) {
            throw new CustomException("500", "投稿太频繁，每 " + submitIntervalSeconds + " 秒只能提交一篇，请稍后再试");
        }
        try {
            checkDailyLimit(authorId);

            article.setId(null);
            article.setStatus(PENDING);
            article.setTime(null);
            article.setCreateTime(LocalDateTime.now());
            article.setAuthorId(authorId);
            article.setAuthorName(StrUtil.isBlank(authorName) ? ("员工" + authorId) : authorName);
            article.setReason(null);
            article.setReviewTime(null);
            articleMapper.insert(article);
            recordDailySubmit(authorId);
            return riskTip;
        } catch (RuntimeException e) {
            // 校验或写库失败不占用这一分钟，用户可以改完马上重试
            releaseSubmitLock(lockKey);
            throw e;
        }
    }

    /** 员工改稿：只能改自己的，且只有待审核 / 已驳回可改，改完回到待审核 */
    public String updateMine(Article article, Integer authorId) {
        Article db = articleMapper.selectById(article.getId());
        if (db == null) {
            throw new CustomException("500", "文章不存在");
        }
        if (db.getAuthorId() == null || !db.getAuthorId().equals(authorId)) {
            throw new CustomException("500", "只能修改自己的文章");
        }
        if (db.getStatus() != null && db.getStatus() == APPROVED) {
            throw new CustomException("500", "文章已发布，如需修改请联系管理员");
        }
        // 改稿同样走完整校验 + 清洗：否则“先投干净稿通过、再改稿塞脚本”就绕过了投稿时的过滤
        validateAndClean(article);
        String riskTip = contentSafetyChecker.detectContact(
                article.getTitle(), article.getDescription(), plainText(article.getContent()));
        article.setRiskTip(riskTip);
        article.setAuthorId(authorId);
        int rows = articleMapper.updateMine(article);
        if (rows == 0) {
            throw new CustomException("500", "文章状态已变化，请刷新后重试");
        }
        return riskTip;
    }

    /** 员工删自己的稿：只有待审核 / 已驳回能删 */
    public void deleteMine(Integer id, Integer authorId) {
        int rows = articleMapper.deleteMine(id, authorId);
        if (rows == 0) {
            throw new CustomException("500", "只能删除自己待审核或已驳回的文章");
        }
    }

    /** 管理员审核 */
    public void review(Integer id, Integer status, String reason) {
        Article db = articleMapper.selectById(id);
        if (db == null) {
            throw new CustomException("500", "文章不存在");
        }
        LocalDateTime now = LocalDateTime.now();
        if (status == null) {
            throw new CustomException("500", "非法的审核状态");
        }
        if (status == APPROVED) {
            articleMapper.approve(id, now);
        } else if (status == REJECTED) {
            if (StrUtil.isBlank(reason)) {
                throw new CustomException("500", "请填写驳回原因");
            }
            articleMapper.reject(id, reason.trim(), now);
        } else {
            throw new CustomException("500", "非法的审核状态");
        }
    }

    public PageInfo<Article> selectPage(Article article, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Article> list = articleMapper.selectAll(article);
        return PageInfo.of(list);
    }

    public Integer selectCountByDate(String date) {
        return articleMapper.selectCountByDate(date);
    }

    // ------------------------------------------------------------------
    // 基础内容校验 + XSS 清洗（投稿、改稿共用）
    // ------------------------------------------------------------------

    /**
     * 校验必填项、长度、正文有效字数，同时对富文本做 XSS 白名单清洗。
     * 清洗结果直接回写到 article，后面写库用的就是干净内容。
     */
    private void validateAndClean(Article article) {
        String title = StrUtil.trimToEmpty(article.getTitle());
        if (title.isEmpty()) {
            throw new CustomException("500", "请填写标题");
        }
        if (title.length() < TITLE_MIN) {
            throw new CustomException("500", "标题至少 " + TITLE_MIN + " 个字");
        }
        if (title.length() > TITLE_MAX) {
            throw new CustomException("500", "标题不能超过 " + TITLE_MAX + " 个字");
        }
        if (title.contains("\n") || title.contains("\r")) {
            title = title.replaceAll("[\\r\\n]+", " ").trim();
        }

        String description = StrUtil.trimToEmpty(article.getDescription());
        if (description.isEmpty()) {
            throw new CustomException("500", "请填写简介");
        }
        if (description.length() > DESC_MAX) {
            throw new CustomException("500", "简介不能超过 " + DESC_MAX + " 个字");
        }

        String content = htmlSanitizer.clean(article.getContent());
        if (StrUtil.isBlank(content)) {
            throw new CustomException("500", "请填写内容");
        }
        if (content.length() > CONTENT_MAX_HTML) {
            throw new CustomException("500", "正文内容过长（最多约 5 万个字符），请精简后再提交");
        }
        // 富文本编辑器清空后留下的 <p><br></p> 不是 null，要转纯文本去空白后再判断有没有实质内容
        String plain = Jsoup.parse(content).text().replaceAll("[\\s\\u00A0\\u3000]+", "");
        if (plain.length() < CONTENT_MIN_TEXT) {
            throw new CustomException("500", "正文至少需要 " + CONTENT_MIN_TEXT + " 个字");
        }
        // 敏感词在纯文本上匹配：命中直接拒绝，空格/标点变形也能拦（见 ContentSafetyChecker）
        contentSafetyChecker.checkSensitive(title, description, plain);

        String img = StrUtil.trimToEmpty(article.getImg());
        if (!img.isEmpty()) {
            if (img.length() > 255) {
                throw new CustomException("500", "封面地址过长");
            }
            if (!img.startsWith("http://") && !img.startsWith("https://")) {
                throw new CustomException("500", "封面地址格式不正确，请重新上传封面");
            }
        } else {
            img = null;
        }

        article.setTitle(title);
        article.setDescription(description);
        article.setContent(content);
        article.setImg(img);
    }

    // ------------------------------------------------------------------
    // 投稿频率控制（Redis）
    // ------------------------------------------------------------------

    /**
     * 1 分钟间隔锁：SETNX + TTL，成功才说明这一分钟还没投过。
     * 手抖连点时第二次请求会直接失败，不会写进两条。
     * Redis 故障时放行（限流是防刷，不能影响正常投稿）。
     */
    private boolean acquireSubmitLock(String lockKey) {
        try {
            return Boolean.TRUE.equals(redis.opsForValue()
                    .setIfAbsent(lockKey, "1", Duration.ofSeconds(Math.max(1, submitIntervalSeconds))));
        } catch (Exception e) {
            log.warn("投稿间隔锁获取失败（{}），本次不拦截：{}", lockKey, e.getMessage());
            return true;
        }
    }

    private void releaseSubmitLock(String lockKey) {
        try {
            redis.delete(lockKey);
        } catch (Exception e) {
            log.warn("释放投稿间隔锁失败（{}）：{}", lockKey, e.getMessage());
        }
    }

    private String dayKey(Integer authorId) {
        return RedisKeys.ARTICLE_SUBMIT_DAY + authorId + ":" + LocalDate.now();
    }

    private void checkDailyLimit(Integer authorId) {
        try {
            String value = redis.opsForValue().get(dayKey(authorId));
            long used = StrUtil.isBlank(value) ? 0 : Long.parseLong(value.trim());
            if (used >= submitDailyLimit) {
                throw new CustomException("500", "今日投稿已达上限（" + submitDailyLimit + " 篇），请明天再试");
            }
        } catch (CustomException e) {
            throw e;
        } catch (Exception e) {
            log.warn("读取每日投稿计数失败（authorId={}），本次不拦截：{}", authorId, e.getMessage());
        }
    }

    private void recordDailySubmit(Integer authorId) {
        try {
            String key = dayKey(authorId);
            Long count = redis.opsForValue().increment(key);
            // 第一次计数时设 TTL 到当天 24 点，跨天 key 自然换新，不用写清理任务
            if (count != null && count == 1L) {
                long seconds = Duration.between(LocalDateTime.now(),
                        LocalDate.now().plusDays(1).atStartOfDay()).getSeconds();
                redis.expire(key, Duration.ofSeconds(Math.max(60, seconds)));
            }
        } catch (Exception e) {
            log.warn("记录每日投稿计数失败（authorId={}）：{}", authorId, e.getMessage());
        }
    }

    // ------------------------------------------------------------------
    // 重复投稿检测：窗口期内（默认 5 分钟）标题和正文都高度相似就拒绝
    // ------------------------------------------------------------------

    private void checkDuplicate(Article article, Integer authorId) {
        if (duplicateWindowMinutes <= 0) {
            return;
        }
        List<Article> recent;
        try {
            recent = articleMapper.selectRecentByAuthor(authorId,
                    LocalDateTime.now().minusMinutes(duplicateWindowMinutes));
        } catch (Exception e) {
            log.warn("查询近期投稿失败，跳过重复检测：{}", e.getMessage());
            return;
        }
        if (recent == null || recent.isEmpty()) {
            return;
        }

        String title = normalize(article.getTitle());
        String body = normalize(plainText(article.getContent()));
        for (Article old : recent) {
            double titleSim = dice(title, normalize(old.getTitle()));
            if (titleSim < duplicateThreshold) {
                continue;
            }
            double bodySim = dice(body, normalize(plainText(old.getContent())));
            if (bodySim >= duplicateThreshold) {
                throw new CustomException("500",
                        "与 " + duplicateWindowMinutes + " 分钟内提交的《" + old.getTitle() + "》高度重复，请勿重复投稿");
            }
        }
    }

    private static String plainText(String html) {
        return html == null ? "" : Jsoup.parse(html).text();
    }

    /** 只保留文字和数字，去掉空白、标点，再转小写：标点/空格的小改动不该影响判重 */
    private static String normalize(String s) {
        return s == null ? "" : s.replaceAll("[^\\p{L}\\p{N}]", "").toLowerCase();
    }

    /**
     * 字符二元组 Dice 系数：2 * 共同二元组数 / (A 的二元组数 + B 的二元组数)，取值 0~1。
     * 中文不依赖分词，对加一两个字、改标点这类小改动比较稳定；完全相同直接返回 1。
     */
    private static double dice(String a, String b) {
        if (a.equals(b)) {
            return 1.0;
        }
        if (a.isEmpty() || b.isEmpty()) {
            return 0.0;
        }
        Set<String> sa = bigrams(a);
        Set<String> sb = bigrams(b);
        int common = 0;
        for (String g : sa) {
            if (sb.contains(g)) {
                common++;
            }
        }
        return 2.0 * common / (sa.size() + sb.size());
    }

    private static Set<String> bigrams(String s) {
        Set<String> set = new HashSet<>();
        if (s.length() == 1) {
            set.add(s);
            return set;
        }
        for (int i = 0; i < s.length() - 1; i++) {
            set.add(s.substring(i, i + 2));
        }
        return set;
    }
}
