# xm-pro 员工与内部文章管理系统

一个前后端分离的后台管理系统，包含**部门 / 员工管理**和一套带**审核流程的内部文章系统**。管理员负责维护组织架构、审核稿件，员工可以投稿并浏览已发布的文章。

做这个项目主要是想把「登录鉴权、权限隔离、文件上传、Excel 导入导出、Redis 缓存与计数」这些后端常见场景完整跑一遍，而不是停留在教程 demo。

<!-- 截图建议：放到 docs/images/ 下，取消注释即可显示
![登录页](docs/images/login.png)
![文章审核](docs/images/article-review.png)
![首页统计](docs/images/home.png)
-->

## 功能

**通用**

- 账号密码登录，图形验证码，连续输错 5 次锁定 15 分钟
- JWT 鉴权，退出登录后 Token 立即失效
- 文章广场、文章详情（阅读量统计）、个人资料、修改密码

**管理员（ADMIN）**

- 部门管理：增删改查
- 员工管理：增删改查、Excel 批量导入、导出
- 文章审核：查看待审核稿件，通过或驳回（驳回需填理由），**不可修改或删除员工的稿件**
- 首页看板：人数与文章数统计、图表展示、本周热文

**员工（EMP）**

- 我的文章：撰写（富文本）、编辑、删除自己的稿件、查看审核状态与驳回原因
- 浏览文章广场与文章详情

文章状态机：`0 待审核 → 1 已通过 / 2 已驳回`，驳回后可修改再次提交。

## 技术栈

| 层次 | 技术 |
| --- | --- |
| 前端 | Vue 3.5（`<script setup>`）、Vite 8、Vue Router 5（history 模式）、Element Plus 2.13、Axios、ECharts 6、wangEditor 5、Sass |
| 后端 | Spring Boot 3.5、JDK 17、MyBatis 3、PageHelper、Hutool、Apache POI、jjwt |
| 存储 | MySQL 5.7、Redis（Lettuce） |
| 安全 | JWT（HS256）、BCrypt 密码哈希、jsoup 富文本白名单过滤 |

## 几个实现上值得说明的点

**1. 登录安全（Redis）**

- Token 里带 `jti`（UUID）。退出登录时把 `jti` 写进 Redis 黑名单，TTL 设为 Token 剩余有效期，到期自动清理，不做无界增长。
- 密码错误次数用 `INCR` + 首次 `EXPIRE` 计数，key 统一转小写并去空格，避免靠大小写变形绕过锁定。
- Redis 不可用时黑名单校验走 fail-open（放行），保证不会因为缓存故障导致全站登不进去。

**2. 阅读量与热榜（Redis）**

- 阅读量先 `INCR` 累加在 Redis，定时任务每分钟批量刷回数据库，避免每次打开详情都写库。
- 防刷用 `SETNX` 做去重窗口（同一账号 10 分钟内重复打开同一篇只算 1 次）。
- 本周热榜用 `ZINCRBY` 维护有序集合，key 带 ISO 周号、TTL 8 天，跨周自动切换。
- 刷库时用 Lua 脚本原子地「取值 → 删除 → 移出脏集合」，避免并发下重复累加。

**3. 权限隔离**

- 拦截器解析 JWT 后把 `authId / authRole / authName` 写入请求上下文，业务层直接取用。
- 后端按角色做**双向**拦截：管理员访问 `/myArticle/**` 返回 403，员工访问 `/employee/**` 等管理接口同样 403。前端路由守卫只是体验优化，真正的边界在后端。
- 管理员侧的稿件接口只保留查询与审核，写操作接口在 Controller 层就没有暴露。

**4. 富文本 XSS 防护**

投稿和改稿两条写入路径都用 jsoup 白名单清洗：只保留常规排版标签、`style` 属性，`img` 的 `src` 仅允许 http/https。`script`、`iframe`、`onerror`、`javascript:` 等常见变形在入库前就被过滤，而不是靠前端渲染时兜底。

**5. Excel 导入**

导入先做全量校验（必填项、文件内账号重复、库内账号重复、部门是否存在），所有问题行一次性返回给前端，再用 `@Transactional` 统一写入。避免出现「导了一半、剩下一半报错」的中间状态。

**6. 投稿校验与频率控制**

- 后端做基础内容校验：标题 2~100 字、简介必填且不超过 200 字、正文转纯文本后至少 20 字、富文本长度上限 5 万字符、封面只接受 http/https 地址；前端表单用同一套规则做即时提示。
- 频率控制放 Redis：`SETNX` 间隔锁限制同一员工 60 秒内只能投一篇（防连点），`INCR` 按天计数限制每天最多 5 篇，TTL 到当天 24 点自动过期。
- 重复投稿检测：取该员工最近 5 分钟内的稿件，把标题和正文去掉标点空格后用字符二元组 Dice 系数计算相似度，两者都不低于 0.85 判为重复并拒绝；校验失败不占用间隔锁，改完可以立即重试。

**7. 内容安全检测**

- 敏感词：用 Hutool 的 DFA（`WordTree`）加载 `sensitive-words.txt` 词库，匹配标题、简介和正文；匹配前统一去空白标点、转小写，拦得住“傻 逼”这类简单变形；命中直接拒绝投稿并提示命中的词。
- 联系方式 / 外链：用正则识别手机号、微信号、QQ 号、邮箱、网址，只提示不硬拦——投稿接口在 `data` 里返回风险提示，前端弹警告；同时把提示写入 `article.risk_tip`，管理员审核列表的标题旁会显示红色「风险」标签并悬浮展示原因。改稿会重新计算，删掉联系方式后标记自动清除。
- 只对纯文本做检测，正文里图片的 `src` 外链不会误报。

## 快速开始

### 环境要求

- JDK 17+
- Maven 3.6+
- MySQL 5.7+
- Redis 5+
- Node.js 20.19+ 或 22.12+

### 1. 初始化数据库

```bash
mysql -uroot -p < springboot_pro/sql/init.sql
```

脚本会创建 `xm-pro` 库、建好 4 张表并写入演示数据（1 个管理员、14 名员工、4 个部门、14 篇文章）。

> `sql/` 下其余 `2026-12-06_*.sql` 是开发过程中的增量变更记录，全新初始化只需执行 `init.sql`。

### 2. 启动 Redis

```bash
redis-server
```

默认连接 `localhost:6379`，无密码。若你的 Redis 配置不同，改环境变量即可（见下文）。

### 3. 启动后端

```bash
cd springboot_pro
mvn spring-boot:run
```

服务运行在 `http://localhost:9090`。

### 4. 启动前端

```bash
cd vue
npm install
npm run dev
```

打开 `http://localhost:5173`。

## 演示账号

| 角色 | 账号 | 密码 |
| --- | --- | --- |
| 管理员 | `admin` | `123` |
| 员工 | `zhangwei` | `123` |

其余员工账号见 `employee` 表，密码同为 `123`。

## 配置说明

配置文件：`springboot_pro/src/main/resources/application.yml`。所有敏感项都支持环境变量覆盖，冒号后为本地开发默认值，**不改代码就能切换环境**。

| 环境变量 | 默认值 | 说明 |
| --- | --- | --- |
| `DB_HOST` / `DB_PORT` | `localhost` / `3306` | MySQL 地址 |
| `DB_NAME` | `xm-pro` | 数据库名 |
| `DB_USERNAME` / `DB_PASSWORD` | `root` / `123456` | 数据库账号 |
| `REDIS_HOST` / `REDIS_PORT` | `localhost` / `6379` | Redis 地址 |
| `JWT_SECRET` | 内置默认串 | 签名密钥，**部署时务必替换**为 32 位以上随机串 |
| `FILE_BASE_URL` | `http://localhost:9090` | 图片访问前缀 |

前端接口地址通过 `vue/.env.local` 配置（参考 `vue/.env.example`）：

```
VITE_API_BASE_URL=http://localhost:9090
```

## 目录结构

```
xm_pro/
├── vue/                          前端
│   ├── src/
│   │   ├── views/                页面（首页、部门、员工、文章审核、我的文章、文章广场…）
│   │   ├── router/               路由与登录/角色守卫
│   │   └── utils/request.js      Axios 封装（注入 Token、统一错误提示）
│   └── .env.example              接口地址示例
└── springboot_pro/               后端
    ├── src/main/java/com/it/
    │   ├── common/               拦截器、JWT、Redis Key、验证码、XSS 清洗
    │   ├── controller/           接口层
    │   ├── service/              业务层
    │   ├── mapper/               MyBatis 接口
    │   └── task/                 阅读量定时刷库
    ├── src/main/resources/mapper/  SQL 映射
    ├── sql/init.sql              全量初始化脚本
    └── files/                    上传的图片（文章封面）
```

## 已知限制

- 未做容器化与自动部署，目前仅支持本地运行。
- 阅读量采用「Redis 计数 + 定时刷库」，进程异常退出时最多丢失一分钟内的增量。
- 富文本清洗在写入侧完成，若后续开放外部内容接入，还需在网关层补 CSP 头。
- 上传文件存本地磁盘，多实例部署需换成对象存储。

## License

MIT
