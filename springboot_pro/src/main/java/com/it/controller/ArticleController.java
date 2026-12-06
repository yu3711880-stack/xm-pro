package com.it.controller;

import com.github.pagehelper.PageInfo;
import com.it.common.Result;
import com.it.entity.Article;
import com.it.service.ArticleService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 文章管理接口（管理员专用）
 * <p>
 * AuthInterceptor 已把 /article/** 拦成 ADMIN，员工访问会 403。
 * 管理员的职责只有「查看 + 审核」：
 * - 没有新增 / 编辑 / 删除接口，管理员不能自己写文章、也不能改别人的文章；
 * - 审核操作见 /review：通过 = status 1，驳回 = status 2（必须填原因）。
 * 员工的写稿、改稿、删稿全部走 /myArticle，由 MyArticleController 按 Token 里的 authorId 限定归属。
 */
@RestController
@RequestMapping("/article")
public class ArticleController {
    @Resource
    private ArticleService articleService;

    /**
     * 审核：status=1 通过（写发布时间），status=2 驳回（必须带 reason）
     */
    @PutMapping("/review")
    public Result review(@RequestBody Article article) {
        articleService.review(article.getId(), article.getStatus(), article.getReason());
        return Result.success();
    }

    /**
     * 待审核数量：文章管理页顶部提醒用
     */
    @GetMapping("/pendingCount")
    public Result pendingCount() {
        return Result.success(articleService.countByStatus(0));
    }

    /**
     * 查询所有
     */
    @GetMapping("/selectAll")
    public Result selectAll(Article article) {
        List<Article> list = articleService.selectAll(article);
        return Result.success(list);
    }

    /**
     * 查询单个
     */
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        Article article = articleService.selectById(id);
        return Result.success(article);
    }

    /**
     * 分页查询数据
     * pageNum:当前页码；pageSize:每页的个数
     */
    @GetMapping("/selectPage")
    public Result selectPage(Article article,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "5") Integer pageSize) {
        PageInfo<Article> pageInfo = articleService.selectPage(article, pageNum, pageSize);
        return Result.success(pageInfo);
    }

}
