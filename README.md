# 学生综合管理系统（Student Management System）

Java EE 及高级开发课程设计个人项目仓库。系统基于 **Java EE 8（`javax.servlet`）+ Servlet + JDBC + MySQL**，前端为 **静态 HTML + CSS + 原生 JavaScript**，通过 `fetch` 调用后端 JSON 接口，覆盖管理员、教师、学生三种角色的教学管理主流程。

## 课程设计信息

| 项目 | 内容 |
| --- | --- |
| 课程 | Java EE 及高级开发课程设计 |
| 学生 | 陈文可 |
| 学号 | 24110741111 |
| 班级 | 软件工程2班（据前期实验报告） |
| 选题 | 学生综合管理系统（教务与校园服务方向） |
| 抽题编号 | 前期归档材料未记录，待从平台抽题结果核对后补充；本仓库不编造编号 |
| 仓库地址 | <https://github.com/c9uygsd333753773/javaee-cd-2026-24110741111-chenwenke> |
| 仓库名 | `javaee-cd-2026-24110741111-chenwenke`（年份-学号-姓名拼音） |
| 当前阶段 | 2026-12-30 第 2 轮评语整改稿 v0.3；按学生要求本轮只提交仓库，不再发送平台提醒 |
| 需求版本 | v0.3（见需求规格说明书修订记录与两轮评语整改台账） |

## 必交材料导航

| 教师要求/课程规范 | 仓库位置 | 说明 |
| --- | --- | --- |
| README | [`README.md`](README.md) | 题目、技术栈、复现步骤、目录、AI 使用声明 |
| 数据库脚本 | [`db/student_management.sql`](db/student_management.sql) | 一键建库、10 张表、演示数据；已从旧 `sql/` 目录迁移 |
| AI 协作记录 | [`AI_LOG.md`](AI_LOG.md) | 时间、工具、目的、提示要点、产出、采纳与修改；含 AI-005 评语整改协作 |
| 需求文档 | [`docs/需求/需求规格说明书.md`](docs/需求/需求规格说明书.md) | v0.3：角色、边界、用例、功能/非功能需求、成绩计算专节、FR-SCO-09 排名可视化、GAP-10 留痕边界 |
| 架构文档 | [`docs/设计/架构设计说明书.md`](docs/设计/架构设计说明书.md) | v0.3：分层/模块/部署、登录算法、OPTIONS/同源 CORS 决策、统一 requireParams、技术债 |
| 数据库文档 | [`docs/设计/数据库设计说明书.md`](docs/设计/数据库设计说明书.md) | v0.3：ER 图、10 表完整数据字典、`student_no VARCHAR(20)` 再次复核、范式、索引与安全 |
| 接口清单 | [`docs/设计/接口清单.md`](docs/设计/接口清单.md) | v0.3：9 个业务 Servlet、57 个 action、classRanking 权限、CourseServlet.update 返回契约澄清 |
| 测试入口 | [`TESTING.md`](TESTING.md) | 根目录快速入口：如何运行 JUnit、21 个实际通过用例、覆盖边界、curl 演示数据脚本用法 |
| 测试材料（详细） | [`docs/测试/测试用例与验证记录.md`](docs/测试/测试用例与验证记录.md) | v0.3：构建/WAR/静态/JUnit/JS/Bash 证据、未运行验收用例与缺陷回归状态 |
| 评语整改记录（第 1 轮） | [`docs/过程/评语整改台账.md`](docs/过程/评语整改台账.md) | 第 1 轮 7 条逐项核实、采纳/不采纳理由、修改文件、验证与遗留风险 |
| 评语整改记录（第 2 轮） | [`docs/过程/第2轮评语整改台账.md`](docs/过程/第2轮评语整改台账.md) | 第 2 轮前轮整改核对、代码/提交建议、演示建议、文档一致性逐项查证与处置 |
| 部署与使用 | [`DEPLOY.md`](DEPLOY.md)、[`docs/部署说明.md`](docs/部署说明.md)、[`docs/使用文档.md`](docs/使用文档.md)、[`docs/UML组件图.md`](docs/UML组件图.md) | 最短复现路径、详细部署、角色操作、组件图说明 |
| 前期过程证据 | [`docs/前期实验报告/`](docs/前期实验报告/) | 实验一至实验八原始报告（由旧仓库根目录归档迁移，未改写内容） |

## 功能概览

| 角色 | 已实现的主要能力（据源码） |
| --- | --- |
| 管理员 | 账号列表/删除/重置密码；教师、学生、班级、课程档案管理；课程–班级绑定/解绑；公告发布与删除；反馈回复/删除；成绩录入、修改、删除、导出与统计；v0.3 按班级查看加权平均分排名条形图；资源查看/删除；个人资料与密码 |
| 教师 | 查看本人授课课程、相关班级与学生；按课程+班级查看/录入/修改/删除成绩；导出 CSV；查看课程均分/成绩分布；v0.3 按本人相关班级查看成绩排名条形图；发布、查看本人、删除公告；回复反馈；上传/查看本人/删除课件；个人资料与密码 |
| 学生 | 登录/注册；查看和修改本人档案；查看本人成绩、加权平均、GPA、班级排名；查看本班课程；查看全站+本班公告；提交/查看本人反馈；查看并访问课件；修改密码 |
| 访客 | 登录、学生自助注册；注册页读取班级列表（`/clazz?method=list` 当前公开） |

更精确的权限、异常与风险以[需求规格说明书](docs/需求/需求规格说明书.md)和[接口清单](docs/设计/接口清单.md)为准。已知对象级授权、MD5、无事务、上传类型限制等问题已如实登记为技术债，未把现状描述为生产级安全系统。

## 技术栈

| 层次 | 技术 |
| --- | --- |
| 后端 | Java EE 8、Servlet 4.0（`javax.servlet-api 4.0.1`，`provided`）、Filter、反射式 `BaseServlet` 分发 |
| 数据访问 | JDBC、`PreparedStatement`、DAO 手写 SQL、`DriverManager`（无连接池/事务框架） |
| 数据库 | MySQL 8.0、InnoDB、utf8mb4；驱动 `mysql-connector-j 8.0.33` |
| JSON/标签库 | Gson 2.10.1；`javax.servlet:jstl:1.2` 作为 Java EE 8 基线依赖保留，当前页面未使用 JSP/JSTL |
| 前端 | HTML5、CSS3、原生 JavaScript（`fetch`、`URLSearchParams`、`esc()` 转义），无外部 CDN/Node 运行时依赖 |
| 构建/运行 | Maven 3.8+、Java 编译目标 11、WAR（`target/sms.war`，`finalName=sms`）、Tomcat 9.0.x |

> **版本红线**：项目固定使用 Java EE 8 `javax.servlet.*` 与 **Tomcat 9**。Tomcat 10+ 已迁移到 `jakarta.servlet.*`，不能直接部署本项目。历史旧提交曾错误混入 Jakarta 依赖，本基线已统一修正。

## 目录结构

```text
javaee-cd-2026-24110741111-chenwenke/
├── README.md
├── TESTING.md
├── AI_LOG.md
├── DEPLOY.md
├── pom.xml
├── .gitignore
├── scripts/
│   └── demo-data.sh                         # curl 演示数据脚本（v0.3；语法已验证，未实跑）
├── db/
│   └── student_management.sql              # 建库 + 10 表 + 初始数据（DROP/CREATE，仅演示库）
├── docs/
│   ├── 需求/需求规格说明书.md               # v0.3，含 5.1 成绩公式、FR-SCO-09
│   ├── 设计/架构设计说明书.md               # v0.3
│   ├── 设计/数据库设计说明书.md             # v0.3
│   ├── 设计/接口清单.md                     # v0.3，57 action
│   ├── 测试/测试用例与验证记录.md           # 详细测试记录
│   ├── 过程/评语整改台账.md                 # 第 1 轮评语回应
│   ├── 过程/第2轮评语整改台账.md             # 第 2 轮评语回应
│   ├── 前期实验报告/                         # 8 份历史报告（docx）
│   ├── 部署说明.md / DEPLOY 详细版
│   ├── 使用文档.md / UML组件图.md
└── src/main/
    ├── java/com/sms/
    │   ├── entity/                          # 10 个实体
    │   ├── dao/                             # 9 个 DAO
    │   ├── service/                         # 9 个业务服务
    │   ├── servlet/                         # BaseServlet + 9 个业务 Servlet
    │   ├── filter/                          # 编码、登录/角色页面过滤
    │   └── util/                            # DBUtil、MD5Util、Result
    ├── resources/
    │   ├── db.properties.example            # 连接模板（已跟踪）
    │   └── db.properties                    # 本地真实配置（被忽略，不跟踪）
    └── webapp/
        ├── WEB-INF/web.xml
        ├── login.html / register.html / 404.html
        ├── css/style.css、js/common.js
        ├── admin/index.html、teacher/index.html、student/index.html
        └── uploads/.gitkeep                 # 运行上传目录，内容被忽略
└── src/test/java/com/sms/                   # JUnit 单元测试（5 类 21 用例）
```

## 从零复现

### 1. 环境

- JDK **11 或更高**（`maven.compiler.source/target=11`；JDK 8 无法按此配置编译，旧文档“JDK8 或11”已修正）；建议 JDK 11。
- Maven 3.8+（本轮用 Maven 3.9.16 验证）。
- **Tomcat 9.0.x**（不要 Tomcat 10+）。
- MySQL 8.0（库名 `student_management`，utf8mb4）。

### 2. 初始化数据库

```bash
mysql -uroot -p < db/student_management.sql
```

脚本会先 `DROP DATABASE IF EXISTS student_management`，再建库、10 张表并插入演示数据。**只可在个人演示/空库执行，已有数据的库不要运行。**

### 3. 创建本地数据库配置

仓库只跟踪模板；克隆后先复制再修改为本机账号：

```bash
# Linux/macOS/Git Bash
cp src/main/resources/db.properties.example src/main/resources/db.properties
# PowerShell
Copy-Item src/main/resources/db.properties.example src/main/resources/db.properties
```

编辑 `src/main/resources/db.properties` 的 `username/password` 等。连接串保留 `useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true`。该文件被 `.gitignore` 排除，禁止把真实密码/令牌写进仓库。

### 4. 构建

```bash
mvn clean package
# 自动运行 21 个 JUnit 用例；产物：target/sms.war
```

2026-12-30 v0.3 实际验证：主代码 43 个源文件、测试 5 个源文件编译通过；JUnit **21/21** 通过；`BUILD SUCCESS`；WAR 43 个主类条目、不含测试类/真实数据库配置；管理员/教师/学生页面内联 JS 与演示脚本 Bash 语法检查通过。详见[测试入口](TESTING.md)与[详细验证记录](docs/测试/测试用例与验证记录.md)。**尚未执行**真实 MySQL 重建、Tomcat 9 启动、浏览器渲染/端到端验收，演示脚本未实际写入。

### 5. 部署与访问

将 `target/sms.war` 复制到 `<TOMCAT9_HOME>/webapps/`，启动 Tomcat 9，访问：

```text
http://localhost:8080/sms/
```

默认跳转 `login.html`。最短验证步骤和常见错误见 [`DEPLOY.md`](DEPLOY.md)，IDEA 配置/故障排查见 [`docs/部署说明.md`](docs/部署说明.md)。

### 6. 演示账号

| 角色 | 用户名 | 初始密码 |
| --- | --- | --- |
| 管理员 | `admin` | `123456` |
| 教师 | `teacher1`、`teacher2` | `123456` |
| 学生 | `student1`、`student2`、`student3` | `123456` |

> 仅用于本地课程演示；密码在库中以无盐 MD5 保存。该弱口令/弱哈希不适用于生产，真实部署须更换并迁移强哈希。

### 7. 批量写入演示数据（可选，v0.3）

部署启动后可用 curl 脚本通过现有业务接口新增 3 名演示学生并录入成绩，无需手工逐条点击：

```bash
bash scripts/demo-data.sh
```

默认访问 `http://localhost:8080/sms`、管理员 `admin/123456`；可通过 `BASE_URL`、`DEMO_ADMIN_PASSWORD`、`DEMO_SUFFIX` 等环境变量覆盖。脚本依赖 `curl` 与 `python3/python`，每次生成新时间戳后缀，不删除已有数据，仅用于个人演示库。当前仅 `bash -n` 语法检查通过，未在真实 Tomcat 上执行，详细用法及边界见 [`TESTING.md`](TESTING.md)。

## 数据库概览

| 表 | 职责 |
| --- | --- |
| `user` | 三角色共用账号（用户名唯一、角色、显示信息） |
| `teacher` / `student` | 教师/学生档案，逻辑关联账号 |
| `clazz` / `course` | 班级、课程（可设班主任/授课教师） |
| `course_class` | 课程–班级多对多排课关联（组合唯一） |
| `score` | 学生–课程成绩（同生同课唯一，0–100 由 Service 校验） |
| `notice` / `feedback` / `resource` | 公告（ALL/CLASS）、留言回复、课件元数据 |

共 10 张表；脚本不声明物理外键，应用层维护逻辑关系；现有唯一键 5 个、普通索引 4 个。字段字典、ER 图、索引与一致性风险见[数据库设计说明书](docs/设计/数据库设计说明书.md)。

## 验证状态与已知风险

- **已实际执行（v0.3）**：`mvn -o clean package` BUILD SUCCESS；JUnit **21/21** 通过，新增排名摘要纯函数、BaseServlet OPTIONS/requireParams 3 项；既有 16 项回归全通过。页面内联 JS `node --check` 通过；`scripts/demo-data.sh` 的 `bash -n` 通过；WAR 43 主类、无测试类/真实数据库配置。
- **尚未执行**：真实 MySQL 重建脚本、Tomcat 9 启动部署、三角色浏览器端到端、新排名条形图真实渲染与教师跨班 HTTP 越权测试、DAO/排名 SQL/事务/级联、上传/下载与 CSV HTTP、演示脚本真实写入、越权黑盒测试。测试记录中均标为“未执行”，不伪造通过结论。
- **v0.2 已修复并回归**：管理员列表回传 MD5 哈希（D-02，`UserService.clearPasswords` + `UserServiceTest`）；`NaN`/±Infinity 绕过成绩范围校验（D-10，`ScoreService.validateScore` + `ScoreServiceTest`）。
- **仍存在的重点风险**：旧接口部分只校验角色不校验对象归属（越权 D-01；新 `classRanking` 已做教师相关班级校验）、无盐 MD5/固定重置口令（D-03）、CSRF/GET 可写、上传无类型白名单且文件落 web 根（D-04）、无事务/外键与级联不完整（D-05）、成绩修改留痕未实现（D-11/GAP-10）等；详见需求文档 GAP、接口清单第 13 节、测试记录 D-01～D-11。

这些风险是基线审计与评语整改的公开结果；真实问题已修并回归，未修项继续保留，下一轮重点补业务逻辑集成与测试覆盖。

## AI 工具使用声明

- 前期（2026-11 至 2026-12-02，据归档报告）：使用 **Claude Code CLI** 辅助生成/审查 Servlet、DAO、SQL、JSTL、前端片段与报错解释，使用 **IntelliJ IDEA DeepSeek 插件**解释报错；曾识别并拒绝 Jakarta/Tomcat10/Spring Boot 3 等偏离课程基线的建议。
- 首轮仓库整改（2026-12-28）：使用 **DeepSeek Harness** 辅助诊断仓库、整理目录/配置、编写需求/架构/数据库/接口/测试/README/AI_LOG 文档并执行构建与静态验证。真实令牌/密码未写入仓库或日志。
- 第 1 轮评语整改（2026-12-29，AI-005）：使用 **DeepSeek Harness** 辅助逐条查证评语、升级文档 v0.2、修复 D-02/D-10、新增 JUnit 测试与整改台账；对评语中引用不存在的 `SecurityUtil`/`student_id varchar(32)`/提交哈希等不照错误描述修改，已在台账公开证据。
- 第 2 轮评语整改（2026-12-30，AI-006）：使用 **DeepSeek Harness** 核对第二次反馈，升级文档 v0.3，新增班级排名接口/教师与管理员可视化、OPTIONS 与通用必填校验、curl 演示脚本与 5 个新 JUnit 用例；对“student 已改 varchar(32)”“PR #4 仅写功能完善”等不实引用保留证据，不伪造历史。按学生要求只提交仓库，不发送平台提醒。
- 详细逐项记录见 [`AI_LOG.md`](AI_LOG.md)。AI 产出的文档与代码不能替代本人理解；答辩前学生应能解释分层、反射分发、权限过滤、成绩规则及已知缺陷的修复方案，并依据教师评语持续迭代。

## 版本管理与迭代约定

- `main` 为可运行主干，`dev` 为集成分支，功能整改在 `feature/*` 完成并通过 Pull Request 合入 `dev`，再合入 `main`。
- 首轮仓库迁移与基线材料在 `feature/repo-baseline` 提交；第 1 轮评语整改在 `feature/feedback-round1` 提交（`type(scope): 动作+原因`），均经 Pull Request 集成；历史两次 `Add files via upload` 是前期真实记录，保留而不伪造/重写。
- 第 2 轮反馈已登记 `docs/过程/第2轮评语整改台账.md`，改动在 `feature/round2-demo` 分支提交并推送。按学生明确要求，本轮**只提交仓库，不再在平台提醒老师**；没有新的平台提醒回执或复评结论，不提前预写。

## 说明与许可

- 本项目仅用于课程学习与教学演示；示例账号、数据均为虚构演示数据。
- 上线前须完成强哈希、对象级授权、事务/外键、上传安全、连接池与审计等加固。
