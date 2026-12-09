-- ============================================================
--  项目一《在线选课系统》数据库脚本
--  库名：elective   字符集：utf8mb4
--  依据实训指导书「3.2 数据库基本结构」
-- ============================================================

DROP DATABASE IF EXISTS `elective`;
CREATE DATABASE `elective`
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_general_ci;
USE `elective`;

-- ------------------------------------------------------------
-- 1. 用户表 user
--    role: '0' = 学生, '1' = 教师
-- ------------------------------------------------------------
CREATE TABLE `user` (
  `username` varchar(20)  NOT NULL COMMENT '用户登录用户名',
  `password` varchar(20)  NOT NULL COMMENT '用户登录密码',
  `realname` varchar(20)  NOT NULL COMMENT '用户真实姓名',
  `role`     char(1)      NOT NULL COMMENT '角色 0学生 1教师',
  PRIMARY KEY (`username`),
  CONSTRAINT `ck_user_role` CHECK (`role` IN ('0','1'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ------------------------------------------------------------
-- 2. 课程信息表 course
--    time_1 / time_2: 两位数字，十位 1~5 = 星期几，个位 1~5 = 第几大节
-- ------------------------------------------------------------
CREATE TABLE `course` (
  `course_id`   char(6)     NOT NULL COMMENT '课程编号',
  `course_name` varchar(40) NOT NULL COMMENT '课程名称',
  `teacher`     varchar(40) NOT NULL COMMENT '授课教师姓名',
  `point`       int         NOT NULL COMMENT '学分',
  `time_1`      char(2)     NOT NULL COMMENT '第一次上课时间',
  `time_2`      char(2)     NOT NULL COMMENT '第二次上课时间',
  `location`    varchar(40) NOT NULL COMMENT '上课地点',
  `limited`     int         NOT NULL COMMENT '限选人数',
  PRIMARY KEY (`course_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程信息表';

-- ------------------------------------------------------------
-- 3. 选课表 elective
-- ------------------------------------------------------------
CREATE TABLE `elective` (
  `username`  varchar(20) NOT NULL COMMENT '选课学生用户名',
  `course_id` char(6)     NOT NULL COMMENT '对应课程编号',
  PRIMARY KEY (`username`,`course_id`),
  KEY `idx_elective_course` (`course_id`),
  CONSTRAINT `fk_elective_user`   FOREIGN KEY (`username`)  REFERENCES `user`   (`username`) ON DELETE CASCADE,
  CONSTRAINT `fk_elective_course` FOREIGN KEY (`course_id`) REFERENCES `course` (`course_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='选课表';

-- ============================================================
--  初始数据
-- ============================================================

-- 用户：2 名教师 + 3 名学生（密码统一 123456）
-- 王五 一门课都没选，用来演示"满员课程选课按钮不可用"
INSERT INTO `user` (`username`,`password`,`realname`,`role`) VALUES
  ('admin',       '123456', '王老师', '1'),
  ('teacher1',    '123456', '李老师', '1'),
  ('20240150101', '123456', '张三',   '0'),
  ('20240150102', '123456', '李四',   '0'),
  ('20240150103', '123456', '王五',   '0');

-- 课程：C00001 限选 2 人，用于演示「人数已满，选课按钮不可用」
INSERT INTO `course` (`course_id`,`course_name`,`teacher`,`point`,`time_1`,`time_2`,`location`,`limited`) VALUES
  ('C00001', 'Java程序设计',   '王老师', 3, '11', '31', '教学楼A101',  2),
  ('C00002', '数据库原理',     '李老师', 3, '12', '32', '教学楼A102', 50),
  ('C00003', 'Web前端开发',    '王老师', 2, '13', '33', '实验楼B201', 50),
  ('C00004', '操作系统',       '李老师', 4, '14', '34', '教学楼A103', 50),
  ('C00005', '软件工程',       '王老师', 3, '15', '35', '教学楼A104', 50),
  ('C00006', '计算机网络',     '李老师', 3, '21', '41', '教学楼A105', 50);

-- 选课记录：张三已选 2 门；李四已选 C00001（此时 C00001 已满 2 人）
INSERT INTO `elective` (`username`,`course_id`) VALUES
  ('20240150101', 'C00001'),
  ('20240150101', 'C00002'),
  ('20240150102', 'C00001');
