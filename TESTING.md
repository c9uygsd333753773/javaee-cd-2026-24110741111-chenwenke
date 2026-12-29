# 测试入口（TESTING）

本文件是仓库根目录的测试索引入口，避免中文目录在部分采集环境中不易发现。完整测试用例、环境、缺陷和未执行范围以 [`docs/测试/测试用例与验证记录.md`](docs/测试/测试用例与验证记录.md) 为准；本页只汇总当前可重复执行的结果。

## 快速运行

环境：JDK 11+（本轮实际 JDK 21，编译目标 11）、Maven 3.8+（本轮 3.9.16）。单元测试不需要 MySQL/Tomcat。

```bash
mvn clean package
```

Maven 的 `test` 阶段会自动编译并运行 `src/test/java` 下的 JUnit Jupiter 5.10.2 测试，随后打包 `target/sms.war`；测试依赖为 `test` 作用域，不会进入 WAR。

## 最近一次实际结果（2026-12-29）

| 测试类 | 用例数 | 结果 | 覆盖 |
| --- | ---: | --- | --- |
| `com.sms.service.ScoreServiceTest` | 10 | 10 通过 | 4.0 制绩点分段、成绩合法/非法边界、加权平均与 GPA、五档分布、CSV |
| `com.sms.service.UserServiceTest` | 1 | 1 通过 | 管理端账号列表清空密码哈希（D-02 回归） |
| `com.sms.util.MD5UtilTest` | 2 | 2 通过 | 种子口令 `123456` 摘要、32 位小写十六进制格式 |
| `com.sms.util.ResultTest` | 3 | 3 通过 | 统一响应 `code/msg/data` 与重载契约 |
| **合计** | **16** | **16 通过，0 失败/错误/跳过** | `mvn clean package`：`BUILD SUCCESS` |

关键算例：种子学生 student1 成绩 92.0/4.0 学分与 85.0/3.0 学分 → 加权平均分 `(92×4+85×3)/7 = 89.00`；GPA `(4.0×4+3.7×3)/7 = 27.1/7 → 3.87`（保留两位）。

## 覆盖边界（不要夸大）

- **已通过**：上述不依赖数据库的纯业务规则/安全脱敏函数、Maven 编译、WAR 结构、静态 `javax` 基线与 SQL 结构核对。
- **尚未运行**：真实 MySQL 8 一键建库、Tomcat 9 部署、三角色浏览器端到端、DAO/事务/排名 SQL、上传/下载、CSV HTTP 响应头、并发与越权黑盒测试。它们在详细记录中标为“未执行”，下一轮优先补集成测试。
- **仍存在的主要风险**：对象级越权（D-01）、无盐 MD5/固定重置口令（D-03）、上传类型白名单缺失（D-04）、事务/级联不完整（D-05）等；已修复项为管理端列表哈希外泄（D-02）与 `NaN/Infinity` 绕过成绩范围校验（D-10）。

## 测试代码结构

```text
src/test/java/com/sms/
├── service/
│   ├── ScoreServiceTest.java    # 成绩业务规则与 CSV
│   └── UserServiceTest.java     # 管理端响应脱敏回归
└── util/
    ├── MD5UtilTest.java         # 种子密码摘要兼容
    └── ResultTest.java          # 统一响应契约
```

> 测试由 AI 辅助编写，属于学生应理解的交付物；答辩时须能说明每个断言对应的业务规则和尚未覆盖的范围。
