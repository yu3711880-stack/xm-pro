-- 文章投稿 + 审核功能所需字段
-- 执行时间：2026-12-06
-- 说明：纯新增列，不删除任何数据；已有 14 篇文章统一标记为「已通过」、作者归到管理员。
-- 注意：本机 mysql 客户端默认字符集是 gbk，必须显式指定 utf8mb4，否则中文注释会乱码：
--   mysql --default-character-set=utf8mb4 -u root -p < 2026-12-06_article_review.sql

USE `xm-pro`;

ALTER TABLE `article`
  ADD COLUMN `create_time` DATETIME     NULL COMMENT '投稿时间' AFTER `id`,
  ADD COLUMN `author_id`   INT          NULL COMMENT '投稿员工ID（空表示管理员发布）' AFTER `time`,
  ADD COLUMN `author_name` VARCHAR(50)  NULL COMMENT '作者姓名'                     AFTER `author_id`,
  ADD COLUMN `status`      TINYINT      NOT NULL DEFAULT 1 COMMENT '0待审核 1已通过 2已驳回' AFTER `author_name`,
  ADD COLUMN `reason`      VARCHAR(255) NULL COMMENT '驳回原因'                      AFTER `status`,
  ADD COLUMN `review_time` DATETIME     NULL COMMENT '审核时间'                      AFTER `reason`;

-- 存量数据初始化：全部视为已发布、作者为管理员、投稿时间取原发布时间
UPDATE `article`
SET `status` = 1, `author_name` = '管理员', `create_time` = `time`
WHERE `author_name` IS NULL;
