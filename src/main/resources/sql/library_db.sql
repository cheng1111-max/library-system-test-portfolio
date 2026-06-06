CREATE DATABASE IF NOT EXISTS library_db DEFAULT CHARSET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE library_db;

SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS notice;
DROP TABLE IF EXISTS borrow_record;
DROP TABLE IF EXISTS book;
DROP TABLE IF EXISTS category;
DROP TABLE IF EXISTS reader;
DROP TABLE IF EXISTS admin;
DROP TABLE IF EXISTS system_log;

SET FOREIGN_KEY_CHECKS = 1;

-- 1. 先建无依赖的基础表
CREATE TABLE admin (
                       admin_id INT PRIMARY KEY AUTO_INCREMENT,
                       admin_account VARCHAR(50) NOT NULL,
                       admin_name VARCHAR(50),
                       password VARCHAR(100) NOT NULL,
                       permission_level INT,
                       status INT
);

CREATE TABLE reader (
                        reader_id INT PRIMARY KEY AUTO_INCREMENT,
                        reader_no VARCHAR(20),
                        reader_name VARCHAR(50),
                        gender VARCHAR(5),
                        college VARCHAR(50) COMMENT '学院',
                        major VARCHAR(50) COMMENT '专业',
                        class_name VARCHAR(50) COMMENT '班级',
                        identity_type VARCHAR(20) COMMENT '身份：学生/教师',
                        phone VARCHAR(20),
                        password VARCHAR(100),
                        status INT
);

CREATE TABLE category (
                          category_id INT PRIMARY KEY AUTO_INCREMENT,
                          category_name VARCHAR(50),
                          parent_id INT,
                          sort INT
);

CREATE TABLE system_log (
                            log_id INT PRIMARY KEY AUTO_INCREMENT,
                            operate_user VARCHAR(50),
                            user_role VARCHAR(20),
                            operate_content TEXT,
                            operate_ip VARCHAR(50)
);

-- 2. 再建依赖基础表的
CREATE TABLE book (
                      book_id INT PRIMARY KEY AUTO_INCREMENT,
                      isbn VARCHAR(30) UNIQUE NOT NULL COMMENT 'ISBN唯一',
                      book_name VARCHAR(100),
                      author VARCHAR(50),
                      publisher VARCHAR(50),
                      publish_date DATE,
                      location VARCHAR(50),
                      total_stock INT,
                      available_stock INT,
                      category VARCHAR(50) COMMENT '分类改为字符串类型',
                      book_intro TEXT
);

-- 3. 最后建依赖最多的 borrow_record 和 notice
CREATE TABLE borrow_record (
                               borrow_id INT PRIMARY KEY AUTO_INCREMENT,
                               reader_id INT,
                               book_id INT,
                               borrow_time DATETIME,
                               due_time DATETIME,
                               return_time DATETIME,
                               status VARCHAR(20),
                               overdue_days INT,
                               admin_id INT,
                               FOREIGN KEY (reader_id) REFERENCES reader(reader_id) ON DELETE CASCADE,
                               FOREIGN KEY (book_id) REFERENCES book(book_id)
);

CREATE TABLE notice (
                        notice_id INT PRIMARY KEY AUTO_INCREMENT,
                        reader_id INT,
                        borrow_id INT,
                        content TEXT,
                        notice_type VARCHAR(20),
                        is_read INT,
                        FOREIGN KEY (reader_id) REFERENCES reader(reader_id),
                        FOREIGN KEY (borrow_id) REFERENCES borrow_record(borrow_id)
);