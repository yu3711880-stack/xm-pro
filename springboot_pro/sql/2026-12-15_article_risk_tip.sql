-- 文章内容风险提示：投稿/改稿时检测到联系方式或外链，写入此列，管理员审核列表标记提醒
ALTER TABLE `article`
  ADD COLUMN `risk_tip` varchar(255) DEFAULT NULL COMMENT '内容风险提示（联系方式/外链等）' AFTER `reason`;
