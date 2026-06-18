-- ========================================
-- 校园图书馆系统数据库初始化脚本
-- 首次运行前需要先执行此脚本创建数据库
-- ========================================

-- 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS library_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 使用数据库
USE library_db;

-- 禁用外键检查
SET FOREIGN_KEY_CHECKS = 0;

-- 删除现有表（如果存在）
DROP TABLE IF EXISTS notice;
DROP TABLE IF EXISTS borrow_record;
DROP TABLE IF EXISTS book;
DROP TABLE IF EXISTS reader;

-- 创建读者表
CREATE TABLE reader (
    reader_id INT AUTO_INCREMENT PRIMARY KEY,
    reader_no VARCHAR(50) UNIQUE NOT NULL,
    reader_name VARCHAR(100) NOT NULL,
    gender VARCHAR(10),
    college VARCHAR(100),
    major VARCHAR(100),
    class_name VARCHAR(100),
    identity_type VARCHAR(50),
    phone VARCHAR(20),
    password VARCHAR(100) NOT NULL,
    status INT DEFAULT 1,
    create_time DATETIME
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 创建图书表
CREATE TABLE book (
    book_id INT AUTO_INCREMENT PRIMARY KEY,
    isbn VARCHAR(50) UNIQUE NOT NULL,
    book_name VARCHAR(200) NOT NULL,
    author VARCHAR(100),
    publisher VARCHAR(100),
    publish_date DATE,
    location VARCHAR(100),
    total_stock INT DEFAULT 1,
    available_stock INT DEFAULT 1,
    category VARCHAR(50),
    book_intro TEXT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 创建借阅记录表
CREATE TABLE borrow_record (
    borrow_id INT AUTO_INCREMENT PRIMARY KEY,
    reader_id INT,
    book_id INT,
    borrow_time DATETIME,
    due_time DATETIME,
    return_time DATETIME,
    status VARCHAR(20) DEFAULT '借出中',
    overdue_days INT DEFAULT 0,
    admin_id INT DEFAULT 0,
    FOREIGN KEY (reader_id) REFERENCES reader(reader_id),
    FOREIGN KEY (book_id) REFERENCES book(book_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 创建通知表
CREATE TABLE notice (
    notice_id INT AUTO_INCREMENT PRIMARY KEY,
    reader_id INT,
    borrow_id INT,
    content TEXT,
    notice_type VARCHAR(50),
    send_time DATETIME,
    is_read INT DEFAULT 0,
    FOREIGN KEY (reader_id) REFERENCES reader(reader_id),
    FOREIGN KEY (borrow_id) REFERENCES borrow_record(borrow_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 启用外键检查
SET FOREIGN_KEY_CHECKS = 1;

-- ========================================
-- 下面是数据部分 - 应用启动时会自动导入
-- ========================================

-- 插入读者数据
INSERT INTO reader (reader_no, reader_name, gender, college, major, class_name, identity_type, phone, password, status, create_time) VALUES
    ('2022001', '张伟', '男', '计算机学院', '软件工程', '软工2022', '身份证', '13800138001', '123456', 1, '2022-09-01'),
    ('2022002', '李娜', '女', '计算机学院', '计算机科学', '计科2022', '身份证', '13800138002', '123456', 1, '2022-09-01'),
    ('2022003', '王磊', '男', '电子工程学院', '电子信息', '电信2022', '身份证', '13800138003', '123456', 1, '2022-09-01'),
    ('2022004', '刘敏', '女', '计算机学院', '软件工程', '软工2022', '身份证', '13800138004', '123456', 1, '2022-09-01'),
    ('2022005', '陈宇', '男', '机械工程学院', '机械设计', '机械2022', '身份证', '13800138005', '123456', 1, '2022-09-01');

-- 插入图书数据
INSERT INTO book(isbn, book_name, author, publisher, publish_date, location, total_stock, available_stock, category, book_intro) VALUES
    ('9787111532651', 'Java编程思想', 'Bruce Eckel', '机械工业出版社', '2007-06-01', 'A区-01架', 5, 5, '计算机', 'Java学习经典书籍'),
    ('9787115428028', 'Python编程：从入门到实践', 'Eric Matthes', '人民邮电出版社', '2016-07-01', 'A区-02架', 4, 4, '计算机', 'Python入门最佳教材'),
    ('9787111407010', 'C++ Primer', 'Stanley B. Lippman', '机械工业出版社', '2013-09-01', 'A区-03架', 3, 3, '计算机', 'C++经典教程'),
    ('9787115385231', '算法导论', 'Thomas H. Cormen', '机械工业出版社', '2013-01-01', 'A区-04架', 2, 2, '计算机', '算法领域权威著作'),
    ('9787111187786', '深入理解计算机系统', 'Randal E. Bryant', '机械工业出版社', '2016-11-01', 'A区-05架', 3, 3, '计算机', '计算机系统基础书');

-- 插入借阅记录
INSERT INTO borrow_record(reader_id, book_id, borrow_time, due_time, return_time, status, overdue_days, admin_id) VALUES
    (1, 1, '2026-06-01 10:00:00', '2026-07-01 10:00:00', NULL, '借出中', 0, 0),
    (2, 2, '2026-06-05 14:00:00', '2026-07-05 14:00:00', NULL, '借出中', 0, 0);

-- ========================================
-- 执行完成！
-- ========================================
