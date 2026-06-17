-- ========================================
-- 校园图书馆系统数据库初始化脚本
-- 仅包含建表语句，数据文件见 reader_data.sql / book_data.sql / borrow_data.sql
-- ========================================

SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS notice;
DROP TABLE IF EXISTS borrow_record;
DROP TABLE IF EXISTS book;
DROP TABLE IF EXISTS reader;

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

SET FOREIGN_KEY_CHECKS = 1;
