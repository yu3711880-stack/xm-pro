package com.it.controller;

import com.github.pagehelper.PageInfo;
import com.it.common.Result;
import com.it.entity.Article;
import com.it.exception.CustomException;
import com.it.service.ArticlePvService;
import com.it.service.ArticleService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 文章阅读接口（管理员、员工都能访问）
 *
 * <p>
 * 路径用 /post 而不是 /article，是因为 /article 在 AuthInterceptor 里被整体限成 ADMIN。
 * 读文章这件事两种角色都应该能做，所以单独开一组：
 * - GET /post/selectPage 已发布文章列表（强制 status=1）
 * - GET /post/detail/{id} 详情，同时 +1 阅读量
 * - GET /post/hot         本周热榜（Redis ZSet）
 * <p>
 * 待审核、已驳回的稿子不在这里出现，它们只能在「我的文章」或管理员审核列表里看。
 */
@RestController
@RequestMapping("/post")
public class PostController {

    @Resource
    private ArticleService articleService;

    @Resource
    private ArticlePvService articlePvService;

    /** 已发布文章分页：员工浏览、管理员也可以用来预览发布后的样子 */
    @GetMapping("/selectPage")
    public Result selectPage(Article article,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "8") Integer pageSize) {
        // 不管前端传什么，这里只允许看已发布的；同时忽略 authorId，免得被用来翻别人的草稿
        article.setStatus(ArticleService.APPROVED);
        article.setAuthorId(null);
        PageInfo<Article> pageInfo = articleService.selectPage(article, pageNum, pageSize);
        return Result.success(pageInfo);
    }

    /**
     * 文章详情：只有已发布的能看，同时记录一次阅读。
     * 返回的 pv 是「库里已结算的 + Redis 里还没刷库的」，刚看完这一次也能立刻看到数字变化。
     */
    @GetMapping("/detail/{id}")
    public Result detail(@PathVariable Integer id, @RequestAttribute("authId") Integer authId) {
        Article article = articleService.selectById(id);
        if (article == null || article.getStatus() == null || article.getStatus() != ArticleService.APPROVED) {
            throw new CustomException("500", "文章不存在或尚未发布");
        }
        long delta = articlePvService.recordView(id, authId);
        article.setPv((article.getPv() == null ? 0L : article.getPv()) + delta);
        return Result.success(article);
    }

    /** 本周热榜；limit 做上限保护，避免前端传个 10000 把整张表拉出来 */
    @GetMapping("/hot")
    public Result hot(@RequestParam(defaultValue = "8") Integer limit) {
        int size = Math.min(Math.max(limit, 1), 20);
        List<Map<String, Object>> list = articlePvService.hot(size);
        return Result.success(list);
    }
}
