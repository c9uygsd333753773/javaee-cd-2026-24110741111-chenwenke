-- =============================================================
-- 学生综合管理系统 数据库脚本
-- 数据库名: student_management
-- 字符集: utf8mb4
-- 默认账号密码均为: 123456 (MD5 密文存储)
-- =============================================================

DROP DATABASE IF EXISTS student_management;
CREATE DATABASE student_management DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE student_management;

-- -------------------------------------------------------------
-- 1. 用户账号表（管理员/教师/学生 三种角色共用）
-- -------------------------------------------------------------
CREATE TABLE `user` (
  `id`         BIGINT       NOT NULL AUTO_INCREMENT,
  `username`   VARCHAR(50)  NOT NULL COMMENT '登录名',
  `password`   VARCHAR(64)  NOT NULL COMMENT 'MD5 加密后的密码',
  `role`       VARCHAR(20)  NOT NULL COMMENT '角色: ADMIN/TEACHER/STUDENT',
  `name`       VARCHAR(50)  DEFAULT NULL COMMENT '真实姓名',
  `email`      VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
  `phone`      VARCHAR(20)  DEFAULT NULL COMMENT '联系电话',
  `created_at` DATETIME     DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户账号表';

-- -------------------------------------------------------------
-- 2. 班级表
-- -------------------------------------------------------------
CREATE TABLE `clazz` (
  `id`              BIGINT      NOT NULL AUTO_INCREMENT,
  `name`            VARCHAR(50) NOT NULL COMMENT '班级名称',
  `grade`           VARCHAR(20) DEFAULT NULL COMMENT '年级，如 2023级',
  `head_teacher_id` BIGINT      DEFAULT NULL COMMENT '班主任（教师表 id）',
  `created_at`      DATETIME    DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='班级表';

-- -------------------------------------------------------------
-- 3. 教师档案表
-- -------------------------------------------------------------
CREATE TABLE `teacher` (
  `id`         BIGINT      NOT NULL AUTO_INCREMENT,
  `user_id`    BIGINT      NOT NULL COMMENT '关联账号',
  `teacher_no` VARCHAR(20) NOT NULL COMMENT '工号',
  `name`       VARCHAR(50) DEFAULT NULL,
  `gender`     VARCHAR(10) DEFAULT NULL,
  `phone`      VARCHAR(20) DEFAULT NULL,
  `title`      VARCHAR(50) DEFAULT NULL COMMENT '职称',
  `created_at` DATETIME    DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_teacher_no` (`teacher_no`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教师档案表';

-- -------------------------------------------------------------
-- 4. 学生档案表
-- -------------------------------------------------------------
CREATE TABLE `student` (
  `id`              BIGINT       NOT NULL AUTO_INCREMENT,
  `user_id`         BIGINT       NOT NULL COMMENT '关联账号',
  `student_no`      VARCHAR(20)  NOT NULL COMMENT '学号',
  `name`            VARCHAR(50)  DEFAULT NULL,
  `gender`          VARCHAR(10)  DEFAULT NULL,
  `phone`           VARCHAR(20)  DEFAULT NULL,
  `address`         VARCHAR(200) DEFAULT NULL COMMENT '住址',
  `class_id`        BIGINT       DEFAULT NULL COMMENT '所属班级',
  `enrollment_year` VARCHAR(10)  DEFAULT NULL COMMENT '入学年份',
  `created_at`      DATETIME     DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_student_no` (`student_no`),
  KEY `idx_user` (`user_id`),
  KEY `idx_class` (`class_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生档案表';

-- -------------------------------------------------------------
-- 5. 课程表
-- -------------------------------------------------------------
CREATE TABLE `course` (
  `id`         BIGINT        NOT NULL AUTO_INCREMENT,
  `name`       VARCHAR(100)  NOT NULL COMMENT '课程名称',
  `credit`     DECIMAL(4,1)  DEFAULT 0.0 COMMENT '学分',
  `teacher_id` BIGINT        DEFAULT NULL COMMENT '授课教师',
  `created_at` DATETIME      DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_teacher` (`teacher_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程表';

-- -------------------------------------------------------------
-- 6. 课程-班级关联表（一门课可授多个班）
-- -------------------------------------------------------------
CREATE TABLE `course_class` (
  `id`        BIGINT NOT NULL AUTO_INCREMENT,
  `course_id` BIGINT NOT NULL,
  `class_id`  BIGINT NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_course_class` (`course_id`, `class_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程-班级关联表';

-- -------------------------------------------------------------
-- 7. 成绩表
-- -------------------------------------------------------------
CREATE TABLE `score` (
  `id`         BIGINT        NOT NULL AUTO_INCREMENT,
  `student_id` BIGINT        NOT NULL,
  `course_id`  BIGINT        NOT NULL,
  `score`      DECIMAL(5,2)  DEFAULT NULL COMMENT '成绩 0-100',
  `created_at` DATETIME      DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_student_course` (`student_id`, `course_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='成绩表';

-- -------------------------------------------------------------
-- 8. 公告通知表
-- -------------------------------------------------------------
CREATE TABLE `notice` (
  `id`             BIGINT       NOT NULL AUTO_INCREMENT,
  `title`          VARCHAR(200) NOT NULL COMMENT '标题',
  `content`        TEXT         COMMENT '正文',
  `publisher_id`   BIGINT       DEFAULT NULL COMMENT '发布人 id（按角色对应 user.id）',
  `publisher_role` VARCHAR(20)  DEFAULT NULL COMMENT '发布人角色',
  `scope`          VARCHAR(20)  DEFAULT 'ALL' COMMENT '范围: ALL全站 / CLASS班级',
  `class_id`       BIGINT       DEFAULT NULL COMMENT '班级公告的目标班级',
  `created_at`     DATETIME     DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告通知表';

-- -------------------------------------------------------------
-- 9. 反馈留言表
-- -------------------------------------------------------------
CREATE TABLE `feedback` (
  `id`         BIGINT      NOT NULL AUTO_INCREMENT,
  `student_id` BIGINT      NOT NULL COMMENT '提交学生',
  `content`    TEXT        NOT NULL COMMENT '留言内容',
  `reply`      TEXT        COMMENT '回复内容',
  `status`     VARCHAR(20) DEFAULT 'UNREPLIED' COMMENT 'UNREPLIED未回复 / REPLIED已回复',
  `reply_time` DATETIME    DEFAULT NULL,
  `created_at` DATETIME    DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='反馈留言表';

-- -------------------------------------------------------------
-- 10. 教学资源（课件）表
-- -------------------------------------------------------------
CREATE TABLE `resource` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT,
  `teacher_id`  BIGINT       DEFAULT NULL COMMENT '上传教师',
  `course_id`   BIGINT       DEFAULT NULL COMMENT '关联课程（可空）',
  `filename`    VARCHAR(255) NOT NULL COMMENT '原始文件名',
  `stored_name` VARCHAR(255) NOT NULL COMMENT '存储文件名（UUID 去重）',
  `path`        VARCHAR(255) DEFAULT NULL COMMENT '相对存储路径',
  `description` VARCHAR(500) DEFAULT NULL COMMENT '说明',
  `created_at`  DATETIME     DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教学资源表';

-- =============================================================
-- 初始数据（密码均为 123456）
-- =============================================================

-- 账号
INSERT INTO `user` (username, password, role, name, email, phone) VALUES
('admin',    'e10adc3949ba59abbe56e057f20f883e', 'ADMIN',   '系统管理员', 'admin@school.edu',   '13800000000'),
('teacher1', 'e10adc3949ba59abbe56e057f20f883e', 'TEACHER', '张老师',     'zhang@school.edu',   '13800000001'),
('teacher2', 'e10adc3949ba59abbe56e057f20f883e', 'TEACHER', '王老师',     'wang@school.edu',    '13800000002'),
('student1', 'e10adc3949ba59abbe56e057f20f883e', 'STUDENT', '李同学',     'li@school.edu',      '13900000001'),
('student2', 'e10adc3949ba59abbe56e057f20f883e', 'STUDENT', '陈同学',     'chen@school.edu',    '13900000002'),
('student3', 'e10adc3949ba59abbe56e057f20f883e', 'STUDENT', '赵同学',     'zhao@school.edu',    '13900000003');

-- 教师档案
INSERT INTO `teacher` (user_id, teacher_no, name, gender, phone, title) VALUES
(2, 'T001', '张老师', '男', '13800000001', '讲师'),
(3, 'T002', '王老师', '女', '13800000002', '副教授');

-- 班级
INSERT INTO `clazz` (name, grade, head_teacher_id) VALUES
('计算机2301班', '2023级', 1),
('计算机2302班', '2023级', 2);

-- 学生档案
INSERT INTO `student` (user_id, student_no, name, gender, phone, address, class_id, enrollment_year) VALUES
(4, '2023001', '李同学', '男', '13900000001', '北京市海淀区', 1, '2023'),
(5, '2023002', '陈同学', '女', '13900000002', '上海市浦东新区', 1, '2023'),
(6, '2023003', '赵同学', '男', '13900000003', '广州市天河区', 2, '2023');

-- 课程
INSERT INTO `course` (name, credit, teacher_id) VALUES
('Java程序设计', 4.0, 1),
('数据库原理',   3.0, 1),
('计算机网络',   3.0, 2);

-- 课程-班级关联
INSERT INTO `course_class` (course_id, class_id) VALUES
(1, 1), (2, 1), (3, 2);

-- 成绩
INSERT INTO `score` (student_id, course_id, score) VALUES
(1, 1, 92.0), (1, 2, 85.0),
(2, 1, 78.0), (2, 2, 88.0),
(3, 3, 90.0);

-- 公告
INSERT INTO `notice` (title, content, publisher_id, publisher_role, scope, class_id) VALUES
('欢迎使用学生综合管理系统', '请各位同学尽快熟悉系统功能，如有问题可通过反馈留言联系管理员。', 1, 'ADMIN', 'ALL', NULL),
('关于期末考试的安排', '期末考试时间定于第 20 周，请同学们提前复习。', 1, 'TEACHER', 'CLASS', 1);

-- 反馈留言
INSERT INTO `feedback` (student_id, content, reply, status, reply_time) VALUES
(1, '希望老师能多上传一些课件资料。', '好的，后续会补充。', 'REPLIED', NOW());
