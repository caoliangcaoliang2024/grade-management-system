-- =====================================================================
-- 大学成绩管理系统 数据库建表脚本
-- DBMS  : MySQL 8.0+
-- 字符集: utf8mb4
-- 说明  : 执行本脚本将创建数据库 grade_management 及全部业务表
-- =====================================================================

DROP DATABASE IF EXISTS grade_management;
CREATE DATABASE grade_management DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE grade_management;

-- ---------------------------------------------------------------------
-- 1. 学院表
-- ---------------------------------------------------------------------
CREATE TABLE college (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '学院ID',
    code        VARCHAR(10)  NOT NULL COMMENT '学院代码',
    name        VARCHAR(50)  NOT NULL COMMENT '学院名称',
    dean        VARCHAR(30)  DEFAULT NULL COMMENT '院长姓名',
    phone       VARCHAR(20)  DEFAULT NULL COMMENT '办公电话',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_college_code (code)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '学院信息表';

-- ---------------------------------------------------------------------
-- 2. 专业表
-- ---------------------------------------------------------------------
CREATE TABLE major (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '专业ID',
    college_id  BIGINT      NOT NULL COMMENT '所属学院ID',
    code        VARCHAR(10) NOT NULL COMMENT '专业代码',
    name        VARCHAR(50) NOT NULL COMMENT '专业名称',
    degree      VARCHAR(20) NOT NULL DEFAULT '工学学士' COMMENT '授予学位',
    duration    TINYINT     NOT NULL DEFAULT 4 COMMENT '学制(年)',
    create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_major_code (code),
    KEY idx_major_college (college_id),
    CONSTRAINT fk_major_college FOREIGN KEY (college_id) REFERENCES college (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '专业信息表';

-- ---------------------------------------------------------------------
-- 3. 系统用户表（管理员 / 教师 / 学生 统一登录账号）
-- ---------------------------------------------------------------------
CREATE TABLE sys_user (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    username    VARCHAR(50)  NOT NULL COMMENT '登录账号(管理员账号/教师工号/学生学号)',
    password    VARCHAR(100) NOT NULL COMMENT '登录密码(BCrypt加密)',
    real_name   VARCHAR(30)  NOT NULL COMMENT '真实姓名',
    role        VARCHAR(20)  NOT NULL COMMENT '角色: ADMIN-管理员 TEACHER-教师 STUDENT-学生',
    gender      VARCHAR(4)   DEFAULT NULL COMMENT '性别: 男/女',
    phone       VARCHAR(20)  DEFAULT NULL COMMENT '联系电话',
    email       VARCHAR(100) DEFAULT NULL COMMENT '电子邮箱',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '账号状态: 1-启用 0-禁用',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_username (username)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '系统用户表';

-- ---------------------------------------------------------------------
-- 4. 教师表
-- ---------------------------------------------------------------------
CREATE TABLE teacher (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '教师ID',
    user_id     BIGINT      NOT NULL COMMENT '关联用户ID',
    teacher_no  VARCHAR(30) NOT NULL COMMENT '教师工号',
    name        VARCHAR(30) NOT NULL COMMENT '姓名',
    gender      VARCHAR(4)  DEFAULT NULL COMMENT '性别',
    title       VARCHAR(20) DEFAULT NULL COMMENT '职称: 教授/副教授/讲师/助教',
    college_id  BIGINT      NOT NULL COMMENT '所属学院ID',
    phone       VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
    email       VARCHAR(100) DEFAULT NULL COMMENT '电子邮箱',
    create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_teacher_no (teacher_no),
    UNIQUE KEY uk_teacher_user (user_id),
    KEY idx_teacher_college (college_id),
    CONSTRAINT fk_teacher_user FOREIGN KEY (user_id) REFERENCES sys_user (id),
    CONSTRAINT fk_teacher_college FOREIGN KEY (college_id) REFERENCES college (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '教师信息表';

-- ---------------------------------------------------------------------
-- 5. 行政班表
-- ---------------------------------------------------------------------
CREATE TABLE clazz (
    id           BIGINT      NOT NULL AUTO_INCREMENT COMMENT '班级ID',
    major_id     BIGINT      NOT NULL COMMENT '所属专业ID',
    grade        SMALLINT    NOT NULL COMMENT '入学年级(如2024)',
    name         VARCHAR(50) NOT NULL COMMENT '班级名称(如软件2401班)',
    counselor_id BIGINT      DEFAULT NULL COMMENT '辅导员/班主任(教师ID)',
    create_time  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_class_name (name),
    KEY idx_class_major (major_id),
    KEY idx_class_counselor (counselor_id),
    CONSTRAINT fk_class_major FOREIGN KEY (major_id) REFERENCES major (id),
    CONSTRAINT fk_class_counselor FOREIGN KEY (counselor_id) REFERENCES teacher (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '行政班级表';

-- ---------------------------------------------------------------------
-- 6. 学生表
-- ---------------------------------------------------------------------
CREATE TABLE student (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '学生ID',
    user_id     BIGINT      NOT NULL COMMENT '关联用户ID',
    student_no  VARCHAR(30) NOT NULL COMMENT '学号',
    name        VARCHAR(30) NOT NULL COMMENT '姓名',
    gender      VARCHAR(4)  DEFAULT NULL COMMENT '性别',
    class_id    BIGINT      NOT NULL COMMENT '所属行政班ID',
    phone       VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
    email       VARCHAR(100) DEFAULT NULL COMMENT '电子邮箱',
    status      TINYINT     NOT NULL DEFAULT 1 COMMENT '学籍状态: 1-在籍 0-休学',
    create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_student_no (student_no),
    UNIQUE KEY uk_student_user (user_id),
    KEY idx_student_class (class_id),
    CONSTRAINT fk_student_user FOREIGN KEY (user_id) REFERENCES sys_user (id),
    CONSTRAINT fk_student_class FOREIGN KEY (class_id) REFERENCES clazz (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '学生信息表';

-- ---------------------------------------------------------------------
-- 7. 学期表
-- ---------------------------------------------------------------------
CREATE TABLE semester (
    id         BIGINT      NOT NULL AUTO_INCREMENT COMMENT '学期ID',
    code       VARCHAR(20) NOT NULL COMMENT '学期编码(如2026-2027-1)',
    name       VARCHAR(50) NOT NULL COMMENT '学期名称',
    start_date DATE        NOT NULL COMMENT '开学日期',
    end_date   DATE        NOT NULL COMMENT '结束日期',
    is_current TINYINT     NOT NULL DEFAULT 0 COMMENT '是否当前学期: 1-是 0-否',
    PRIMARY KEY (id),
    UNIQUE KEY uk_semester_code (code)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '学期表';

-- ---------------------------------------------------------------------
-- 8. 课程表
-- ---------------------------------------------------------------------
CREATE TABLE course (
    id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '课程ID',
    course_no    VARCHAR(20)  NOT NULL COMMENT '课程编号',
    name         VARCHAR(60)  NOT NULL COMMENT '课程名称',
    credit       DECIMAL(3,1) NOT NULL COMMENT '学分',
    hours        SMALLINT     NOT NULL COMMENT '总学时',
    course_type  VARCHAR(20)  NOT NULL COMMENT '课程性质: 公共基础/专业必修/专业选修',
    college_id   BIGINT       NOT NULL COMMENT '开课学院ID',
    exam_type    VARCHAR(10)  NOT NULL DEFAULT '闭卷' COMMENT '考核方式: 闭卷/开卷/考查',
    description  VARCHAR(255) DEFAULT NULL COMMENT '课程简介',
    status       TINYINT      NOT NULL DEFAULT 1 COMMENT '状态: 1-启用 0-停用',
    create_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_course_no (course_no),
    KEY idx_course_college (college_id),
    CONSTRAINT fk_course_college FOREIGN KEY (college_id) REFERENCES college (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '课程信息表';

-- ---------------------------------------------------------------------
-- 9. 教学班（开课）表
-- ---------------------------------------------------------------------
CREATE TABLE teaching_class (
    id            BIGINT      NOT NULL AUTO_INCREMENT COMMENT '教学班ID',
    course_id     BIGINT      NOT NULL COMMENT '课程ID',
    teacher_id    BIGINT      NOT NULL COMMENT '授课教师ID',
    semester_id   BIGINT      NOT NULL COMMENT '开课学期ID',
    class_name    VARCHAR(60) NOT NULL COMMENT '教学班名称',
    capacity      INT         NOT NULL DEFAULT 60 COMMENT '容量上限',
    schedule_day  TINYINT     NOT NULL COMMENT '上课星期: 1-7 表示周一至周日',
    start_section TINYINT     NOT NULL COMMENT '开始节次',
    end_section   TINYINT     NOT NULL COMMENT '结束节次',
    start_week    TINYINT     NOT NULL DEFAULT 1 COMMENT '起始周',
    end_week      TINYINT     NOT NULL DEFAULT 16 COMMENT '结束周',
    location      VARCHAR(60) DEFAULT NULL COMMENT '上课地点',
    status        TINYINT     NOT NULL DEFAULT 1 COMMENT '状态: 1-选课中 2-进行中 3-已结课',
    create_time   DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_tc_course (course_id),
    KEY idx_tc_teacher (teacher_id),
    KEY idx_tc_semester (semester_id),
    CONSTRAINT fk_tc_course FOREIGN KEY (course_id) REFERENCES course (id),
    CONSTRAINT fk_tc_teacher FOREIGN KEY (teacher_id) REFERENCES teacher (id),
    CONSTRAINT fk_tc_semester FOREIGN KEY (semester_id) REFERENCES semester (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '教学班(开课)表';

-- ---------------------------------------------------------------------
-- 10. 选课记录表
-- ---------------------------------------------------------------------
CREATE TABLE enrollment (
    id               BIGINT   NOT NULL AUTO_INCREMENT COMMENT '选课记录ID',
    teaching_class_id BIGINT  NOT NULL COMMENT '教学班ID',
    student_id       BIGINT   NOT NULL COMMENT '学生ID',
    status           TINYINT  NOT NULL DEFAULT 1 COMMENT '状态: 1-已选 0-已退课',
    enroll_time      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '选课时间',
    drop_time        DATETIME DEFAULT NULL COMMENT '退课时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_enroll (teaching_class_id, student_id),
    KEY idx_enroll_student (student_id),
    CONSTRAINT fk_enroll_tc FOREIGN KEY (teaching_class_id) REFERENCES teaching_class (id),
    CONSTRAINT fk_enroll_student FOREIGN KEY (student_id) REFERENCES student (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '选课记录表';

-- ---------------------------------------------------------------------
-- 11. 成绩表（与选课记录一对一）
-- ---------------------------------------------------------------------
CREATE TABLE score (
    id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '成绩ID',
    enrollment_id BIGINT       NOT NULL COMMENT '选课记录ID',
    usual_score   DECIMAL(5,1) DEFAULT NULL COMMENT '平时成绩(0-100)',
    exam_score    DECIMAL(5,1) DEFAULT NULL COMMENT '期末成绩(0-100)',
    total_score   DECIMAL(5,1) DEFAULT NULL COMMENT '总评成绩 = 平时*30% + 期末*70%',
    grade_point   DECIMAL(3,1) DEFAULT NULL COMMENT '绩点(5分制): 总评>=60时为 总评/10-5, 否则为0',
    status        TINYINT      NOT NULL DEFAULT 0 COMMENT '状态: 0-草稿(未提交) 1-待审核 2-已通过(已发布) 3-已驳回',
    input_by      BIGINT       DEFAULT NULL COMMENT '录入教师ID',
    input_time    DATETIME     DEFAULT NULL COMMENT '最近录入时间',
    submit_time   DATETIME     DEFAULT NULL COMMENT '提交审核时间',
    audit_by      BIGINT       DEFAULT NULL COMMENT '审核管理员用户ID',
    audit_time    DATETIME     DEFAULT NULL COMMENT '审核时间',
    remark        VARCHAR(200) DEFAULT NULL COMMENT '备注/驳回原因',
    PRIMARY KEY (id),
    UNIQUE KEY uk_score_enrollment (enrollment_id),
    KEY idx_score_status (status),
    CONSTRAINT fk_score_enrollment FOREIGN KEY (enrollment_id) REFERENCES enrollment (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '成绩表';