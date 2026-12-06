-- 工号规整：把 3 个不连号的工号接续到 101~111 后面
-- 目标：id 13 -> 112、id 22 -> 113、id 23 -> 114
-- 说明：no 列有唯一索引，112/113/114 当前均未被占用，可直接改；
--       只动 no 一列，账号/姓名/部门/密码等一律不变。
-- 回滚：update `employee` set `no`='19919' where id=13;
--       update `employee` set `no`='2333'  where id=22;
--       update `employee` set `no`='1123'  where id=23;

update `employee` set `no` = '112' where id = 13 and username = 'hetao';
update `employee` set `no` = '113' where id = 22 and username = 'tangbin';
update `employee` set `no` = '114' where id = 23 and username = 'linxue';
