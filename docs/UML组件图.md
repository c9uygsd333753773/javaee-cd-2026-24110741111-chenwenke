# UML 组件图说明（供 Enterprise Architect 绘图）

本文档描述“学生综合管理系统”的**组件图（Component Diagram）**，可直接用于在 Enterprise Architect (EA) 中建模。

---

## 一、总体架构（分层）

系统采用典型 Java Web 分层架构，从外到内依次为：

```
┌─────────────────────────────────────────────────────────────┐
│  展示层 Presentation        HTML + CSS + JavaScript          │
│  (login.html / register.html / admin / teacher / student)    │
└──────────────────────────────┬──────────────────────────────┘
                               │ HTTP (JSON / multipart)
┌──────────────────────────────▼──────────────────────────────┐
│  控制器层 Controller         10 个 Servlet + BaseServlet      │
│  Filter: CharacterEncodingFilter / LoginFilter               │
└──────────────────────────────┬──────────────────────────────┘
                               │ 方法调用
┌──────────────────────────────▼──────────────────────────────┐
│  业务逻辑层 Service          9 个 Service 类                  │
└──────────────────────────────┬──────────────────────────────┘
                               │ 方法调用
┌──────────────────────────────▼──────────────────────────────┐
│  数据访问层 DAO              9 个 DAO + DBUtil               │
└──────────────────────────────┬──────────────────────────────┘
                               │ JDBC
┌──────────────────────────────▼──────────────────────────────┐
│  数据层 Data                 MySQL 数据库 + 文件存储(uploads) │
└─────────────────────────────────────────────────────────────┘
```

---

## 二、组件清单与职责

### 1. 展示层组件（`<<web page>>` / `<<artifact>>`）

| 组件名 | 说明 |
| --- | --- |
| `login.html` | 登录页 |
| `register.html` | 学生注册页 |
| `admin/index.html` | 管理员工作台（单页，含 11 个功能模块） |
| `teacher/index.html` | 教师工作台 |
| `student/index.html` | 学生工作台 |
| `css/style.css` | 公共样式 |
| `js/common.js` | 公共请求封装、上下文识别、登录态 |

### 2. 控制器层组件（`<<component>>`）

| 组件名 | 说明 |
| --- | --- |
| `BaseServlet` | 基类：反射分发 method 参数、JSON 输出、统一异常 |
| `UserServlet` | 登录、注册、退出、资料、密码、账号管理 |
| `StudentServlet` | 学生档案 CRUD |
| `TeacherServlet` | 教师档案 CRUD |
| `ClazzServlet` | 班级管理 |
| `CourseServlet` | 课程管理与课程-班级绑定 |
| `ScoreServlet` | 成绩录入/查询/GPA/排名/统计/导出 |
| `NoticeServlet` | 公告发布与查看 |
| `FeedbackServlet` | 反馈留言与回复 |
| `ResourceServlet` | 课件上传/下载/删除 |

### 3. 过滤器组件（`<<component>>`）

| 组件名 | 说明 |
| --- | --- |
| `CharacterEncodingFilter` | 全局 UTF-8 编码 |
| `LoginFilter` | 登录校验 + 角色权限拦截（/admin、/teacher、/student） |

### 4. 业务逻辑层组件（`<<component>>`）

| 组件名 | 说明 |
| --- | --- |
| `UserService` | 登录校验、注册、密码、账号删除 |
| `StudentService` | 学生档案业务、级联删除 |
| `TeacherService` | 教师档案业务 |
| `ClazzService` | 班级业务 |
| `CourseService` | 课程业务、班级绑定 |
| `ScoreService` | 成绩校验、GPA、排名、分布统计、CSV 导出 |
| `NoticeService` | 公告业务 |
| `FeedbackService` | 反馈业务 |
| `ResourceService` | 资源业务 |

### 5. 数据访问层组件（`<<component>>`）

| 组件名 | 说明 |
| --- | --- |
| `DBUtil` | 数据库连接、关闭、时间格式化 |
| `UserDao` / `StudentDao` / `TeacherDao` / `ClazzDao` / `CourseDao` / `ScoreDao` / `NoticeDao` / `FeedbackDao` / `ResourceDao` | 各实体 JDBC 数据访问 |

### 6. 数据层组件

| 组件名 | 说明 |
| --- | --- |
| `MySQL (student_management)` | 关系数据库（10 张表） |
| `uploads/` | 文件系统存储课件 |

---

## 三、组件接口（Provided / Required Interface）

- 展示层 **提供** 接口：`IView`（页面渲染、表单提交）
- 展示层 **依赖**（Required）：控制器层的 `IWebAPI`（HTTP JSON 接口）
- 控制器层 **提供** 接口：`IWebAPI`（`/user`、`/student`、`/teacher`、`/clazz`、`/course`、`/score`、`/notice`、`/feedback`、`/resource` 的 `method` 分发接口）
- 控制器层 **依赖**：业务层的 `IService` 接口
- 业务层 **提供**：`IService`；**依赖**：`IDAO`
- 数据访问层 **提供**：`IDAO`；**依赖**：`IDatabase`（JDBC）
- 数据层 **提供**：`IDatabase`、`IFileStore`

---

## 四、关键依赖关系（连线）

1. `admin/teacher/student/index.html` → `UserServlet`（HTTP）
2. `BaseServlet` ←─ 10 个业务 Servlet（继承/泛化关系）
3. 业务 Servlet → 对应 `*Service`（依赖）
4. `*Service` → 对应 `*Dao`（依赖）
5. `*Dao` → `DBUtil`（依赖）
6. `DBUtil` → `MySQL`（JDBC 连接）
7. `ResourceServlet` → `uploads/`（文件读写）
8. `LoginFilter` → 拦截 → 控制器层（保护 /admin、/teacher、/student）

---

## 五、在 EA 中绘图的步骤

1. **新建组件图**：`New Diagram → UML Structural → Component`。
2. 从工具箱（Toolbox）拖入：
   - `Component` —— 表示 Servlet、Service、DAO、Filter 等组件；
   - `Artifact` —— 表示 HTML/CSS/JS 文件、`sms.war`；
   - `Node` —— 表示 MySQL、文件存储；
   - `Interface`（lollipop 圆点=provided / socket 半圆=required）—— 表示 `IWebAPI`、`IService`、`IDAO` 等；
   - `Dependency` / `Assembly` / `Port` —— 连线。
3. **分层摆放**：用包（Package）或边界（Boundary）将四层框起来，从上到下排列。
4. **标注 stereotype**：给组件加 `<<component>>`、`<<web page>>`、`<<database>>`、`<<artifact>>`。
5. **连接关系**：
   - 页面 → Servlet 用 **Dependency**（标注 `HTTP/JSON`）；
   - Servlet → Service → DAO 用 **Dependency**（标注 `调用`）；
   - BaseServlet 与各 Servlet 用 **Generalization**（继承）；
   - DAO → DBUtil 用 **Dependency**；
   - DBUtil → MySQL 用 **Assembly**（或标注 `JDBC`）。
6. 保存导出为图片，插入课程报告。

---

## 六、文字版组件图（可快速还原）

```
[浏览器: HTML/CSS/JS 页面]
        │ HTTP/JSON
        ▼
[Filter: LoginFilter, CharacterEncodingFilter]
        │
        ▼
[Servlet 层: BaseServlet ─┬─ UserServlet
                          ├─ StudentServlet
                          ├─ TeacherServlet
                          ├─ ClazzServlet
                          ├─ CourseServlet
                          ├─ ScoreServlet
                          ├─ NoticeServlet
                          ├─ FeedbackServlet
                          └─ ResourceServlet]
        │ 调用
        ▼
[Service 层: UserService, StudentService, TeacherService,
            ClazzService, CourseService, ScoreService,
            NoticeService, FeedbackService, ResourceService]
        │ 调用
        ▼
[DAO 层: UserDao ... ResourceDao + DBUtil]
        │ JDBC
        ▼
[数据层: MySQL(student_management) + uploads/ 文件存储]
```
