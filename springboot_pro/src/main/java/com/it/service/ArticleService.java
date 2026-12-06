package com.it.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import cn.hutool.core.util.StrUtil;
import com.it.common.HtmlSanitizer;
import com.it.entity.Article;
import com.it.exception.CustomException;
import com.it.mapper.ArticleMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 文章业务
 * <p>
 * 状态：0 待审核 / 1 已通过 / 2 已驳回
 * 管理员只负责审核，不写文章；文章由员工投稿产生。
 */
@Service
public class ArticleService {

    public static final int PENDING = 0;
    public static final int APPROVED = 1;
    public static final int REJECTED = 2;

    @Resource
    private ArticleMapper articleMapper;

    @Resource
    private HtmlSanitizer htmlSanitizer;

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

    /** 员工投稿：进入待审核，发布时间留空，等审核通过再写 */
    public void submit(Article article, Integer authorId, String authorName) {
        article.setId(null);
        article.setStatus(PENDING);
        article.setTime(null);
        article.setCreateTime(LocalDateTime.now());
        article.setAuthorId(authorId);
        article.setAuthorName(StrUtil.isBlank(authorName) ? ("员工" + authorId) : authorName);
        article.setReason(null);
        article.setReviewTime(null);
        // 入口处清洗：只留排版标签，脚本/事件属性一律删掉（防存储型 XSS）
        article.setContent(htmlSanitizer.clean(article.getContent()));
        articleMapper.insert(article);
    }

    /** 员工改稿：只能改自己的，且只有待审核 / 已驳回可改，改完回到待审核 */
    public void updateMine(Article article, Integer authorId) {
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
        article.setAuthorId(authorId);
        // 改稿同样要清洗：否则“先投干净稿通过、再改稿塞脚本”就绕过了投稿时的过滤
        article.setContent(htmlSanitizer.clean(article.getContent()));
        int rows = articleMapper.updateMine(article);
        if (rows == 0) {
            throw new CustomException("500", "文章状态已变化，请刷新后重试");
        }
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
}
