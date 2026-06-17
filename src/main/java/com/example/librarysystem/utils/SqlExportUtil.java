package com.example.librarysystem.utils;

import com.example.librarysystem.entity.Book;
import com.example.librarysystem.entity.Reader;
import com.example.librarysystem.entity.BorrowRecord;
import com.example.librarysystem.entity.Notice;
import com.example.librarysystem.service.DataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Component
public class SqlExportUtil {

    @Autowired
    private DataService dataService;

    public void exportDatabaseToSql() {
        String sqlFilePath = "./src/main/resources/sql/library_db.sql";
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(sqlFilePath))) {
            writer.write("-- ========================================\n");
            writer.write("-- 校园图书馆系统数据库初始化脚本\n");
            writer.write("-- 自动生成，请勿手动修改\n");
            writer.write("-- ========================================\n\n");

            writer.write("-- 禁用外键检查（避免删除表时冲突）\n");
            writer.write("SET FOREIGN_KEY_CHECKS = 0;\n\n");

            writer.write("-- 1. 删除现有表\n");
            writer.write("DROP TABLE IF EXISTS notice;\n");
            writer.write("DROP TABLE IF EXISTS borrow_record;\n");
            writer.write("DROP TABLE IF EXISTS book;\n");
            writer.write("DROP TABLE IF EXISTS reader;\n\n");

            writer.write("-- 2. 创建读者表\n");
            writer.write("CREATE TABLE reader (\n");
            writer.write("    reader_id INT AUTO_INCREMENT PRIMARY KEY,\n");
            writer.write("    reader_no VARCHAR(50) UNIQUE NOT NULL,\n");
            writer.write("    reader_name VARCHAR(100) NOT NULL,\n");
            writer.write("    gender VARCHAR(10),\n");
            writer.write("    college VARCHAR(100),\n");
            writer.write("    major VARCHAR(100),\n");
            writer.write("    class_name VARCHAR(100),\n");
            writer.write("    identity_type VARCHAR(50),\n");
            writer.write("    phone VARCHAR(20),\n");
            writer.write("    password VARCHAR(100) NOT NULL,\n");
            writer.write("    status INT DEFAULT 1,\n");
            writer.write("    create_time DATETIME\n");
            writer.write(") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;\n\n");

            writer.write("-- 3. 创建图书表\n");
            writer.write("CREATE TABLE book (\n");
            writer.write("    book_id INT AUTO_INCREMENT PRIMARY KEY,\n");
            writer.write("    isbn VARCHAR(50) UNIQUE NOT NULL,\n");
            writer.write("    book_name VARCHAR(200) NOT NULL,\n");
            writer.write("    author VARCHAR(100),\n");
            writer.write("    publisher VARCHAR(100),\n");
            writer.write("    publish_date DATE,\n");
            writer.write("    location VARCHAR(100),\n");
            writer.write("    total_stock INT DEFAULT 1,\n");
            writer.write("    available_stock INT DEFAULT 1,\n");
            writer.write("    category VARCHAR(50),\n");
            writer.write("    book_intro TEXT\n");
            writer.write(") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;\n\n");

            writer.write("-- 4. 创建借阅记录表\n");
            writer.write("CREATE TABLE borrow_record (\n");
            writer.write("    borrow_id INT AUTO_INCREMENT PRIMARY KEY,\n");
            writer.write("    reader_id INT,\n");
            writer.write("    book_id INT,\n");
            writer.write("    borrow_time DATETIME,\n");
            writer.write("    due_time DATETIME,\n");
            writer.write("    return_time DATETIME,\n");
            writer.write("    status VARCHAR(20) DEFAULT '借出中',\n");
            writer.write("    FOREIGN KEY (reader_id) REFERENCES reader(reader_id),\n");
            writer.write("    FOREIGN KEY (book_id) REFERENCES book(book_id)\n");
            writer.write(") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;\n\n");

            writer.write("-- 5. 创建通知表\n");
            writer.write("CREATE TABLE notice (\n");
            writer.write("    notice_id INT AUTO_INCREMENT PRIMARY KEY,\n");
            writer.write("    reader_id INT,\n");
            writer.write("    borrow_id INT,\n");
            writer.write("    content TEXT,\n");
            writer.write("    notice_type VARCHAR(50),\n");
            writer.write("    send_time DATETIME,\n");
            writer.write("    is_read INT DEFAULT 0,\n");
            writer.write("    FOREIGN KEY (reader_id) REFERENCES reader(reader_id),\n");
            writer.write("    FOREIGN KEY (borrow_id) REFERENCES borrow_record(borrow_id)\n");
            writer.write(") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;\n\n");

            writer.write("-- 启用外键检查\n");
            writer.write("SET FOREIGN_KEY_CHECKS = 1;\n\n");

            List<Reader> readers = dataService.getAllReaders();
            if (!readers.isEmpty()) {
                writer.write("-- 5. 插入读者数据 (" + readers.size() + "条)\n");
                writer.write("INSERT INTO reader (reader_no, reader_name, gender, college, major, class_name, identity_type, phone, password, status, create_time) VALUES\n");
                for (int i = 0; i < readers.size(); i++) {
                    Reader r = readers.get(i);
                    writer.write("    ('" + escapeSql(r.getReaderNo()) + "', '" + escapeSql(r.getReaderName()) + "', '" + escapeSql(r.getGender()) + "', '" + escapeSql(r.getCollege()) + "', '" + escapeSql(r.getMajor()) + "', '" + escapeSql(r.getClassName()) + "', '" + escapeSql(r.getIdentityType()) + "', '" + escapeSql(r.getPhone()) + "', '" + escapeSql(r.getPassword()) + "', " + r.getStatus() + ", " + formatDateTime(r.getCreateTime()) + ")");
                    if (i < readers.size() - 1) {
                        writer.write(",\n");
                    } else {
                        writer.write(";\n\n");
                    }
                }
            }

            List<Book> books = dataService.getAllBooks();
            if (!books.isEmpty()) {
                writer.write("-- 6. 插入图书数据 (" + books.size() + "条)\n");
                writer.write("INSERT INTO book (isbn, book_name, author, publisher, publish_date, location, total_stock, available_stock, category, book_intro) VALUES\n");
                for (int i = 0; i < books.size(); i++) {
                    Book b = books.get(i);
                    writer.write("    ('" + escapeSql(b.getIsbn()) + "', '" + escapeSql(b.getBookName()) + "', '" + escapeSql(b.getAuthor()) + "', '" + escapeSql(b.getPublisher()) + "', " + formatDate(b.getPublishDate()) + ", '" + escapeSql(b.getLocation()) + "', " + b.getTotalStock() + ", " + b.getAvailableStock() + ", '" + escapeSql(b.getCategory()) + "', '" + escapeSql(b.getBookIntro()) + "')");
                    if (i < books.size() - 1) {
                        writer.write(",\n");
                    } else {
                        writer.write(";\n\n");
                    }
                }
            }

            List<BorrowRecord> borrows = dataService.getAllBorrowRecords();
            if (!borrows.isEmpty()) {
                writer.write("-- 7. 插入借阅记录数据 (" + borrows.size() + "条)\n");
                writer.write("INSERT INTO borrow_record (reader_id, book_id, borrow_time, due_time, return_time, status) VALUES\n");
                for (int i = 0; i < borrows.size(); i++) {
                    BorrowRecord br = borrows.get(i);
                    writer.write("    (" + br.getReaderId() + ", " + br.getBookId() + ", " + formatDateTime(br.getBorrowTime()) + ", " + formatDateTime(br.getDueTime()) + ", " + formatDateTime(br.getReturnTime()) + ", '" + escapeSql(br.getStatus()) + "')");
                    if (i < borrows.size() - 1) {
                        writer.write(",\n");
                    } else {
                        writer.write(";\n\n");
                    }
                }
            }

            List<Notice> notices = dataService.getAllPersonalNotices();
            if (!notices.isEmpty()) {
                writer.write("-- 8. 插入通知数据 (" + notices.size() + "条)\n");
                writer.write("INSERT INTO notice (reader_id, borrow_id, content, notice_type, send_time, is_read) VALUES\n");
                for (int i = 0; i < notices.size(); i++) {
                    Notice n = notices.get(i);
                    writer.write("    (" + (n.getReaderId() != null ? n.getReaderId() : "NULL") + ", " + (n.getBorrowId() != null ? n.getBorrowId() : "NULL") + ", '" + escapeSql(n.getContent()) + "', '" + escapeSql(n.getNoticeType()) + "', " + formatDateTime(n.getSendTime()) + ", " + (n.getIsRead() != null ? n.getIsRead() : 0) + ")");
                    if (i < notices.size() - 1) {
                        writer.write(",\n");
                    } else {
                        writer.write(";\n");
                    }
                }
            }

            System.out.println("[SQL导出] 已成功导出数据库到: " + sqlFilePath);
        } catch (IOException e) {
            System.err.println("[SQL导出] 导出失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private String escapeSql(String str) {
        if (str == null) return "";
        return str.replace("\\", "\\\\")
                   .replace("'", "\\'")
                   .replace("\"", "\\\"")
                   .replace("\n", "\\n")
                   .replace("\r", "\\r");
    }

    private String formatDate(java.util.Date date) {
        if (date == null) return "NULL";
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
        return "'" + sdf.format(date) + "'";
    }

    private String formatDateTime(java.util.Date date) {
        if (date == null) return "NULL";
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return "'" + sdf.format(date) + "'";
    }
}