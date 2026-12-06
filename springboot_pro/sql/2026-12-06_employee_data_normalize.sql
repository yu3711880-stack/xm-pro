-- 员工基础数据正常化（2026-12-06）
-- 背景：学习阶段随手编的测试数据（aaa / xnn / 李斯丞相 / 妲己姐姐 / 我是光头强），
--       演示时太出戏，换成正经的员工信息。
-- 范围：只改 username / name / descr 三列；id、工号、性别、年龄、部门、密码一律不动。
-- 备份：sql/backup_employee_20261206.sql（改之前用 mysqldump 导出的 employee + article）

-- id=1  男 31 采购部
update `employee` set username = 'zhangwei', name = '张伟',
    descr = '采购部主管，负责供应商开发、比价议价与采购成本控制' where id = 1;

-- id=2  男 40 后勤部
update `employee` set username = 'liqiang', name = '李强',
    descr = '后勤部负责人，统筹食堂、保洁、车辆与办公物资' where id = 2;

-- id=3  男 32 销售部
update `employee` set username = 'wangjun', name = '王军',
    descr = '销售部经理，负责华东区域客户维护与团队业绩' where id = 3;

-- id=4  女 20 后勤部
update `employee` set username = 'chenjing', name = '陈静',
    descr = '后勤专员，负责办公用品的采购、入库与发放' where id = 4;

-- id=5  男 22 技术部
update `employee` set username = 'liulei', name = '刘磊',
    descr = '前端开发工程师，负责管理后台页面与交互实现' where id = 5;

-- id=6  男 23 销售部
update `employee` set username = 'zhaopeng', name = '赵鹏',
    descr = '销售代表，负责新客户开发与合同跟进' where id = 6;

-- id=7  男 24 后勤部
update `employee` set username = 'sunhao', name = '孙浩',
    descr = '后勤专员，负责车辆调度与差旅安排' where id = 7;

-- id=8  男 25 销售部
update `employee` set username = 'zhouming', name = '周明',
    descr = '销售代表，负责老客户回访、续约与客诉处理' where id = 8;

-- id=9  男 26 采购部
update `employee` set username = 'wuqi', name = '吴琦',
    descr = '采购专员，负责订单下达、到货验收与对账' where id = 9;

-- id=10 男 27 销售部
update `employee` set username = 'zhengkai', name = '郑凯',
    descr = '销售主管，负责团队业绩统计与新人培训' where id = 10;

-- id=11 男 29 技术部
update `employee` set username = 'fengyu', name = '冯宇',
    descr = '后端开发工程师，负责接口开发与数据库维护' where id = 11;

-- id=13 男 23 后勤部
update `employee` set username = 'hetao', name = '何涛',
    descr = '后勤专员，负责厂区安全巡检与设备报修' where id = 13;

-- id=22 男 23 后勤部
update `employee` set username = 'tangbin', name = '唐斌',
    descr = '行政助理，负责会议安排、来访接待与文件归档' where id = 22;

-- id=23 女 29 技术部
update `employee` set username = 'linxue', name = '林雪',
    descr = '测试工程师，负责功能测试、用例编写与缺陷跟踪' where id = 23;

-- article 表里冗余存了一份作者姓名，id=1 的那篇历史投稿要跟着改名，
-- 否则文章列表里会显示成旧名字"李斯丞相"。
update `article` set author_name = '张伟' where author_id = 1;
