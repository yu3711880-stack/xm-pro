package com.it.service;

import cn.hutool.core.util.StrUtil;
import com.it.common.RedisKeys;
import com.it.entity.Article;
import com.it.mapper.ArticleMapper;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.IsoFields;
import java.util.*;

/**
 * 文章阅读量 + 本周热榜
 * <p>
 * 为什么放 Redis：
 * 阅读是高频写、低频读的场景。每次打开文章就 UPDATE 一次 MySQL，点击量一大就是
 * 成千上万条只改一个数字的 update，数据库扛不住也没必要扛。
 * 所以这里让 Redis 先攒着（INCR 是原子操作，并发不会算错），定时任务每分钟合并回数据库。
 * <p>
 * 两个 key 分工：
 * - article:pv:{id}      -> 还没刷库的阅读增量（计数器）
 * - article:rank:week:{年-周} -> 本周热榜（ZSet，member 是文章 id，score 是本周阅读次数）
 */
@Service
public class ArticlePvService {

    private static final Logger log = LoggerFactory.getLogger(ArticlePvService.class);

    /** 热榜 key 的存活时间：留 8 天，跨周后旧榜自然消失，不用写清榜任务 */
    private static final Duration RANK_TTL = Duration.ofDays(8);

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    /**
     * 取增量：GET + DEL + SREM 必须是一个原子操作。
     * 如果先 GET 再单独 DEL，中间刚好来一个新的阅读（INCR 建了新 key），那个 DEL 会把它一起删掉 —— 阅读量就丢了。
     */
    private static final DefaultRedisScript<Long> TAKE_DELTA = new DefaultRedisScript<>(
            "local v = redis.call('get', KEYS[1]); " +
                    "redis.call('del', KEYS[1]); " +
                    "redis.call('srem', KEYS[2], ARGV[1]); " +
                    "if v then return tonumber(v) end; " +
                    "return 0",
            Long.class);

    @Resource
    private StringRedisTemplate redis;

    @Resource
    private ArticleMapper articleMapper;

    /** 同一账号对同一篇文章的去重窗口（分钟）；0 表示不去重，方便本地连续测试 */
    @Value("${article.pv-dedup-minutes:10}")
    private long dedupMinutes;

    /**
     * 记录一次阅读，返回这篇文章在 Redis 里累计的「未刷库增量」。
     * 页面上的实时阅读量 = 数据库里的 pv + 这个返回值。
     *
     * @param userId 当前登录人，用于防刷；同一人短时间内重复打开同一篇只算一次
     */
    public long recordView(Integer articleId, Integer userId) {
        try {
            boolean counted;
            if (dedupMinutes <= 0) {
                counted = true;
            } else {
                // SETNX + EX：只有第一次能写成功，天然就是"这个窗口内还没看过"
                String lockKey = RedisKeys.ARTICLE_PV_LOCK + articleId + ":" + userId;
                counted = Boolean.TRUE.equals(redis.opsForValue()
                        .setIfAbsent(lockKey, "1", Duration.ofMinutes(dedupMinutes)));
            }
            if (counted) {
                redis.opsForValue().increment(RedisKeys.ARTICLE_PV + articleId);
                // 登记到待刷库集合，定时任务只处理这些 id，不用全表扫
                redis.opsForSet().add(RedisKeys.ARTICLE_PV_DIRTY, String.valueOf(articleId));
                bumpRank(articleId);
            }
            return readDelta(articleId);
        } catch (Exception e) {
            // Redis 挂了也要能看文章：阅读量少算一次是小事，页面打不开才是大事
            log.warn("记录阅读量失败（articleId={}）：{}", articleId, e.getMessage());
            return 0;
        }
    }

    /**
     * 本周热榜：取 ZSet 里本周被读过的文章，回表拿到标题等信息后按规则排序再截断。
     * 排序规则：本周阅读次数降序 → 历史总阅读量降序 → 发布时间降序 → id 升序兜底。
     * 取的是整个 ZSet（只含本周有阅读的文章，规模可控），避免只取前 N 名时截断到同分边界漏掉本该上榜的文章。
     * 返回的是 LinkedHashMap 列表（和 /overview 的风格保持一致，前端拿来直接渲染）。
     */
    public List<Map<String, Object>> hot(int limit) {
        List<Map<String, Object>> result = new ArrayList<>();
        if (limit <= 0) {
            return result;
        }
        try {
            Set<ZSetOperations.TypedTuple<String>> tuples =
                    redis.opsForZSet().reverseRangeWithScores(weekKey(), 0, -1);
            if (tuples == null || tuples.isEmpty()) {
                return result;
            }

            List<Integer> ids = new ArrayList<>();
            Map<Integer, Long> weekPv = new HashMap<>();
            for (ZSetOperations.TypedTuple<String> tuple : tuples) {
                if (StrUtil.isBlank(tuple.getValue())) {
                    continue;
                }
                Integer id = Integer.valueOf(tuple.getValue());
                ids.add(id);
                weekPv.put(id, tuple.getScore() == null ? 0L : tuple.getScore().longValue());
            }
            if (ids.isEmpty()) {
                return result;
            }

            // 一次回表查完；只认已发布的，改回待审核/被驳回的文章即使还在榜里也不展示
            Map<Integer, Article> byId = new HashMap<>();
            for (Article article : articleMapper.selectApprovedByIds(ids)) {
                byId.put(article.getId(), article);
            }

            List<Article> candidates = new ArrayList<>();
            for (Integer id : ids) {
                Article article = byId.get(id);
                if (article != null) {
                    candidates.add(article);
                }
            }

            candidates.sort((a, b) -> {
                // 1. 本周阅读次数降序
                int cmp = Long.compare(weekPv.getOrDefault(b.getId(), 0L), weekPv.getOrDefault(a.getId(), 0L));
                if (cmp != 0) {
                    return cmp;
                }
                // 2. 历史总阅读量降序
                long pvA = a.getPv() == null ? 0L : a.getPv();
                long pvB = b.getPv() == null ? 0L : b.getPv();
                cmp = Long.compare(pvB, pvA);
                if (cmp != 0) {
                    return cmp;
                }
                // 3. 发布时间降序，新文章优先（没有发布时间的排后面）
                if (a.getTime() != null && b.getTime() != null) {
                    cmp = b.getTime().compareTo(a.getTime());
                } else if (a.getTime() != null) {
                    cmp = -1;
                } else if (b.getTime() != null) {
                    cmp = 1;
                } else {
                    cmp = 0;
                }
                if (cmp != 0) {
                    return cmp;
                }
                // 4. id 升序兜底，保证结果完全确定
                return Integer.compare(a.getId(), b.getId());
            });

            int rank = 0;
            for (Article article : candidates) {
                if (rank >= limit) {
                    break;
                }
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("rank", ++rank);
                item.put("id", article.getId());
                item.put("title", article.getTitle());
                item.put("img", article.getImg());
                item.put("description", article.getDescription());
                item.put("authorName", article.getAuthorName());
                item.put("time", article.getTime() == null ? "" : article.getTime().format(TIME_FMT));
                item.put("weekPv", weekPv.getOrDefault(article.getId(), 0L));
                item.put("pv", article.getPv() == null ? 0L : article.getPv());
                result.add(item);
            }
        } catch (Exception e) {
            // 热榜只是锦上添花，Redis 出问题时返回空列表，首页其余部分照常显示
            log.warn("读取本周热榜失败：{}", e.getMessage());
        }
        return result;
    }

    /**
     * 把 Redis 里攒的阅读增量合并回 MySQL，返回成功结算的文章数。
     * 由 ArticlePvTask 每分钟调用一次。
     */
    public int flush() {
        Set<String> dirty;
        try {
            dirty = redis.opsForSet().members(RedisKeys.ARTICLE_PV_DIRTY);
        } catch (Exception e) {
            log.warn("读取待刷库集合失败：{}", e.getMessage());
            return 0;
        }
        if (dirty == null || dirty.isEmpty()) {
            return 0;
        }

        int settled = 0;
        for (String idStr : dirty) {
            Integer id;
            try {
                id = Integer.valueOf(idStr);
            } catch (NumberFormatException e) {
                redis.opsForSet().remove(RedisKeys.ARTICLE_PV_DIRTY, idStr);
                continue;
            }

            Long delta;
            try {
                delta = redis.execute(TAKE_DELTA,
                        List.of(RedisKeys.ARTICLE_PV + id, RedisKeys.ARTICLE_PV_DIRTY), idStr);
            } catch (Exception e) {
                log.warn("取出阅读增量失败（articleId={}）：{}", id, e.getMessage());
                continue;
            }
            if (delta == null || delta <= 0) {
                continue;
            }

            try {
                if (articleMapper.increasePv(id, delta) == 0) {
                    log.debug("文章 {} 已不存在，丢弃 {} 次阅读", id, delta);
                    continue;
                }
                settled++;
            } catch (Exception e) {
                // 写库失败就把增量还回去，下个周期再试：阅读量宁可晚一点，也不能凭空少
                log.error("阅读量刷库失败（articleId={}, delta={}）：{}", id, delta, e.getMessage());
                try {
                    redis.opsForValue().increment(RedisKeys.ARTICLE_PV + id, delta);
                    redis.opsForSet().add(RedisKeys.ARTICLE_PV_DIRTY, idStr);
                } catch (Exception ignore) {
                    log.error("增量回滚失败（articleId={}, delta={}），这次阅读会丢", id, delta);
                }
            }
        }
        return settled;
    }

    /** 本周热榜的 key：ISO 周（周一为起点），跨周自动换新 key */
    public String weekKey() {
        LocalDate today = LocalDate.now();
        int year = today.get(IsoFields.WEEK_BASED_YEAR);
        int week = today.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR);
        return RedisKeys.ARTICLE_RANK_WEEK + year + "-W" + String.format("%02d", week);
    }

    /** 给本周热榜加分；第一次写这个 key 时顺手设过期 */
    private void bumpRank(Integer articleId) {
        String key = weekKey();
        Double score = redis.opsForZSet().incrementScore(key, String.valueOf(articleId), 1);
        // score 正好等于 1 说明是本周第一条阅读，此时设 TTL 即可，不用每次都查过期时间
        if (score != null && score == 1.0d) {
            redis.expire(key, RANK_TTL);
        }
    }

    /** 读 Redis 里的未刷库增量，失败当作 0 */
    private long readDelta(Integer articleId) {
        try {
            String value = redis.opsForValue().get(RedisKeys.ARTICLE_PV + articleId);
            return StrUtil.isBlank(value) ? 0 : Long.parseLong(value.trim());
        } catch (Exception e) {
            return 0;
        }
    }
}
