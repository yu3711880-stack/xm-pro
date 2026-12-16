
/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `xm-pro` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci */;

USE `xm-pro`;
DROP TABLE IF EXISTS `admin`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `admin` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `username` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '账号',
  `password` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '密码',
  `name` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '名称',
  `role` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '角色',
  `avatar` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '头像',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='管理员信息';
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `admin` WRITE;
/*!40000 ALTER TABLE `admin` DISABLE KEYS */;
INSERT INTO `admin` VALUES (2,'admin','$2a$10$mLh7BbNiNXw2QcxRlXPboeJ2yoC3.RVrNJnFi84rK2YMlssEeE03G','管理员','ADMIN','http://localhost:9090/files/download/1789384819028_angle.png');
/*!40000 ALTER TABLE `admin` ENABLE KEYS */;
UNLOCK TABLES;
DROP TABLE IF EXISTS `article`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `article` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `create_time` datetime DEFAULT NULL COMMENT '投稿时间',
  `title` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '标题',
  `img` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '封面',
  `description` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '简介',
  `content` longtext COLLATE utf8mb4_unicode_ci COMMENT '内容',
  `time` datetime DEFAULT NULL COMMENT '发布时间',
  `author_id` int(11) DEFAULT NULL COMMENT '投稿员工ID',
  `author_name` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '作者姓名',
  `status` tinyint(4) NOT NULL DEFAULT '1' COMMENT '0待审核 1已通过 2已驳回',
  `pv` bigint(20) NOT NULL DEFAULT '0' COMMENT '累计阅读量',
  `reason` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '驳回原因',
  `risk_tip` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '内容风险提示（联系方式/外链等）',
  `review_time` datetime DEFAULT NULL COMMENT '审核时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=22 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文章信息表';
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `article` WRITE;
/*!40000 ALTER TABLE `article` DISABLE KEYS */;
INSERT INTO `article` VALUES (1,'2026-09-23 22:01:51','继“新三神器”之后，中国制造的AI眼镜和机器人在海外销售良好1','http://localhost:9090/files/download/1789634310402_angle.png','继新能源车、锂电池和太阳能电池这“新三宝”之后，人工智能（AI）、机器人技术和英诺德制药正迅速拓展海外市场，有望成为中国贸易中的“旗舰产品”。','<blockquote style=\"line-height: 1.15;\"><span style=\"color: rgb(0, 0, 0); background-color: rgb(255, 255, 255); font-size: 16px; font-family: 微软雅黑;\"> &nbsp; &nbsp;我正在学习springboot+vue</span></blockquote><p style=\"text-align: center; line-height: 1.15;\"><img src=\"http://localhost:9090/files/download/1789634322336_新三种神器.png\" alt=\"\" data-href=\"\" style=\"width: 50%;\"></p><p style=\"line-height: 1.15;\"><br></p><p style=\"line-height: 1.15;\"><span style=\"color: rgb(0, 0, 0); background-color: rgb(255, 255, 255); font-size: 16px; font-family: 微软雅黑;\">一副AI眼镜仅重49克，但可以实时翻译包括中文、法语和英语在内的89种语言，用户佩戴眼镜时也能直接在屏幕上查看翻译内容。 不久前，在法国巴黎凡尔赛门展览中心，凌斑科技（杭州）有限公司展示了一款乐奇AI眼镜，吸引了众多与会者的目光。 法国总统马克龙在体验过活动后高度赞扬，并立即向公司工作人员索要了他的名片。</span></p><p style=\"line-height: 1.15;\"><span style=\"color: rgb(0, 0, 0); background-color: rgb(255, 255, 255); font-size: 16px; font-family: 微软雅黑;\"> &nbsp; &nbsp;Rokid AI 眼镜集成了摄影、实时翻译、导航、智能物体识别和智能问答等多功能功能。 目前，这些AI眼镜是世界上最轻量化的全功能AI眼镜。</span></p>','2026-09-23 22:01:51',3,'王军',1,0,NULL,NULL,NULL),(2,'2026-09-23 22:01:51','公司顺利通过 ISO 9001 质量管理体系年度监督审核','http://localhost:9090/files/download/cover2_quality_audit.jpg','第三方认证机构派出三人审核组，抽查了采购验收、过程检验、成品出厂与售后响应四个环节近一年的记录，未开具不符合项，提出两项改进建议。','<p style=\"text-align: justify;\">10 月 21 日至 23 日，第三方认证机构派出三人审核组，对公司质量管理体系开展年度监督审核。审核范围覆盖管理职责、资源提供、产品实现和测量分析改进四个板块，重点抽查了采购验收、过程检验、成品出厂与售后响应四个环节的记录。</p><p style=\"text-align: justify;\">审核组抽取了近一年的采购合同 12 份、检验记录 40 余份、客户投诉处理单 8 份，并与采购部、技术部、生产车间和售后团队共 11 名员工进行了访谈。现场查看了检验工位的量具台账与校准记录，核对了不合格品隔离区的标识与处置流程。</p><p style=\"text-align: justify;\">末次会议上，审核组给出的结论是：体系运行有效，未开具不符合项，同时提出两项改进建议 —— 一是部分工序的检验记录仍为手写，建议逐步改为电子记录，便于追溯和统计；二是供应商年度复评的时间节点分散，建议统一到季度集中评审，减少重复工作。</p><p style=\"text-align: justify;\">管理者代表在总结中表示，两项建议全部接受：质量管理部在 11 月底前给出电子化检验记录的实施方案，供应商复评则从明年一季度的评审会开始按季度归口。体系证书有效期延续至下一次年度审核。</p>','2026-09-23 22:01:51',2,'李强',1,0,NULL,NULL,NULL),(3,'2026-09-24 22:01:51','工业机器人出口提速，中小制造企业成自动化改造主力','http://localhost:9090/files/download/cover3_robot_line.jpg','今年前三季度工业机器人出口保持两位数增长，价格下探与交付周期缩短让自动化门槛降低，一批中小制造企业开始以单工位替换的方式小步试水。','<p style=\"text-align: justify;\">从今年前三季度的出口数据看，国内工业机器人出口量保持两位数增长，其中协作机器人和中小负载六轴机器人的增速最明显。价格是重要的推动因素：同等负载能力的机型，国内厂商的报价普遍比四年前低了三分之一以上。</p><p style=\"text-align: justify;\">更关键的变化在交付。过去一条自动化产线的改造周期动辄半年，现在标准化程度提高之后，单工位替换从下单到调试完成可以压到六到八周，这让原本不敢动的中小制造企业有了试的勇气。</p><p style=\"text-align: justify;\">需求端的选择也很务实。多数企业不会一次性铺开整线改造，而是挑重复性最高、招工最难的一个工位先上，比如上下料、打磨或码垛，跑顺了再考虑第二个工位。这种小步试水的方式，反而让投资回收期更可控。</p><p style=\"text-align: justify;\">难点仍然在集成和运维。设备买回来只是开始，夹具设计、节拍匹配、与既有 PLC 的通讯联调，都依赖有经验的集成商。而中小企业普遍缺少既懂设备又懂工艺的人，后期维护往往成为二次成本。这也是为什么不少设备厂商开始把远程运维和备件响应写进合同。</p>','2026-09-24 22:01:51',6,'赵鹏',1,0,NULL,NULL,NULL),(4,'2026-09-24 22:01:51','前端构建从 Webpack 迁到 Vite 的实践记录','http://localhost:9090/files/download/cover4_webpack_to_vite.jpg','老项目冷启动要 40 多秒，改一行样式要等五六秒。技术部用两周把构建工具迁到 Vite，冷启动降到 2 秒内，本文记录迁移步骤与几个容易踩的坑。','<p style=\"text-align: justify;\">这个后台项目是四年前搭的，Webpack 4 加一堆 loader。随着页面从 3 个长到 20 多个，冷启动时间从十几秒一路涨到 40 多秒，改一行样式要等五六秒才能看到效果，开发体验已经很差了。</p><p style=\"text-align: justify;\">迁移本身比预想的简单。Vite 对 Vue 3 的支持是原生的，把 index.html 挪到项目根目录、把 require 全部换成 import、把环境变量从 process.env 换成 import.meta.env，主体工作就完成了。真正花时间的是几处历史遗留：一个依赖全局 jQuery 的老插件、一个用 CommonJS 写的图表封装、以及图片路径的别名处理。</p><p style=\"text-align: justify;\">老插件最后是用 CDN 外部引用的方式解决的，图表封装则包了一层 ES module 的适配文件。别名问题出在原配置里同时配了 @ 和 ~ 两套写法，迁移时干脆统一到 @，顺手把两百多处引用批量替换了。</p><p style=\"text-align: justify;\">结果是冷启动稳定在 1.8 秒左右，热更新基本无感。生产构建改由 Rollup 处理，产物体积反而小了约 8%，主要是 tree shaking 比原来彻底。唯一需要适应的是首次启动要预构建依赖，多等十几秒，之后就都是缓存了。</p><p style=\"text-align: justify;\">给准备迁移的同事三点建议：先把 CommonJS 的依赖清一遍，能换 ES module 的都换掉；环境变量的替换一定要全局搜索，漏一处就要排查半天；最后别在生产构建上同时改业务，出问题不好定位。</p>','2026-09-24 22:01:51',5,'刘磊',1,0,NULL,NULL,NULL),(5,'2026-09-24 22:01:51','关于调整差旅报销标准与审批流程的通知','http://localhost:9090/files/download/cover5_business_travel.jpg','自 11 月 1 日起，出差住宿标准按城市分级调整，报销单据统一改为线上提交，审批节点由三级压缩为两级，通知附具体标准与操作说明。','<p style=\"text-align: justify;\">为规范差旅支出、缩短报销周期，经管理层讨论通过，自 11 月 1 日起调整差旅报销标准与审批流程，具体如下。</p><p style=\"text-align: justify;\">住宿标准按城市分级执行：一线城市每人每天 600 元，省会及计划单列市 450 元，其他城市 350 元。同性别同事同行原则上合住，合住时标准可上浮 20%。交通工具方面，单程 4 小时以内的行程原则上选择高铁二等座，超过 4 小时或因公务需要可申请飞机经济舱。</p><p style=\"text-align: justify;\">审批流程由原来的三级改为两级：部门负责人审批后直接提交财务复核，取消了分管领导的中间环节。单笔金额超过 8000 元的仍需分管领导签批。调整依据是过去半年的数据 —— 中间环节的驳回率不到 2%，但对平均审批时长的影响超过一天。</p><p style=\"text-align: justify;\">报销单据统一改为线上提交，纸质票据拍照上传后由本人保存原件三个月备查。财务部每周二、周四集中处理，正常情况下提交后三个工作日内到账。11 月 1 日前已发生但尚未报销的行程，按原标准执行，请在 11 月 15 日前完成提交。</p><p style=\"text-align: justify;\">执行过程中如遇标准未覆盖的特殊情况，由部门负责人书面说明后一并提交，不再单独走特批流程。相关操作手册已放在共享盘，有疑问可联系财务部。</p>','2026-09-24 22:01:51',7,'孙浩',1,0,NULL,NULL,NULL),(6,'2026-09-24 22:01:51','大促保障的 36 小时：技术部值班室里的一夜','http://localhost:9090/files/download/cover6_war_room.jpg','从零点流量洪峰到第二天中午系统回稳，技术部六个人轮了三班。本文记录这次保障中提前发现的两个隐患，以及值班流程上还需要改进的地方。','<p style=\"text-align: justify;\">大促从零点开始。技术部这次排了六个人，分三班，每班两人，一人盯监控一人待命改配置。值班室的白板上写着四行字：接口错误率、下单成功率、数据库连接数、缓存命中率。</p><p style=\"text-align: justify;\">零点零三分，第一个预警来了。订单服务的响应时间从 120 毫秒跳到 800 毫秒，但错误率没涨。值班同事先看了数据库连接池，使用率 92%，接近打满。原因是活动页面的商品详情查询没有走缓存，每次请求都打到了主库。</p><p style=\"text-align: justify;\">处理方式不复杂：临时把详情接口的缓存时间从 60 秒调到 300 秒，同时把连接池上限从 50 提到 80。五分钟后响应时间回落到 200 毫秒以内。这次没有改代码，只改配置 —— 大促期间动代码的风险远高于收益。</p><p style=\"text-align: justify;\">另一次是第二天上午十点，支付回调出现重复通知。排查发现是上游重试机制加上本方幂等校验的键设计有漏洞：用的是订单号加时间戳，同一秒内的重试会被当成两笔。这次改的是代码，但改动很小，只把幂等键换成订单号加回调流水号，灰度一台机器验证后全量。</p><p style=\"text-align: justify;\">事后复盘，两个隐患都是提前能发现的：缓存的默认时间过长没人注意，幂等键的设计当时评审也没人提。值班流程上也有问题，交接班只口头说，没有书面记录，第二班接手时对前一段的调整并不清楚。下次保障前，值班日志要改成必须填写的表单。</p>','2026-09-24 22:01:51',23,'林雪',1,0,NULL,NULL,NULL),(7,'2026-09-25 22:01:51','账号安全实践：密码规范只是第一步','http://localhost:9090/files/download/cover7_account_security.jpg','一次内部账号自查发现，40 个账号里有 11 个使用弱密码、7 个跨系统复用密码。本文讲讲密码策略、登录限流与双因素认证各自能解决什么问题。','<p style=\"text-align: justify;\">上个月做了一次内部账号自查，结果不太好看：在抽查的 40 个账号里，有 11 个使用弱密码，7 个在不同系统之间复用同一个密码，还有 5 个账号的密码超过两年没有更换。</p><p style=\"text-align: justify;\">密码规范能解决一部分问题，但它的边界很清楚。要求长度、要求大小写数字符号组合，能提高暴力破解的成本，却挡不住撞库 —— 用户在别的网站泄露的密码，被人拿去批量试你的系统，这时候密码本身多复杂都没用。</p><p style=\"text-align: justify;\">所以还需要登录限流。同一个账号连续失败若干次后锁定一段时间，这个策略成本低、效果好，能直接把在线暴力破解的速率降下来。要注意的是计数键不能只看用户名原样拼接：数据库的排序规则往往不区分大小写，攻击者换个大小写就绕过了。</p><p style=\"text-align: justify;\">再往上一步是双因素认证。密码之外再加一层，比如短信验证码、动态令牌或者硬件密钥。它对撞库和钓鱼都有效，代价是用户体验和运维成本。比较务实的做法是分级：普通账号用密码加登录限流，能接触到敏感数据的账号强制开启第二因素。</p><p style=\"text-align: justify;\">最后一件容易被忽略的事：账号要能及时失效。员工离职、转岗、权限变更，对应的账号和会话都应该同步处理，而不是等到密码自然过期。技术手段只是其中一环，流程上谁负责、多久之内完成，得写清楚。</p>','2026-09-25 22:01:51',11,'冯宇',1,0,NULL,NULL,NULL),(8,'2026-09-26 22:01:51','采购比价周期从 7 天压缩到 2 天，我们改了什么','http://localhost:9090/files/download/cover8_procurement_warehouse.jpg','过去一次常规采购比价要走七天的邮件往返。采购部把询价模板、供应商分级和审批权限重新梳理后，同样的流程压到两天，本文拆解具体做法。','<p style=\"text-align: justify;\">过去做一次常规采购比价，流程是这样的：需求部门发邮件提需求，采购专员手工整理询价单，逐个发邮件给供应商，等回复，汇总到 Excel，再走审批。整个周期平均七天，其中真正花在比价上的时间不到一天，剩下的全在等。</p><p style=\"text-align: justify;\">第一个改动是询价模板标准化。把所有常用物料的规格参数做成固定字段，需求部门填表提交，系统自动生成询价单。这一项把需求整理的时间从一天多压到两小时以内，也顺带解决了过去规格描述不一致、供应商报的根本不是同一个东西的问题。</p><p style=\"text-align: justify;\">第二个改动是供应商分级。按合作年限、交付准时率和质量合格率打分，A 级供应商可以直接走快速询价通道，报价有效期延长到 30 天；B 级正常询价；C 级需要重新资质审核。分级之后，六成以上的常规采购落在 A 级通道里，等待时间大幅缩短。</p><p style=\"text-align: justify;\">第三个改动是审批权限下放。单笔金额 2 万元以下的比价结果，采购主管审批即可，不需要再往上报，财务只在付款环节复核。这个改动的依据和差旅审批一样：过去半年的数据显示，这个金额区间的驳回率极低。</p><p style=\"text-align: justify;\">三项改完之后，同样的流程平均两天完成。有意思的是，周期缩短之后供应商的报价质量反而提高了 —— 因为询价单规范了，他们不用反复确认规格，报价也更准确。</p>','2026-09-26 22:01:51',1,'张伟',1,0,NULL,NULL,NULL),(9,'2026-09-26 22:01:51','新员工入职培训纪实：三天时间，从陌生到上手','http://localhost:9090/files/download/cover9_onboarding.jpg','本期培训覆盖公司制度、业务概览、系统操作与安全规范四部分，14 名新同事在第三天完成了各自岗位的第一项实操任务。','<p style=\"text-align: justify;\">本期入职培训三天，14 名新同事，覆盖公司制度、业务概览、系统操作和安全规范四个部分。和往年不同的是，这次把系统操作放在了第二天而不是最后一天，理由是前两天讲的制度和业务，需要在系统里实际操作一遍才能真正记住。</p><p style=\"text-align: justify;\">第一天上午是公司与制度，讲组织结构、考勤与假期规则、报销流程和保密要求。下午是业务概览，由各部门负责人各讲 20 分钟，说清楚本部门做什么、和谁协作、常见的对接方式。这一环节往年容易变成念 PPT，这次要求每人只讲三个问题：我们负责什么、我们最怕什么、找我们办事要走什么流程。</p><p style=\"text-align: justify;\">第二天是系统操作，直接在测试环境里做。每个人要完成一次请假申请、一次报销提交、一次采购需求提报，还要以员工身份提交一篇稿件并走完审核流程。测试环境的数据是专门造的，操作错了也不影响生产。下午安排了账号安全的部分，包括密码规范、验证码登录和退出登录的正确姿势。</p><p style=\"text-align: justify;\">第三天上午是安全规范，包括厂区安全、消防通道、设备操作红线，以及信息安全部分的数据分级和传输要求。下午是岗位实操，每个人回到自己的部门，在带教同事的陪同下完成第一项真实任务。14 个人全部完成。</p><p style=\"text-align: justify;\">培训结束时的问卷里，评价最高的是第二天的系统实操，评价最低的是第一天的制度讲解，反馈说内容太多、节奏太快。下一次会把制度部分拆成线上自学加线下答疑，把省出来的时间给实操。</p>','2026-09-26 22:01:51',10,'郑凯',1,0,NULL,NULL,NULL),(10,'2026-09-26 22:01:51','动力电池回收：一个正在成型的市场','http://localhost:9090/files/download/cover10_battery_recycle.jpg','首批新能源汽车动力电池陆续进入退役期，拆解回收、梯次利用与材料再生三条路径同时起步。这个行业现在的真实状况是什么，难点又在哪里。','<p style=\"text-align: justify;\">第一批大规模装车的动力电池，正在陆续进入退役期。行业里普遍的说法是，到 2030 年前后，每年的退役量会达到百万吨级。这个数字是否精确不好说，但方向是明确的：一个围绕电池退役之后怎么办的市场正在成型。</p><p style=\"text-align: justify;\">目前有三条技术路径。一是拆解回收，把电池包拆开，提取镍、钴、锰、锂等金属，这条路技术成熟，但对残值利用不友好；二是梯次利用，容量衰减到七成左右的电池降级用于储能、低速车、备用电源，能延长价值链条；三是材料再生，用湿法或火法工艺把正极材料重新做成前驱体，直接回到电池生产环节。</p><p style=\"text-align: justify;\">真正的难点不在技术，在回收网络。退役电池分散在几百万车主手里，门店、报废车拆解厂、电池厂各有各的渠道，谁都不掌握全量。没有稳定的货源，回收产线的产能利用率上不去，成本就摊不薄。这也是为什么不少电池厂开始和车企绑定，从卖车那一刻就约定电池回收的责任。</p><p style=\"text-align: justify;\">标准也在补位。电池编码溯源、余能检测方法、拆解作业规范，这几项标准近两年陆续落地。有了统一的编码和检测口径，二手电池的定价才有可能从看经验变成看数据。</p><p style=\"text-align: justify;\">对普通消费者来说，这件事的现实意义是：将来换电池的时候，旧电池是有残值的，别随手扔给不明来路的回收商。正规渠道会给检测报告和回收凭证，这既是钱的问题，也是安全的问题 —— 一块处理不当的废旧电池，起火风险远高于想象。</p>','2026-09-26 22:01:51',8,'周明',1,2,NULL,NULL,NULL),(11,'2026-09-26 22:01:51','厂区安全巡检规范落地：从纸面制度到每日动作','http://localhost:9090/files/download/cover11_safety_check.jpg','后勤部把挂在墙上的巡检制度拆成 18 个检查项和一张每日打卡表，三个月下来隐患整改闭环率从六成提升到九成以上。','<p style=\"text-align: justify;\">后勤部过去有一份《厂区安全巡检制度》，挂在墙上，写得挺全。问题是没人能说清上一次巡检是什么时候、查了哪几项、发现了什么。制度是纸面的，动作是没有的。</p><p style=\"text-align: justify;\">今年八月开始改。第一步是把制度拆成 18 个具体检查项，每项都写成可以回答是或否的句子，比如消防通道是否被货物占用、配电箱前是否留出一米操作空间、应急照明是否在断电后五秒内点亮。含糊的描述一律删掉。</p><p style=\"text-align: justify;\">第二步是做成每日打卡表。每个区域指定一名责任人，每天上午十点前在表上逐项勾选，发现问题拍照上传，注明位置和处理方式。能当场处理的当场处理，处理不了的转给维修，维修完成后由责任人复核关闭。</p><p style=\"text-align: justify;\">第三步是每周汇总。后勤主管每周五看一次汇总，重点不是看了多少项，而是看发现了多少、关闭了多少、有没有超期未关闭的。超过三天未关闭的，直接在周会上过。</p><p style=\"text-align: justify;\">三个月下来，效果比预期好。隐患整改的闭环率从六成提升到九成以上，最明显的是消防通道占用这类大家都觉得不算事的问题，现在基本每天都会被拍照上传，处理也快，因为责任人明确，赖不掉。</p><p style=\"text-align: justify;\">也有教训。一开始检查项设计得太细，有 40 多项，责任人每天要花半小时，两周之后就有人开始敷衍。砍到 18 项、把高频低风险的项目改成每周检查，执行率才稳定下来。制度落地的关键不是全面，是可持续。</p>','2026-09-26 22:01:51',13,'何涛',1,0,NULL,NULL,NULL),(12,'2026-09-27 22:01:51','一次慢查询排查：加对索引，接口快了 40 倍','http://localhost:9090/files/download/cover12_server_room.jpg','员工列表接口在数据量涨到两万行后开始变慢，响应时间从 80 毫秒涨到 3 秒多。排查发现是模糊查询导致索引失效，本文记录完整的定位过程。','<p style=\"text-align: justify;\">员工列表接口原本很快，两万行数据的时候响应在 80 毫秒左右。上个月开始变慢，先是 500 毫秒，后来直接到 3 秒多，前端列表页打开要转半天圈。</p><p style=\"text-align: justify;\">第一步是看慢查询日志。打开 MySQL 的慢查询日志，把阈值设成 1 秒，很快就抓到了这条语句：按姓名模糊查询加分页，where 条件里是 like 加前后百分号，再按 id 排序取前十条。</p><p style=\"text-align: justify;\">问题在于前面的百分号。B+ 树索引是按前缀排序的，前后都带百分号的模糊匹配无法利用索引的最左前缀，只能全表扫描。两万行还感觉不出来，但如果表再大十倍，这个查询就会彻底不可用。</p><p style=\"text-align: justify;\">做法有两个方向。一是把模糊查询换成前缀匹配，这样能走索引，但产品上不能满足搜任意位置；二是加一张搜索用的辅助表，把姓名拆成单字建索引，或者上全文检索。考虑到当前数据量和使用频率，先做了折中：保留模糊查询，但把查询字段从全部字段收窄成实际需要的六个字段。</p><p style=\"text-align: justify;\">真正的提速来自另一处：这个接口除了查列表，还会对每一行去关联查询部门名称，典型的 N+1。改成一次 join 查完，查询次数从 11 次变成 1 次。这一项把响应从 3 秒拉回到 300 毫秒。</p><p style=\"text-align: justify;\">最后加上姓名列的前缀索引，常规的前缀搜索走索引，模糊搜索靠覆盖索引兜底，响应稳定在 70 毫秒左右，比最初还快一点。整个过程没改业务逻辑，只动了 SQL 和索引。</p>','2026-09-27 22:01:51',11,'冯宇',1,2,NULL,NULL,NULL),(13,'2026-09-28 22:01:51','年度团建：在莫干山的两天','http://localhost:9090/files/download/cover13_hiking.jpg','两天一夜，14 个人，一条 12 公里的山路和一场雨。这次团建没有拓展训练，只有走路、吃饭和聊天，反而比往年任何一次都聊得深入。','<p style=\"text-align: justify;\">今年的团建没有拓展训练，没有篝火晚会，也没有必须参加的游戏。行政订了莫干山脚下的一间民宿，两天一夜，行程表上只有三件事：走路、吃饭、聊天。</p><p style=\"text-align: justify;\">第一天下午走一条 12 公里的山路，爬升 600 米。队伍自然分成了三拨：走在前面的四个，中间的六个，后面慢慢晃的四个。有意思的是，平时在办公室里几乎不说话的两个人，因为步速接近，一路聊了三个多小时。回程的时候其中一个说，原来对方是骑行爱好者，周末经常一个人骑一百公里。</p><p style=\"text-align: justify;\">晚上下雨，原定的露天烧烤改到了室内。14 个人围着两张桌子吃饭，话题从项目延期聊到孩子上学，从房租聊到老家的亲戚。这种对话在办公室里几乎不可能发生，因为办公室里的每一次交流都带着明确的目的。</p><p style=\"text-align: justify;\">第二天上午原本安排了分享环节，讲团队协作。讲了二十分钟，有人提议不如直接说各自工作上最卡的一件事。结果这个环节变成了三个小时的问题清单：谁在等谁的接口、谁的流程需要谁签字、哪个环节的交接最容易掉东西。散会时整理出 11 条，其中 7 条当场就能改。</p><p style=\"text-align: justify;\">回程的车上有人总结，说这次团建最大的价值不是大家关系变好了，而是知道了别人在忙什么、卡在哪里。这话说得挺准。团队协作的问题，很多时候不是不愿意配合，是不知道对方也在赶同一件事。</p>','2026-09-28 22:01:51',22,'唐斌',1,4,NULL,NULL,NULL),(19,'2026-12-06 13:05:49','国际乒联混团世界杯：中国队战胜德国队挺进决赛','http://localhost:9090/files/download/1796533516724_国际乒联.png','新华社成都12月5日电（记者陈地）2026年成都国际乒联混合团体世界杯5日迎来半决赛争夺。在对阵欧洲劲旅德国队的比赛中，中国队以8:1战胜对手，挺进决赛。中国队将在决赛中面对日本队。\n\n　　德国队是欧洲传统强队，当前阵中拥有弗朗西斯卡、杜达、邱党、温特等一众名将，整体实力不俗。在本届混团世界杯小组赛中，他们取得8胜1负的战绩，和同组的日本队携手进入四强。\n\n','<p style=\"text-align: justify\">半决赛在成都高新体育中心开战，率先进行的混双比赛中国队继续由蒯曼搭档林诗栋出战。面对经验丰富的德国队米特兰姆、杜达两位老将，中国队两位年轻队员配合默契、战术意图清晰，死死盯住对手中路这一薄弱环节，占据场上主动，最终直落三局，帮助中国队取得3:0领先。</p><p style=\"text-align: justify\">　　男单比赛中国队由王楚钦迎战德国队弗朗西斯卡。比赛开始，王楚钦进入状态很快，出手果断、正手杀伤力强，很快便连胜两局。第三局中段后，弗朗西斯卡增加搏杀，王楚钦自身也出现一些失误，被对手扳回一城。两场战罢，中国队大比分5:1领先。</p><p style=\"text-align: justify\"><span style=\"color: rgb(0, 0, 0)\">女单赛场中国队由孙颖莎披挂上阵，她的对手是近年来德国女队战绩骄人的温特，其反手防弧胶皮十分具有特点。比赛开始，孙颖莎便通过凌厉的进攻频频得分，此后温特充分发挥了“反手防、正手攻”的技术特点，其非常规的旋转给孙颖莎制造了不小麻烦，但每到关键分上，综合实力突出的孙颖莎出球都更为合理和坚决，最终为中国队再添三局胜利，中国队以8:1的总比分挺进决赛。</span></p><p style=\"text-align: justify\">在此前进行的另一场半决赛中，日本队和韩国队历经鏖战，多场比赛进行得十分胶着，前四场过后双方战至6:6平。决定胜负的女双比赛中，日本队实力占优的早田希娜/张本美和组合一鼓作气连下两局，最终日本队以8:6险胜韩国队，闯入决赛。</p><p style=\"text-align: justify\">　　“明天的决赛我们肯定还是立足于拼，现在日本队和我们的水平真的是在伯仲之间。”孙颖莎表示，“日本队的整体实力十分均衡，混团赛制下我们和他们较量，不论哪个项目都会是艰苦的比赛。我们要做好打满决胜局的准备，包括在领先或落后时出现起伏的准备，我们一定都会全力以赴。”</p><p style=\"text-align: justify\"><br></p>',NULL,1,'张伟',0,3,NULL,NULL,NULL);
/*!40000 ALTER TABLE `article` ENABLE KEYS */;
UNLOCK TABLES;
DROP TABLE IF EXISTS `department`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `department` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `name` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '部门名称',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='部门信息表';
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `department` WRITE;
/*!40000 ALTER TABLE `department` DISABLE KEYS */;
INSERT INTO `department` VALUES (1,'采购部'),(2,'销售部'),(3,'技术部'),(4,'后勤部');
/*!40000 ALTER TABLE `department` ENABLE KEYS */;
UNLOCK TABLES;
DROP TABLE IF EXISTS `employee`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `employee` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `username` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '账号',
  `password` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '密码',
  `role` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '角色',
  `name` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '名称',
  `sex` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '性别',
  `no` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '工号',
  `age` int(11) DEFAULT NULL COMMENT '年龄',
  `descr` longtext COLLATE utf8mb4_unicode_ci COMMENT '个人介绍',
  `department_id` int(11) DEFAULT NULL COMMENT '部门ID',
  `avatar` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '头像',
  PRIMARY KEY (`id`),
  UNIQUE KEY `no` (`no`)
) ENGINE=InnoDB AUTO_INCREMENT=24 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='员工信息表';
/*!40101 SET character_set_client = @saved_cs_client */;

LOCK TABLES `employee` WRITE;
/*!40000 ALTER TABLE `employee` DISABLE KEYS */;
INSERT INTO `employee` VALUES (1,'zhangwei','$2a$10$zdwDYa/jirlU9GiITHlrZe.pGkOzdIc0LSB0HiZ.Q.loY0YQ4bwb2','EMP','张伟','男','101',31,'采购部主管，负责供应商开发、比价议价与采购成本控制',1,'http://localhost:9090/files/download/1796569367887_1.png'),(2,'liqiang','$2a$10$bpzbDnYXfHPE6NC/q3OAr.5RPW1sg80kY0jSHhhL5HgfnnA.6CVoq','EMP','李强','男','102',40,'后勤部负责人，统筹食堂、保洁、车辆与办公物资',4,NULL),(3,'wangjun','$2a$10$lVcVfdcHDejRtYEOtpchmee.0tN9ARt/bK34CQFmpN9Nzq2QI0oji','EMP','王军','男','103',32,'销售部经理，负责华东区域客户维护与团队业绩',2,NULL),(4,'chenjing','$2a$10$nUFGcODCh9CRBL2oh8S7e.dGAsDgFpnW6iWaC/I84qct9AlIvzWZO','EMP','陈静','女','104',20,'后勤专员，负责办公用品的采购、入库与发放',4,NULL),(5,'liulei','$2a$10$O/IUPOImkE6H5g9qSeFy4evnGrJJa4COEXppzVEh9sCA05Yt1HLmK','EMP','刘磊','男','105',22,'前端开发工程师，负责管理后台页面与交互实现',3,NULL),(6,'zhaopeng','$2a$10$aVU/CBGzW.CKwhJVhbrZ3e1joGJQ8Q6cOkZiRtVcjC/tai.XsTsvm','EMP','赵鹏','男','106',23,'销售代表，负责新客户开发与合同跟进',2,NULL),(7,'sunhao','$2a$10$5BmL8keH4igms5AhT/gG1.7ZuXFPM/EN4uUfIZA9MBxmgsKe3fXE6','EMP','孙浩','男','107',24,'后勤专员，负责车辆调度与差旅安排',4,NULL),(8,'zhouming','$2a$10$uYUA..FFQ0zXcU1Z.I513OlYYLBF0DyWk1GNTHhNXba1MPBH7d9ZK','EMP','周明','男','108',25,'销售代表，负责老客户回访、续约与客诉处理',2,NULL),(9,'wuqi','$2a$10$zBeJk/ijmPUcxqLW6QZ5O.hRvW7TLnZp6o81eLI.4I3bHW2Jq2F4q','EMP','吴琦','男','109',26,'采购专员，负责订单下达、到货验收与对账',1,NULL),(10,'zhengkai','$2a$10$H0PFTmnx2XITAl7gBWDfy.68I3KiYOg6jXWa3/Kq4M4N9n4stD68C','EMP','郑凯','男','110',27,'销售主管，负责团队业绩统计与新人培训',2,NULL),(11,'fengyu','$2a$10$V6/KK1elTOq30vbHfFgnLusPE6VGnXD49RjDXd4sI5n2nfsg3w9NC','EMP','冯宇','男','111',29,'后端开发工程师，负责接口开发与数据库维护',3,'http://localhost:9090/files/download/1796569498752_4.png'),(13,'hetao','$2a$10$1sc0pXOr38s.nEbzd.hHD.6UJVoynuskAfOMvDQzyLE18.tUPekrC','EMP','何涛','男','112',23,'后勤专员，负责厂区安全巡检与设备报修',4,'http://localhost:9090/files/download/1796569479234_2.png'),(22,'tangbin','$2a$10$QdP0/9VsO0pyQ6elypjMTukNKxw/11shVecWkHbrDDkqrPWhXiEJu','EMP','唐斌','男','113',23,'行政助理，负责会议安排、来访接待与文件归档',4,'http://localhost:9090/files/download/1796569464258_3.png'),(23,'linxue','$2a$10$oMTciuzd7FqYglumKOa/Au2I8Zd7D8CTpOpfLk3n9Gn4Rms3sWdyS','EMP','林雪','女','114',29,'测试工程师，负责功能测试、用例编写与缺陷跟踪',3,'http://localhost:9090/files/download/1796569441153_5.png');
/*!40000 ALTER TABLE `employee` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

