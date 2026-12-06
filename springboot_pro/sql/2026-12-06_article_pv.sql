-- 文章阅读量（第三项：PV + 本周热榜）
-- pv 存的是「已经刷回数据库的累计阅读量」，
-- 距离上一次刷库之间的增量还留在 Redis 的 article:pv:{id} 里，由定时任务每分钟合并一次。
-- 详情页展示时会把两边加起来，所以实时数字是准的。
alter table `article`
    add column `pv` bigint not null default 0 comment '累计阅读量' after `status`;
