# 测试入口（TESTING）

本文件是仓库根目录的测试索引入口。完整测试用例、环境、缺陷与未执行范围以 [`docs/测试/测试用例与验证记录.md`](docs/测试/测试用例与验证记录.md) 为准；本页汇总当前可重复执行的结果及演示数据脚本。

## 1. 快速运行自动化测试与打包

环境：JDK 11+（本轮实际 JDK 21，编译目标 11）、Maven 3.8+（本轮 3.9.16）。单元测试不需要 MySQL/Tomcat。

```bash
mvn clean package
```

Maven 的 `test` 阶段会自动编译并运行 `src/test/java` 下 JUnit Jupiter 5.10.2 测试，随后打包 `target/sms.war`；测试依赖为 `test` 作用域，不进入 WAR。

### 最近一次实际结果（v0.3，2026-12-30）

| 测试类 | 用例数 | 结果 | 覆盖 |
| --- | ---: | --- | --- |
| `com.sms.service.ScoreServiceTest` | 12 | 12 通过 | 4.0 制绩点分段、成绩合法/非法边界、加权平均与 GPA、五档分布、CSV、班级排名位置/无个人 rank 视图 |
| `com.sms.service.UserServiceTest` | 1 | 1 通过 | 管理端账号列表清空密码哈希（D-02 回归） |
| `com.sms.servlet.BaseServletTest` | 3 | 3 通过 | OPTIONS→204+Allow+空响应体；`requireParams` 缺失/全空白拒绝、齐全放行；不改数据库 |
| `com.sms.util.MD5UtilTest` | 2 | 2 通过 | 种子口令 `123456` 摘要、32 位小写十六进制格式 |
| `com.sms.util.ResultTest` | 3 | 3 通过 | 统一响应 `code/msg/data` 与重载契约 |
| **合计** | **21** | **21 通过，0 失败/错误/跳过** | `mvn -o clean package`：`BUILD SUCCESS`，WAR 不含测试类/真实数据库配置 |

关键算例：种子学生 student1 成绩 92.0/4.0 学分与 85.0/3.0 学分 → 加权平均分 `(92×4+85×3)/7 = 89.00`；GPA `(4.0×4+3.7×3)/7 = 27.1/7 → 3.87`（保留两位）。

辅助静态校验：管理员/教师页面内联 JavaScript 通过 `node --check`；`scripts/demo-data.sh` 通过 `bash -n` 语法检查（脚本未在真实 Tomcat 上执行，见下）。

## 2. 演示数据批量写入脚本（curl）

v0.3 新增 [`scripts/demo-data.sh`](scripts/demo-data.sh)，只调用现有公开业务接口（管理员登录→读取班级/课程→新增 3 名演示学生→逐个录入演示成绩），不需要新开后门接口，也不直接改数据库。依赖 `curl` 与 `python3`/`python`（解析 JSON）；Linux/macOS/Windows Git Bash 可用。

先按 [`DEPLOY.md`](DEPLOY.md) 初始化数据库、配置 `db.properties`、部署并启动 Tomcat 9，然后：

```bash
bash scripts/demo-data.sh
```

默认目标 `http://localhost:8080/sms`，管理员 `admin/123456`（演示种子）；可按环境覆盖：

```bash
BASE_URL=http://localhost:8080/sms \
DEMO_ADMIN_USER=admin DEMO_ADMIN_PASSWORD='你的管理员密码' \
DEMO_NEW_PASSWORD='123456' DEMO_SUFFIX=20261230 \
bash scripts/demo-data.sh
```

脚本每次用 `DEMO_SUFFIX`（默认时间戳）生成唯一用户名/学号，向种子中的第一个班级、第一门课程写入“演示学生甲/乙/丙”及成绩 88.5、92.0、76.0，最后打印账号清单。**仅用于个人演示库**；不会删除已有数据，重复执行会新增一批带新后缀的账号。当前验证状态：`bash -n` 通过；因本轮未启动 Tomcat/MySQL，未实际运行该脚本写入数据。

也可以不运行脚本，直接使用 `mysql -uroot -p < db/student_management.sql` 导入内置种子数据（注意该 SQL 会 DROP/CREATE 同名库）。脚本与种子数据都只用于本地课程演示。

## 3. 前端统计/排名验证说明

- v0.1/v0.2 的教师端已有课程均分、课程成绩分布条形图；管理员端已有班级均分、课程均分、班级成绩分布；学生端已有班级排名明细表。因此“成绩统计功能尚未实现前端展示”的笼统说法与代码不符。
- v0.3 补上此前确实缺少的**教师/管理员班级排名可视化**：管理员、教师“数据统计”页新增班级选择与加权平均分排名条形图，调用新接口 `/score?method=classRanking&classId=...`。教师仅能选择/查询自己授课或带班班级；无成绩学生显示“暂无”。
- 已验证：页面脚本语法（`node --check`）、后端编译、`rankingSummary` 纯函数单测。**未验证**：真实浏览器渲染、点击下拉、接口越权黑盒（需 Tomcat/MySQL），在详细测试记录中仍标“未执行”。

## 4. 覆盖边界（不要夸大）

- **已通过**：21 个不依赖数据库的纯业务规则/安全脱敏/基类 HTTP 单元测试；Maven 编译打包；WAR 清理结构；静态 `javax` 基线与 SQL 结构核对；更新页面 JS 语法；演示脚本 Bash 语法。
- **尚未运行**：真实 MySQL 8 一键建库、Tomcat 9 部署、三角色浏览器端到端、新排名条形图真实渲染与教师跨班越权 HTTP 测试、DAO/排名 SQL/事务/级联、上传/下载、CSV HTTP 响应头、并发与越权黑盒测试。它们在详细记录中标为“未执行”。
- **仍存在的主要风险**：旧接口对象级越权（D-01）、无盐 MD5/固定重置口令（D-03）、上传类型白名单缺失（D-04）、事务/级联不完整（D-05）、成绩修改留痕未实现（GAP-10）等；已修复项为管理端列表哈希外泄（D-02）、`NaN/Infinity` 绕过成绩范围校验（D-10）。

## 5. 测试代码结构

```text
src/test/java/com/sms/
├── service/
│   ├── ScoreServiceTest.java    # 12：成绩规则、GPA、排名摘要与 CSV
│   └── UserServiceTest.java     # 1：管理端响应脱敏回归
├── servlet/
│   └── BaseServletTest.java     # 3：OPTIONS 与通用必填校验
└── util/
    ├── MD5UtilTest.java         # 2：种子密码摘要兼容
    └── ResultTest.java          # 3：统一响应契约
```

> 测试由 AI 辅助编写，属于学生应理解的交付物；答辩时须能说明每个断言对应的业务规则、未覆盖范围，以及新增排名接口如何限制教师只读本人相关班级。
