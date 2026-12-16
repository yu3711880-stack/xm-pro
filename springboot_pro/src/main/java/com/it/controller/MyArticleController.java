package com.it.controller;

import com.github.pagehelper.PageInfo;
import cn.hutool.core.util.StrUtil;
import com.it.common.Result;
import com.it.entity.Article;
import com.it.exception.CustomException;
import com.it.service.ArticleService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

/**
 * 员工投稿接口
 * <p>
 * 路径故意和 /article 分开：/article 下全是 ADMIN 专属接口，员工调用会 403。
 * 这里所有查询都强制按 Token 里的 authorId 过滤，前端传什么 authorId 都不作数。
 */
@RestController
@RequestMapping("/myArticle")
public class MyArticleController {

    @Resource
    private ArticleService articleService;

    /** 我的文章分页（只能看到自己的） */
    @GetMapping("/selectPage")
    public Result selectPage(Article article,
                             @RequestAttribute("authId") Integer authId,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "8") Integer pageSize) {
        article.setAuthorId(authId);
        PageInfo<Article> pageInfo = articleService.selectPage(article, pageNum, pageSize);
        return Result.success(pageInfo);
    }

    /** 查看自己的某篇文章（编辑回显用，带 content） */
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id, @RequestAttribute("authId") Integer authId) {
        Article article = articleService.selectById(id);
        if (article == null) {
            throw new CustomException("500", "文章不存在");
        }
        if (article.getAuthorId() == null || !article.getAuthorId().equals(authId)) {
            throw new CustomException("500", "只能查看自己的文章");
        }
        return Result.success(article);
    }

    /** 提交新文章：进入待审核；若检测到联系方式/外链，data 里带回风险提示（不影响提交成功） */
    @PostMapping("/add")
    public Result add(@RequestBody Article article,
                      @RequestAttribute("authId") Integer authId,
                      @RequestAttribute(value = "authName", required = false) String authName) {
        String riskTip = articleService.submit(article, authId, authName);
        return StrUtil.isBlank(riskTip) ? Result.success() : Result.success(riskTip);
    }

    /** 修改自己的文章：改完重新进入待审核；同样返回风险提示 */
    @PutMapping("/update")
    public Result update(@RequestBody Article article, @RequestAttribute("authId") Integer authId) {
        String riskTip = articleService.updateMine(article, authId);
        return StrUtil.isBlank(riskTip) ? Result.success() : Result.success(riskTip);
    }

    /** 删除自己的文章：只有待审核 / 已驳回能删 */
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id, @RequestAttribute("authId") Integer authId) {
        articleService.deleteMine(id, authId);
        return Result.success();
    }
}
