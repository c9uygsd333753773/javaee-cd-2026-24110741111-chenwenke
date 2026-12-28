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
| 当前阶段 | 2026-12-28 首轮仓库与文档基线，待教师评审；不是最终答辩版本 |
| 需求版本 | v0.1（见需求规格说明书修订记录） |

## 必交材料导航

| 教师要求/课程规范 | 仓库位置 | 说明 |
| --- | --- | --- |
| README | [`README.md`](README.md) | 题目、技术栈、复现步骤、目录、AI 使用声明 |
| 数据库脚本 | [`db/student_management.sql`](db/student_management.sql) | 一键建库、10 张表、演示数据；已从旧 `sql/` 目录迁移 |
| AI 协作记录 | [`AI_LOG.md`](AI_LOG.md) | 时间、工具、目的、提示要点、产出、采纳与修改；区分历史回溯与本次实际协作 |
| 需求文档 | [`docs/需求/需求规格说明书.md`](docs/需求/需求规格说明书.md) | v0.1：角色、边界、用例、功能/非功能需求、业务规则、验收标准、风险 |
| 架构文档 | [`docs/设计/架构设计说明书.md`](docs/设计/架构设计说明书.md) | 分层/模块/部署图、运行时视图、ADR、技术债 |
| 数据库文档 | [`docs/设计/数据库设计说明书.md`](docs/设计/数据库设计说明书.md) | ER 图、10 表完整数据字典、范式、索引、一致性与安全 |
| 接口清单 | [`docs/设计/接口清单.md`](docs/设计/接口清单.md) | 9 个业务 Servlet、56 个 action、静态路由、已知问题 |
| 测试材料 | [`docs/测试/测试用例与验证记录.md`](docs/测试/测试用例与验证记录.md) | 实际已执行的构建/静态/纯函数验证；未运行的验收用例与缺陷登记单列 |
| 部署与使用 | [`DEPLOY.md`](DEPLOY.md)、[`docs/部署说明.md`](docs/部署说明.md)、[`docs/使用文档.md`](docs/使用文档.md)、[`docs/UML组件图.md`](docs/UML组件图.md) | 最短复现路径、详细部署、角色操作、组件图说明 |
| 前期过程证据 | [`docs/前期实验报告/`](docs/前期实验报告/) | 实验一至实验八原始报告（由旧仓库根目录归档迁移，未改写内容） |

## 功能概览

| 角色 | 已实现的主要能力（据源码） |
| --- | --- |
| 管理员 | 账号列表/删除/重置密码；教师、学生、班级、课程档案管理；课程–班级绑定/解绑；公告发布与删除；反馈回复/删除；成绩录入、修改、删除、导出与统计；资源查看/删除；个人资料与密码 |
| 教师 | 查看本人授课课程、相关班级与学生；按课程+班级查看/录入/修改/删除成绩；导出 CSV；查看课程均分/成绩分布；发布、查看本人、删除公告；回复反馈；上传/查看本人/删除课件；查看班级均分；个人资料与密码 |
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
├── AI_LOG.md
├── DEPLOY.md
├── pom.xml
├── .gitignore
├── db/
│   └── student_management.sql              # 建库 + 10 表 + 初始数据（DROP/CREATE，仅演示库）
├── docs/
│   ├── 需求/需求规格说明书.md               # v0.1
│   ├── 设计/架构设计说明书.md
│   ├── 设计/数据库设计说明书.md
│   ├── 设计/接口清单.md
│   ├── 测试/测试用例与验证记录.md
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
mvn clean package -DskipTests
# 产物：target/sms.war
```

本轮实际验证：编译 43 个源文件、`BUILD SUCCESS`、WAR 中 43 个类条目；详见[验证记录](docs/测试/测试用例与验证记录.md)。未在当前轮执行真实数据库/浏览器运行验收。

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

- **已实际执行**：Maven 编译打包、WAR 结构、`javax`/无 Jakarta 静态扫描、参数化 SQL 调用静态扫描、SQL 表/索引/种子行数静态核对、`ScoreService.gpaPoint/distribution` 31 项独立 Java 断言通过。
- **尚未执行**：在真实 MySQL 重建脚本、Tomcat 9 启动部署、三角色浏览器端到端、上传/下载与 CSV、越权与事务黑盒测试。测试记录中均标为“未执行”，不伪造通过结论。
- **重点风险**：部分接口只校验角色不校验对象归属（越权）、管理员账号列表可能返回 MD5 哈希、无盐 MD5/固定重置口令、CSRF/GET 可写、上传无类型白名单且文件落 web 根、无事务/外键与级联不完整、成功消息重载不一致等；详见需求文档 GAP-01～GAP-09、接口清单第 13 节、测试记录 D-01～D-09。

这些风险是本轮基线审计的公开结果，后续按教师评语与测试反馈修复后再提交版本更新提醒，不在 README 中隐去。

## AI 工具使用声明

- 前期（2026-11 至 2026-12-02，据归档报告）：使用 **Claude Code CLI** 辅助生成/审查 Servlet、DAO、SQL、JSTL、前端片段与报错解释，使用 **IntelliJ IDEA DeepSeek 插件**解释报错；曾识别并拒绝 Jakarta/Tomcat10/Spring Boot 3 等偏离课程基线的建议。
- 本次仓库整改（2026-12-28）：使用 **DeepSeek Harness** 辅助诊断仓库、整理目录/配置、编写需求/架构/数据库/接口/测试/README/AI_LOG 文档并执行构建与静态验证。真实令牌/密码未写入仓库或日志。
- 详细逐项记录见 [`AI_LOG.md`](AI_LOG.md)。AI 产出的文档与代码不能替代本人理解；答辩前学生应能解释分层、反射分发、权限过滤、成绩规则及已知缺陷的修复方案，并依据教师评语持续迭代。

## 版本管理与迭代约定

- `main` 为可运行主干，`dev` 为集成分支，功能整改在 `feature/*` 完成并通过 Pull Request 合入 `dev`，再合入 `main`。
- 本轮仓库迁移与基线材料在 `feature/repo-baseline` 分支提交，经 Pull Request 集成；历史两次 `Add files via upload` 提交保留以维持证据连续性，不伪造过去按周提交记录。后续按功能拆分小提交，信息采用 `类型(范围): 说明`。
- 课程设计三轮要求对同一仓库迭代：在平台点“版本更新提醒”后等待教师确认并发送评语，再到“评语历史”查看；每轮修改后更新需求文档修订记录/整改台账、测试记录、AI_LOG 并重新推送，再提醒。当前尚未收到教师评语，不预写评审结论。

## 说明与许可

- 本项目仅用于课程学习与教学演示；示例账号、数据均为虚构演示数据。
- 上线前须完成强哈希、对象级授权、事务/外键、上传安全、连接池与审计等加固。
