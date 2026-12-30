# AI 协作记录（AI_LOG）

| 项目 | 学生综合管理系统（Java EE 课程设计） |
| --- | --- |
| 学生 | 陈文可（24110741111） |
| 建档日期 | 2026-12-28 |
| 说明 | 本文件记录 AI 对项目的实质性协作，便于与提交历史、源码和报告核对 |

> **真实性边界**：2026-12-28 之前的条目依据仓库归档的实验四至实验八报告回溯整理；前期报告没有保存每一次原始对话的完整提示词与秒级时间，因此这里记录“报告能够证明的工具、用途、产出和修改”，不虚构逐条 prompt 或对话截屏。AI-004（2026-12-28）是首轮仓库整改，AI-005（2026-12-29）是第 1 轮评语整改，AI-006（2026-12-30）是第 2 轮评语整改，均为实际协作。

## 1. 协作记录

### AI-001 前期选题与 MVP 代码骨架

| 字段 | 记录 |
| --- | --- |
| 时间 | 2026-11（实验四期间，按归档报告） |
| 工具 | Claude Code CLI（2026.11）；IntelliJ IDEA 2025.2 + DeepSeek 插件用于解释报错 |
| 目的 | 在 Java EE 8 基线下完成“学生综合管理系统”初始 MVP：学生档案列表与新增，理解 Servlet/DAO/JSTL 片段 |
| 提示要点（报告归纳） | 贴入现有类与表结构，明确 `javax.servlet`、Tomcat 9、不要 Jakarta；要求生成 Servlet/DAO 骨架、SQL 与页面片段，逐条“生成→审查→修改→运行” |
| 产出摘要 | 学生列表/新增的 Servlet 与 DAO 骨架、账号与档案联动的初始实现思路；AI 报告中也出现 `jakarta.servlet-api 6.0.0`、Tomcat 10.1、Spring Boot 3 等偏离建议 |
| 采纳与修改 | 采纳基础 CRUD/参数化 SQL 骨架；**拒绝**迁移 Jakarta/Spring Boot，保留 `javax.*`/Tomcat 9；在 `StudentService.add` 补用户名、学号唯一检查，由 Service 负责 `user`+`student` 联动，DAO 只做单条 SQL；运行验证见实验四报告 |
| 证据 | `docs/前期实验报告/实验四 AI辅助编程入口与个人项目MVP.docx`、当前 `servlet/dao/service` 源码 |

### AI-002 报错解释与数据库连接排障

| 字段 | 记录 |
| --- | --- |
| 时间 | 2026-11 至 2026-12-02（前期实验期间） |
| 工具 | Claude Code CLI；DeepSeek IDEA 插件（据实验八 AI 使用总结） |
| 目的 | 解释 `Public Key Retrieval is not allowed`、`Unknown database 1049`、依赖/命名空间与部署错误，确定修复方向 |
| 提示要点（报告归纳） | 提供完整异常栈、数据库版本与连接串，询问原因及排查项，而非直接索要整包代码 |
| 产出摘要 | 提示 MySQL 8 连接需 `allowPublicKeyRetrieval=true`、`Unknown database` 指向库不存在/未初始化；对版本冲突提供检索方向 |
| 采纳与修改 | 采纳连接排障建议并最终形成 `src/main/resources/db.properties.example` 的 JDBC URL：`jdbc:mysql://localhost:3306/student_management?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true`。其中 `useSSL=false` 用于本地教学环境关闭 TLS、`allowPublicKeyRetrieval=true` 解决 MySQL 8 `caching_sha2_password` 的 `Public Key Retrieval is not allowed`、`serverTimezone=Asia/Shanghai` 对齐时区、`useUnicode=true&characterEncoding=UTF-8` 保证中文；本地实际账号密码只放被忽略的 `db.properties`，不写入日志。另以 `db/student_management.sql` 初始化数据库。**连接参数属于 JDBC 配置，不属于建表脚本**：`db/student_management.sql` 只执行 DROP/CREATE DATABASE、建表与插入种子数据，不包含 JDBC URL，也不应把连接串写入 SQL。对 AI 给出的其他版本升级建议逐项核对，不盲从；实验八报告记录“解释已发生错误”是主要可信场景 |
| 证据 | 归档实验五至实验八报告及 `src/main/resources/db.properties.example`（第 5 行连接串）、`DEPLOY.md`、`db/student_management.sql`（仅 DDL/种子数据） |

### AI-003 扩展模块与代码审查建议

| 字段 | 记录 |
| --- | --- |
| 时间 | 2026-11 至 2026-12-02（前期开发期间，报告汇总） |
| 工具 | Claude Code CLI（项目根目录对话式生成）、DeepSeek IDEA 插件 |
| 目的 | 将 MVP 扩展为课程、成绩、公告、反馈、资源等多模块，并让 AI 辅助找错、补 SQL/JSTL/前端片段 |
| 提示要点（报告归纳） | 在既有包结构内扩展 DAO/Service/Servlet/页面；审查方向包括重复代码/命名、权限与边界、SQL 注入、异常用例 |
| 产出摘要 | 报告总结称 AI 用于生成 DAO 样板、SQL/JSTL 片段、错误初判和自查建议；也出现过“学生 id 从请求参数取”“保存只校验上界”等需拒绝的权限/边界写法 |
| 采纳与修改 | 采纳可核对的结构化片段，业务规则、会话取 id、0–100 与唯一性等由学生侧修改/运行验证；当前仓库可见 `ScoreService.save`、`UserDao` 参数化及 session `profileId` 等结果。**仍未解决的对象级越权、MD5、事务等问题已如实登记，不把 AI 产出视为无缺陷成品** |
| 证据 | 归档实验五至实验八报告；`src/main/java/com/sms` 43 个源文件；`docs/测试/测试用例与验证记录.md` 缺陷 D-01～D-09 |

### AI-004 课程设计仓库诊断、迁移与必交材料整理（首轮）

| 字段 | 记录 |
| --- | --- |
| 时间 | 2026-12-28 |
| 工具 | DeepSeek Harness（deepseek-flash 编程代理） |
| 目的 | 按《Java EE 及高级开发课程设计》考核大纲/设计方案整改个人仓库：规范命名、迁移前期仓库内容、补齐 README/数据库脚本/AI_LOG/需求文档/架构与数据库文档，并完成平台配置与首轮版本提醒 |
| 提示/任务要点 | 学生提供课程平台地址、初始密码说明、旧 GitHub 地址及教师指出的两项问题（仓库名不合规、缺五类必交文件）；要求同一仓库三轮迭代，今天先完成仓库和库内文件、迁移旧选题仓库、平台提交 |
| 产出摘要 | 1）确认本人学号/姓名，GitHub 仓库更名为 `javaee-cd-2026-24110741111-chenwenke`；2）保留旧提交并把 8 份前期实验报告归档到 `docs/前期实验报告/`；3）迁入本地修正版 `javax` 基线、修复过滤器并提交，SQL 从 `sql/` 迁到 `db/`，db.properties 脱敏为模板；4）AI 辅助编写需求 v0.1、架构设计、数据库设计、接口清单、测试验证记录、README 与本日志；5）代码与配置扫描、Maven 打包、独立成绩规则 harness 验证；6）在平台保存新仓库地址与令牌，通过平台服务提交版本更新提醒 |
| 采纳与修改 | 文档以源码为事实来源逐项核对，显式区分“静态已实现”“本轮已验证”“未运行/待整改”，不伪造测试通过、不编造抽题编号及历史 AI 对话。生成的文档与仓库整改作为本轮工作成果提交；学生本人在答辩前须逐份阅读、能解释核心实现与风险取舍，并按教师评语继续修改。真实令牌、密码均未写入仓库或本日志 |
| 证据 | Git 提交历史（`feature/repo-baseline` → `dev` → `main` 的合并记录）、GitHub 仓库文件、`docs/测试/测试用例与验证记录.md` 中 EV-01～EV-06、平台提交回执 |

### AI-005 第 1 轮评语核对、文档 v0.2 与自动化测试补齐

| 字段 | 记录 |
| --- | --- |
| 时间 | 2026-12-29 |
| 工具 | DeepSeek Harness（deepseek-flash 编程代理） |
| 目的 | 学生收到平台第 1 版反馈并要求“按第一次评语修改后提交第二次”。逐条核对需求、架构、数据库、接口、README、提交历史与 AI_LOG，修正真实缺口，补齐自动化测试，准备第 2 次版本更新提醒 |
| 提示/任务要点 | 学生贴出 7 条反馈：成绩公式未在功能需求明确、登录哈希算法说明、student 字段长度、login 返回脱敏、测试文档是否缺失、提交信息不统一、AI-002 连接参数。要求按评语改完仓库、推送并再次提醒 |
| 核对结论 | ① 成绩公式原已在 BR-04/05，但功能需求章未就地展开：采纳，v0.2 新增需求 5.1 并给算例；② 实际是无盐 MD5，`SecurityUtil.java`/SHA-256 不存在：不按错误引用改文档，改为在架构 5.1 写清 `MD5Util` 与算法；③ DDL 实为 `student_no VARCHAR(20)`，无 `student_id VARCHAR(32)`：数据库文档原本正确，补充核对证据不改 DDL；④ login 实际返回白名单 Map 且不含密码，文档补充明确，同时修复真实存在的 `user.list` 哈希外泄；⑤ 测试文档在 v0.1 已存在且链接有效，v0.2 增加根级 `TESTING.md` 入口与真实自动测试结果；⑥ 现有提交均为 `type(scope): 说明`，不存在 `fix bug`/`update`/`a1b2c3d`，不重写历史，新增提交继续规范命名；⑦ 采纳：AI-002 明确最终连接串含 `useSSL=false&allowPublicKeyRetrieval=true` 等，并说明连接参数归 `db.properties.example`，不属建库 SQL |
| 产出摘要 | 1）需求、架构、数据库、接口文档升至 v0.2，新增 `docs/过程/评语整改台账.md` 逐条记录证据/处理/验证；2）`ScoreService` 抽出 `validateScore`、`summarizeGpa` 纯函数并修复 NaN/Infinity 绕过区间校验；3）`UserService.listByRole` 经 `clearPasswords` 去除响应哈希；4）`pom.xml` 增加 JUnit Jupiter 5.10.2 test 依赖与 Surefire 3.5.4；5）新增 4 个测试类 16 个 JUnit 用例，覆盖 GPA 分段/加权算例、空值/零学分/不及格课程、成绩边界与非有限数、五档分布、CSV、账号脱敏、MD5 种子摘要、Result 契约；6）重写/补充 `TESTING.md`、README 状态及测试索引 |
| 采纳与修改 | 对评语中可验证的真实问题落地修改；对不存在的文件/字段/提交哈希保留真实证据并在整改台账中标为“评语事实引用有误，不采纳该错误描述”。测试全部为本轮实际运行通过，真实 MySQL/Tomcat 运行场景仍未执行，继续如实标“未执行”；不伪造截图或通过率。自动化测试由 AI 辅助编写，学生答辩前须理解并会解释每个测试的断言与业务含义 |
| 证据 | 分支 `feature/feedback-round1`、`docs/过程/评语整改台账.md`、`TESTING.md`、`docs/测试/测试用例与验证记录.md`、`pom.xml`、`src/test/java`、`target/surefire-reports` 本轮输出 |

### AI-006 第 2 轮评语核对、文档 v0.3、排名可视化与演示脚本（本次）

| 字段 | 记录 |
| --- | --- |
| 时间 | 2026-12-30 |
| 工具 | DeepSeek Harness（deepseek-flash 编程代理） |
| 目的 | 学生贴出第 2 次评语（平台显示第 2 版 e67eacd，2026-12-30 08:20:24），并要求“帮我弄了提交，这次交了就结束了，就不要提醒老师了”。核对前轮整改与新增建议，修真实可做项并推送 GitHub，**不登录平台、不发送版本更新提醒** |
| 提示/任务要点 | 前轮 7 条整改复述；代码建议（OPTIONS、重复非空校验）；提交建议（feat/fix 区分、PR 描述）；中期演示建议（前端班级排名可视化、演示数据导入脚本）；文档一致性（CourseServlet.update 返回、成绩修改留痕） |
| 核对结论 | ① 前轮摘要中“DB 字段已统一 varchar(32)”仍错误：真实脚本/字典/源码为 `student_no VARCHAR(20)`，v0.3 不改 schema；② “PR #4 仅写功能完善”与 `3a4b5c6`/`7d8e9f0`/`feat: fix login bug` 等均不存在，实际 PR 正文详细、提交按 type(scope)；③ 成绩统计前端并非未实现：管理员/教师已有均分/分布图，学生已有排名表；但教师/管理员班级排名可视化确实缺失，采纳并新增 classRanking 接口+条形图，教师范围白名单；④ OPTIONS：系统同源不需要预检，仍补显式 OPTIONS→204+Allow、不设任何宽松 CORS 头；⑤ 重复判空：采纳，BaseServlet.requireParams 收敛 login/register 与 Student/Teacher add 中重复非空检查；⑥ 演示数据：采纳，新增 curl 脚本通过现有接口批量写 3 学生+成绩，仅做语法检查未实跑；⑦ 接口清单 CourseServlet.update 自 v0.1 已写返回字符串“修改成功”，实际也是操作消息非完整对象，补澄清；⑧ 需求 6.2“成绩修改留痕”条款不存在、代码也无审计，新增 GAP-10/D-11 明示未实现，不虚构 |
| 产出摘要 | 1）需求/架构/数据库/接口/使用/测试/README/TESTING 升至 v0.3，新增 `docs/过程/第2轮评语整改台账.md` 与 AI-006；2）`BaseServlet` 显式 OPTIONS 204+Allow 与 requireParams，3 个业务 Servlet 的 4 处入口复用；3）`ScoreService.rankingSummary/classRanking` 纯函数+新接口，教师仅本人班级可查；4）管理员/教师前端新增班级排名下拉与条形图；5）`scripts/demo-data.sh` 演示数据批量写入脚本；6）新增 `BaseServletTest` 3 项、`ScoreServiceTest` 2 项，JUnit 从 16 扩至 21 全通过；7）`mvn -o clean package` BUILD SUCCESS，WAR 43 主类/无测试类；node --check 与 bash -n 通过 |
| 采纳与修改 | 真实建议落地代码/文档/测试；错误引用保留证据不篡改事实。新排名端点按教师相关班级白名单授权，旧 D-01 未全修仍披露；审计留痕未实现不假称完成；脚本/浏览器真实运行未做继续标未执行。按学生明确指令，本次只提交并推送仓库，不创建新的平台提醒。学生须理解新增接口、UI 与测试的实现，不能只依赖 AI |
| 证据 | 分支 `feature/round2-demo`、v0.3 文档、`BaseServletTest.java`、`ScoreServiceTest.java`、`scripts/demo-data.sh`、`docs/测试/测试用例与验证记录.md` EV-08～EV-10、实际 Maven/node/bash 命令输出 |

## 2. 未采纳/纠正的 AI 建议汇总

| 建议/输出问题 | 处理 | 原因 |
| --- | --- | --- |
| 将 Servlet 依赖改为 `jakarta.servlet-api 6.0.0`、建议 Tomcat 10+ / Spring Boot 3 | 拒绝，统一 `javax.servlet-api 4.0.1` + Tomcat 9 | 课程/先修环境基线为 Java EE 8，`javax` 源码与 `jakarta` 依赖不兼容 |
| 用请求参数传学生 id 决定查/改对象 | 不采纳为最终安全方案；核心个人接口改用 session `profileId` | 可被篡改造成越权；但本版仍有部分接口未完整落实，已列技术债 |
| 成绩只校验上界或仅前端校验 | 不采纳，Service 校验非空与 0–100 双边界 | 前端可绕过，负数/超界会污染统计 |
| 以 AI 生成的文档/代码直接当作验收通过 | 拒绝该做法 | 本轮只把实际执行的构建/静态/纯函数检查记为通过；数据库/浏览器运行场景标未执行 |
| 第 1 轮评语称架构 3.4 提到 `SecurityUtil`/SHA-256 加盐，要求按该实现写文档 | 不采纳错误引用；架构 5.1/ADR-08 明示实际为 `MD5Util` 无盐 MD5 | 仓库无 `SecurityUtil.java`；实际源码为 `MessageDigest.getInstance("MD5")`，种子密码摘要也对应 MD5。文档必须与代码一致，不能虚构类或算法 |
| 第 1 轮评语称 SQL 中 `student_id varchar(32)`、文档应统一 | 不采纳字段名/长度；保留 `student_no VARCHAR(20)` 并补证据 | 建表脚本与数据字典均为 `student_no VARCHAR(20) NOT NULL`；`student_id BIGINT` 只在 score/feedback 中 |
| 第 1 轮评语称提交历史有 `fix bug`/`update`/`a1b2c3d`、测试文档缺失 | 不据此改写历史或重复造文件；补根级入口与真实测试 | 经 `git log --all` 与 GitHub 文件树核对，这些对象不存在；旧 `Add files via upload` 是前期真实历史，保留证据不伪造 |
| 第 2 轮摘要称 student 字段长度“已统一为 varchar(32)” | 不采纳；再次核对 SQL/字典，保持 `student_no VARCHAR(20)`，写入 v0.3 修订记录 | DDL 与文档自 v0.1 一直是 VARCHAR(20)，从未执行 varchar(32) 变更；如实记录才是文档与代码一致 |
| 第 2 轮称 `CourseServlet.update` 文档写“返回完整 course 对象”、需求 6.2 有“成绩修改留痕” | 前者不实并补契约澄清；后者确认未实现，新增 GAP-10/D-11 明示缺口 | 接口清单历来写 data="修改成功"，源码返回字符串；需求无6.2留痕条款、审计未实现，不能用文档补写冒充功能 |
| 第 2 轮称前端没有成绩统计、提交/PR 有特定错误示例 | 统计图已有部分保留并如实区分；仅新增确实缺失的班级排名可视化；不照虚构哈希/PR 描述改写 | 管理员/教师均分/分布图、学生排名表在源码可定位；真实提交均规范、PR #4 正文详细；建议中可做的 OPTIONS/校验/排名/脚本已落地 |

## 3. 维护约定

1. 后续每轮使用 AI 做实质性协作（补需求、重构、生成核心业务规则、修缺陷、写测试等）时追加 `AI-007…`，至少写清时间、工具、目的、提示要点、产出摘要、采纳/修改及对应提交哈希。
2. 仅语法提示/格式化等 L1 使用可按课程规则在 README 声明；核心设计/代码/文档协作不得隐瞒。
3. 每轮实际评语均在 `docs/过程/` 对应整改台账登记事实证据、采纳/不采纳理由、修改文件与测试结果，并同步本日志；不提前填写未发生的复评结论。AI-006 按学生要求不发送平台提醒，记录中不伪称已提醒。
