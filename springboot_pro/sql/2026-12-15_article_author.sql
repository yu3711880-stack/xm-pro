-- 把文章作者全部归属到员工，不再保留管理员作为作者
-- 1~13 原先 author_id 为空、author_name 为“管理员”，按文章主题分配给对口部门的员工
-- 19 原本就是张伟（id=1），保持不变
-- 依赖：employee 表存在 id 1,2,3,5,6,7,8,10,11,13,22,23

UPDATE article SET author_id=3,  author_name='王军' WHERE id=1;   -- 销售经理，海外销售
UPDATE article SET author_id=2,  author_name='李强' WHERE id=2;   -- 后勤部负责人，ISO 审核
UPDATE article SET author_id=6,  author_name='赵鹏' WHERE id=3;   -- 销售代表，出口市场
UPDATE article SET author_id=5,  author_name='刘磊' WHERE id=4;   -- 前端开发，Vite 实践
UPDATE article SET author_id=7,  author_name='孙浩' WHERE id=5;   -- 后勤专员，差旅安排
UPDATE article SET author_id=23, author_name='林雪' WHERE id=6;   -- 测试工程师，大促值班
UPDATE article SET author_id=11, author_name='冯宇' WHERE id=7;   -- 后端开发，账号安全
UPDATE article SET author_id=1,  author_name='张伟' WHERE id=8;   -- 采购主管，比价流程
UPDATE article SET author_id=10, author_name='郑凯' WHERE id=9;   -- 销售主管，新人培训
UPDATE article SET author_id=8,  author_name='周明' WHERE id=10;  -- 销售代表，市场分析
UPDATE article SET author_id=13, author_name='何涛' WHERE id=11;  -- 后勤专员，安全巡检
UPDATE article SET author_id=11, author_name='冯宇' WHERE id=12;  -- 后端开发，慢查询排查
UPDATE article SET author_id=22, author_name='唐斌' WHERE id=13;  -- 行政助理，团建

-- 字段注释同步：不再存在“管理员发布”的情况
ALTER TABLE article MODIFY COLUMN author_id int(11) DEFAULT NULL COMMENT '投稿员工ID';
