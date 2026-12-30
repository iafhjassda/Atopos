-- =============================================================
-- 大学成绩管理系统 数据库建表脚本
-- 数据库：MySQL 8.0+   字符集：utf8mb4
-- 执行方式：mysql -uroot -p < schema.sql
-- =============================================================

-- 强制连接字符集为 utf8mb4，避免客户端默认 latin1 导致中文双重编码
-- （Docker 官方 MySQL 镜像初始化时不指定客户端字符集，必须显式声明）
SET NAMES utf8mb4;

DROP DATABASE IF EXISTS grade_management;
CREATE DATABASE grade_management DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE grade_management;

-- 1. 系统用户表（管理员 / 教师 / 学生三类角色）
CREATE TABLE sys_user (
    id              BIGINT       PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    username        VARCHAR(50)  NOT NULL COMMENT '登录账号',
    password        VARCHAR(100) NOT NULL COMMENT '口令（MD5+固定盐值）',
    real_name       VARCHAR(50)  NOT NULL COMMENT '真实姓名',
    role            VARCHAR(20)  NOT NULL COMMENT '角色 ADMIN/TEACHER/STUDENT',
    status          TINYINT      NOT NULL DEFAULT 1 COMMENT '1启用 0停用',
    phone           VARCHAR(20)  COMMENT '联系电话',
    email           VARCHAR(100) COMMENT '邮箱',
    create_time     DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    last_login_time DATETIME     COMMENT '最后登录时间',
    UNIQUE KEY uk_user_username (username),
    KEY idx_user_role (role)
) ENGINE=InnoDB COMMENT='系统用户表';

-- 2. 专业信息表
CREATE TABLE major (
    id             BIGINT      PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    major_code     VARCHAR(20) NOT NULL COMMENT '专业代码',
    major_name     VARCHAR(60) NOT NULL COMMENT '专业名称',
    department     VARCHAR(60) COMMENT '所属学院',
    duration_years INT         DEFAULT 4 COMMENT '学制（年）',
    intro          VARCHAR(500) COMMENT '专业简介',
    create_time    DATETIME    DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_major_code (major_code)
) ENGINE=InnoDB COMMENT='专业信息表';

-- 3. 行政班级表
CREATE TABLE clazz (
    id           BIGINT      PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    class_code   VARCHAR(30) NOT NULL COMMENT '班级代码',
    class_name   VARCHAR(60) NOT NULL COMMENT '班级名称',
    major_id     BIGINT      NOT NULL COMMENT '所属专业ID',
    grade        VARCHAR(10) NOT NULL COMMENT '年级',
    head_teacher VARCHAR(50) COMMENT '辅导员/班主任',
    create_time  DATETIME    DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_class_code (class_code),
    KEY idx_class_major (major_id),
    CONSTRAINT fk_class_major FOREIGN KEY (major_id) REFERENCES major(id)
) ENGINE=InnoDB COMMENT='行政班级表';

-- 4. 学生信息表
CREATE TABLE student (
    id          BIGINT      PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    student_no  VARCHAR(20) NOT NULL COMMENT '学号',
    name        VARCHAR(50) NOT NULL COMMENT '姓名',
    gender      VARCHAR(10) COMMENT '性别',
    birth_date  DATE        COMMENT '出生日期',
    class_id    BIGINT      NOT NULL COMMENT '行政班ID',
    major_id    BIGINT      NOT NULL COMMENT '专业ID',
    grade       VARCHAR(10) COMMENT '年级',
    phone       VARCHAR(20) COMMENT '联系电话',
    enroll_date DATE        COMMENT '入学日期',
    status      TINYINT     NOT NULL DEFAULT 1 COMMENT '1在读 0休学/毕业',
    user_id     BIGINT      COMMENT '关联账号ID',
    create_time DATETIME    DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_student_no (student_no),
    KEY idx_student_class (class_id),
    KEY idx_student_major (major_id),
    CONSTRAINT fk_student_class FOREIGN KEY (class_id) REFERENCES clazz(id),
    CONSTRAINT fk_student_major FOREIGN KEY (major_id) REFERENCES major(id),
    CONSTRAINT fk_student_user FOREIGN KEY (user_id) REFERENCES sys_user(id)
) ENGINE=InnoDB COMMENT='学生信息表';

-- 5. 教师信息表
CREATE TABLE teacher (
    id         BIGINT      PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    teacher_no VARCHAR(20) NOT NULL COMMENT '教师工号',
    name       VARCHAR(50) NOT NULL COMMENT '姓名',
    gender     VARCHAR(10) COMMENT '性别',
    title      VARCHAR(30) COMMENT '职称',
    department VARCHAR(60) COMMENT '所属学院/教研室',
    phone      VARCHAR(20) COMMENT '联系电话',
    status     TINYINT     NOT NULL DEFAULT 1 COMMENT '1在职 0离职',
    user_id    BIGINT      COMMENT '关联账号ID',
    create_time DATETIME   DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_teacher_no (teacher_no),
    CONSTRAINT fk_teacher_user FOREIGN KEY (user_id) REFERENCES sys_user(id)
) ENGINE=InnoDB COMMENT='教师信息表';

-- 6. 课程信息表
CREATE TABLE course (
    id             BIGINT       PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    course_code    VARCHAR(30)  NOT NULL COMMENT '课程代码',
    course_name    VARCHAR(80)  NOT NULL COMMENT '课程名称',
    credit         DECIMAL(3,1) NOT NULL COMMENT '学分',
    course_type    VARCHAR(20)  NOT NULL COMMENT '必修/选修/通识/实践',
    total_hours    INT          COMMENT '总学时',
    theory_hours   INT          COMMENT '理论学时',
    practice_hours INT          COMMENT '实践学时',
    major_id       BIGINT       COMMENT '开课专业ID，全校公共课为 NULL',
    intro          VARCHAR(500) COMMENT '课程简介',
    create_time    DATETIME     DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_course_code (course_code),
    CONSTRAINT fk_course_major FOREIGN KEY (major_id) REFERENCES major(id)
) ENGINE=InnoDB COMMENT='课程信息表';

-- 7. 学期表
CREATE TABLE semester (
    id            BIGINT      PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    semester_name VARCHAR(60) NOT NULL COMMENT '学期名称',
    start_date    DATE        COMMENT '开始日期',
    end_date      DATE        COMMENT '结束日期',
    is_current    TINYINT     DEFAULT 0 COMMENT '1当前学期',
    create_time   DATETIME    DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_semester_name (semester_name)
) ENGINE=InnoDB COMMENT='学期表';

-- 8. 教学班（开课任务）表：课程 + 学期 + 任课教师 的组合
CREATE TABLE teaching_class (
    id            BIGINT      PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    class_code    VARCHAR(40) NOT NULL COMMENT '教学班编号',
    semester_id   BIGINT      NOT NULL COMMENT '学期ID',
    course_id     BIGINT      NOT NULL COMMENT '课程ID',
    teacher_id    BIGINT      NOT NULL COMMENT '任课教师ID',
    capacity      INT         DEFAULT 60 COMMENT '容量上限',
    selected_count INT        DEFAULT 0 COMMENT '已选课人数',
    classroom     VARCHAR(60) COMMENT '上课地点',
    schedule_info VARCHAR(100) COMMENT '上课时间安排',
    exam_date     DATE        COMMENT '考试日期',
    status        VARCHAR(20) DEFAULT '成绩录入中' COMMENT '成绩录入中/已提交/已发布',
    create_time   DATETIME    DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_tc_code (class_code),
    KEY idx_tc_semester (semester_id),
    KEY idx_tc_course (course_id),
    KEY idx_tc_teacher (teacher_id),
    CONSTRAINT fk_tc_semester FOREIGN KEY (semester_id) REFERENCES semester(id),
    CONSTRAINT fk_tc_course FOREIGN KEY (course_id) REFERENCES course(id),
    CONSTRAINT fk_tc_teacher FOREIGN KEY (teacher_id) REFERENCES teacher(id)
) ENGINE=InnoDB COMMENT='教学班（开课任务）表';

-- 9. 成绩（选课）记录表：学生与教学班的关联，也是成绩载体
CREATE TABLE score (
    id                BIGINT       PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    student_id        BIGINT       NOT NULL COMMENT '学生ID',
    teaching_class_id BIGINT       NOT NULL COMMENT '教学班ID',
    usual_score       DECIMAL(5,1) COMMENT '平时成绩',
    exam_score        DECIMAL(5,1) COMMENT '期末成绩',
    total_score       DECIMAL(5,1) COMMENT '总评成绩 = 平时*0.3 + 期末*0.7',
    grade_point       DECIMAL(3,2) COMMENT '课程绩点',
    level_name        VARCHAR(20)  COMMENT '优秀/良好/中等/及格/不及格',
    retake            TINYINT      DEFAULT 0 COMMENT '1重修 0正常',
    status            VARCHAR(20)  NOT NULL DEFAULT '未录入' COMMENT '未录入/已录入/已提交/已发布',
    remark            VARCHAR(200) COMMENT '备注',
    submit_time       DATETIME     COMMENT '成绩提交时间',
    create_time       DATETIME     DEFAULT CURRENT_TIMESTAMP,
    update_time       DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_score_stu_tc (student_id, teaching_class_id),
    KEY idx_score_student (student_id),
    KEY idx_score_tc (teaching_class_id),
    KEY idx_score_status (status),
    CONSTRAINT fk_score_student FOREIGN KEY (student_id) REFERENCES student(id),
    CONSTRAINT fk_score_tc FOREIGN KEY (teaching_class_id) REFERENCES teaching_class(id)
) ENGINE=InnoDB COMMENT='成绩（选课）记录表';

-- 10. 公告通知表
CREATE TABLE notice (
    id           BIGINT       PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    title        VARCHAR(120) NOT NULL COMMENT '公告标题',
    content      TEXT         COMMENT '公告内容',
    publisher_id BIGINT       COMMENT '发布人账号ID',
    target_role  VARCHAR(20)  DEFAULT 'ALL' COMMENT 'ALL/TEACHER/STUDENT',
    publish_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
    status       TINYINT      DEFAULT 1 COMMENT '1显示 0下架'
) ENGINE=InnoDB COMMENT='公告通知表';

-- 11. 操作日志表（记录成绩录入、提交等关键业务动作）
CREATE TABLE sys_log (
    id          BIGINT      PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id     BIGINT      COMMENT '操作人账号ID',
    username    VARCHAR(50) COMMENT '操作人账号',
    module      VARCHAR(50) COMMENT '业务模块',
    operation   VARCHAR(200) COMMENT '操作描述',
    create_time DATETIME    DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB COMMENT='操作日志表';
