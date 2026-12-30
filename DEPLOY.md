# DEPLOY.md — 从零复现本项目（Java EE 8 + Tomcat 9）

本文件只写“最短可复现路径”。更细的 IDEA 配置、故障排查、替代方案见 [`docs/部署说明.md`](docs/部署说明.md)。

## 1. 环境

| 项 | 要求 |
| --- | --- |
| JDK | **11 或更高**（`pom.xml` 编译目标为 11；推荐 JDK 11） |
| Maven | 3.8+（本轮验证用 3.9.16） |
| Tomcat | **9.0.x**（不接受 10+，命名空间已改为 Jakarta） |
| MySQL | 8.0（5.7 亦可），库名 `student_management` |
| 端口 | 8080 未占用 |

## 2. 初始化数据库

```bash
mysql -uroot -p < db/student_management.sql
```

脚本会先删除同名库（**只用于空库/本地演示，已有数据的库不要执行**），再创建 `student_management` 库、10 张表与演示账号。

## 3. 配置连接

仓库只跟踪模板 `src/main/resources/db.properties.example`。先复制为同目录 `db.properties`，再把 `username` / `password` 改成自己的 MySQL 账号；`db.properties` 已被 `.gitignore` 排除，不要提交真实密码：

```bash
cp src/main/resources/db.properties.example src/main/resources/db.properties
```

连接串必须保留：

```
useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true
```

## 4. 构建

```bash
mvn clean package
# 产物：target/sms.war
# 自动运行 JUnit；已验证：2026-12-30 主代码 43 个源文件 + 5 个测试类，21/21 通过，BUILD SUCCESS
```

## 5. 部署到 Tomcat 9

```bash
cp target/sms.war <TOMCAT9_HOME>/webapps/
<TOMCAT9_HOME>/bin/startup.sh      # Windows: bin\startup.bat
```

## 6. 验证（三步都要有输出）

1. 启动日志包含版本与部署成功两行：

   ```
   Server version: Apache Tomcat/9.0.x
   Deployment of web application archive [.../sms.war] has finished in [...] ms
   ```

2. 静态入口可访问：

   ```bash
   curl -I http://localhost:8080/sms/login.html
   # HTTP/1.1 200
   ```

3. 登录接口通（返回 JSON，含 `code` 字段）：

   ```bash
   curl -s "http://localhost:8080/sms/user?method=login" \
        -d "username=admin&password=123456"
   ```

   浏览器访问 `http://localhost:8080/sms/`，用 `admin / 123456` 登录能看到管理员首页，即为通过。

## 7. 常见失败点

| 现象 | 原因 |
| --- | --- |
| `NoClassDefFoundError: javax/servlet/http/HttpServlet` | 用了 Tomcat 10+，换回 9.0.x |
| `ClassNotFoundException: com.mysql.cj.jdbc.Driver` | 驱动没进 `WEB-INF/lib`，重新 `package` 并确认 |
| `Public Key Retrieval is not allowed` | 连接串缺 `allowPublicKeyRetrieval=true` |
| 登录页 404 | 上下文路径与访问网址不一致，或访问了 `/` 而非 `/sms/` |
