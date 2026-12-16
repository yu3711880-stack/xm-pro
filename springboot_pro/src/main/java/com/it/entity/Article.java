package com.it.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Article {
    private Integer id;
    private String title;
    private String img;
    private String description;
    private String content;

    /** 投稿时间：谁在什么时候提交的，后台列表按它排序展示 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /** 发布时间：审核通过后才有值，待审核/已驳回为 null */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime time;

    /** 投稿员工 id；为空表示管理员直接发布 */
    private Integer authorId;

    /** 作者姓名（冗余存一份，列表展示不用再关联查询） */
    private String authorName;

    /** 0 待审核  1 已通过  2 已驳回 */
    private Integer status;

    /**
     * 累计阅读量（数据库里的值）。
     * 详情页返回的是「这个值 + Redis 里还没刷库的增量」，见 ArticlePvService.currentPv
     */
    private Long pv;

    /** 驳回原因 */
    private String reason;

    /** 内容风险提示（投稿时检测到的联系方式/外链等），给管理员审核时重点看 */
    private String riskTip;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime reviewTime;
}
