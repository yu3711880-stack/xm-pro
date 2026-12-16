package com.it.common;

/**
 * Redis Key 集中管理
 * <p>
 * 统一在这里定义前缀，避免各处的字符串拼错、也方便排查时用 redis-cli 按前缀扫。
 * 命名约定：业务:子类:标识
 */
public class RedisKeys {

    /** Token 黑名单：token:black:{jti} */
    public static final String TOKEN_BLACK = "token:black:";

    /** 登录失败计数：login:fail:{role}:{username} */
    public static final String LOGIN_FAIL = "login:fail:";

    /** 图形验证码：captcha:{uuid} */
    public static final String CAPTCHA = "captcha:";

    /** 文章阅读量增量：article:pv:{id}，定时任务刷回 MySQL 后清空 */
    public static final String ARTICLE_PV = "article:pv:";

    /** 有增量待刷库的文章 id 集合，避免定时任务全表扫 */
    public static final String ARTICLE_PV_DIRTY = "article:pv:dirty";

    /** 阅读防刷：article:pv:lock:{articleId}:{userId} */
    public static final String ARTICLE_PV_LOCK = "article:pv:lock:";

    /** 本周热榜（ZSet，成员是文章 id）：article:rank:week:{2026-W49} */
    public static final String ARTICLE_RANK_WEEK = "article:rank:week:";

    /** 投稿间隔锁：article:submit:lock:{authorId}，TTL 到点自动释放，防连点 */
    public static final String ARTICLE_SUBMIT_LOCK = "article:submit:lock:";

    /** 员工每日投稿计数：article:submit:day:{authorId}:{yyyy-MM-dd} */
    public static final String ARTICLE_SUBMIT_DAY = "article:submit:day:";

    private RedisKeys() {
    }
}
