package com.example.librarysystem.utils;

import com.example.librarysystem.entity.Book;
import com.example.librarysystem.entity.Reader;
import com.example.librarysystem.entity.BorrowRecord;
import com.example.librarysystem.service.DataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.List;

@Component
public class SqlExportUtil {

    private static final String SQL_BASE_DIR = "./src/main/resources/sql/";
    private static final String LIBRARY_SQL = SQL_BASE_DIR + "library_db.sql";

    @Autowired
    private DataService dataService;

    // ========== 追加图书到 library_db.sql ==========
    public void appendBooksToSql(List<Book> newBooks) {
        if (newBooks == null || newBooks.isEmpty()) return;
        try {
            Path path = Paths.get(LIBRARY_SQL);
            Files.createDirectories(path.getParent());

            StringBuilder newRecords = new StringBuilder();
            newRecords.append("    -- === 新增图书 (").append(newBooks.size()).append("条) ===\n");
            for (int i = 0; i < newBooks.size(); i++) {
                Book b = newBooks.get(i);
                newRecords.append("    ('").append(escapeSql(b.getIsbn())).append("', '")
                         .append(escapeSql(b.getBookName())).append("', '")
                         .append(escapeSql(b.getAuthor())).append("', '")
                         .append(escapeSql(b.getPublisher())).append("', ")
                         .append(formatDate(b.getPublishDate())).append(", '")
                         .append(escapeSql(b.getLocation())).append("', ")
                         .append(b.getTotalStock() != null ? b.getTotalStock() : 1).append(", ")
                         .append(b.getAvailableStock() != null ? b.getAvailableStock() : 1).append(", '")
                         .append(escapeSql(b.getCategory())).append("', '")
                         .append(escapeSql(b.getBookIntro())).append("')");
                if (i < newBooks.size() - 1) newRecords.append(",\n");
            }

            appendToDataSql(path, "book", newRecords.toString());
            System.out.println("[SQL导出] 已追加 " + newBooks.size() + " 条图书到 library_db.sql");
        } catch (IOException e) {
            System.err.println("[SQL导出] 追加图书失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ========== 追加读者到 library_db.sql ==========
    public void appendReadersToSql(List<Reader> newReaders) {
        if (newReaders == null || newReaders.isEmpty()) return;
        try {
            Path path = Paths.get(LIBRARY_SQL);
            Files.createDirectories(path.getParent());

            StringBuilder newRecords = new StringBuilder();
            newRecords.append("    -- === 新增读者 (").append(newReaders.size()).append("条) ===\n");
            for (int i = 0; i < newReaders.size(); i++) {
                Reader r = newReaders.get(i);
                newRecords.append("    ('").append(escapeSql(r.getReaderNo())).append("', '")
                          .append(escapeSql(r.getReaderName())).append("', '")
                          .append(escapeSql(r.getGender())).append("', '")
                          .append(escapeSql(r.getCollege())).append("', '")
                          .append(escapeSql(r.getMajor())).append("', '")
                          .append(escapeSql(r.getClassName())).append("', '")
                          .append(escapeSql(r.getIdentityType())).append("', '")
                          .append(escapeSql(r.getPhone())).append("', '")
                          .append(escapeSql(r.getPassword())).append("', ")
                          .append(r.getStatus() != null ? r.getStatus() : 1).append(", ")
                          .append(formatDateTime(r.getCreateTime())).append(")");
                if (i < newReaders.size() - 1) newRecords.append(",\n");
            }

            appendToDataSql(path, "reader", newRecords.toString());
            System.out.println("[SQL导出] 已追加 " + newReaders.size() + " 条读者到 library_db.sql");
        } catch (IOException e) {
            System.err.println("[SQL导出] 追加读者失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ========== 追加借阅记录到 library_db.sql ==========
    public void appendBorrowsToSql(List<BorrowRecord> newBorrows) {
        if (newBorrows == null || newBorrows.isEmpty()) return;
        try {
            Path path = Paths.get(LIBRARY_SQL);
            Files.createDirectories(path.getParent());

            StringBuilder newRecords = new StringBuilder();
            newRecords.append("    -- === 新增借阅 (").append(newBorrows.size()).append("条) ===\n");
            for (int i = 0; i < newBorrows.size(); i++) {
                BorrowRecord br = newBorrows.get(i);
                newRecords.append("    (").append(br.getReaderId()).append(", ")
                          .append(br.getBookId()).append(", ")
                          .append(formatDateTime(br.getBorrowTime())).append(", ")
                          .append(formatDateTime(br.getDueTime())).append(", ")
                          .append(formatDateTime(br.getReturnTime())).append(", '")
                          .append(escapeSql(br.getStatus())).append("', ")
                          .append(br.getOverdueDays() != null ? br.getOverdueDays() : 0).append(", ")
                          .append(br.getAdminId() != null ? br.getAdminId() : 0).append(")");
                if (i < newBorrows.size() - 1) newRecords.append(",\n");
            }

            appendToDataSql(path, "borrow_record", newRecords.toString());
            System.out.println("[SQL导出] 已追加 " + newBorrows.size() + " 条借阅到 library_db.sql");
        } catch (IOException e) {
            System.err.println("[SQL导出] 追加借阅失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ========== 核心方法：向 library_db.sql 追加新记录 ==========
    private void appendToDataSql(Path path, String tableName, String newRecords) throws IOException {
        if (!Files.exists(path)) {
            log.warn("[SQL同步] {} 不存在，跳过追加", path.getFileName());
            return;
        }

        String content = new String(Files.readAllBytes(path), StandardCharsets.UTF_8);

        String targetInsert = "INSERT INTO " + tableName;

        int insertStart = content.indexOf(targetInsert);
        if (insertStart < 0) {
            log.warn("[SQL同步] 在 library_db.sql 中找不到 '{}' 段", targetInsert);
            return;
        }

        int valuesPos = content.indexOf("VALUES", insertStart + targetInsert.length());
        if (valuesPos < 0) {
            log.warn("[SQL同步] 找不到 {} 段的 VALUES 关键字", targetInsert);
            return;
        }

        int afterValues = valuesPos + "VALUES".length();

        int nextFk = content.indexOf("SET FOREIGN_KEY_CHECKS", afterValues);
        int nextInsert = content.indexOf("INSERT INTO", afterValues);
        int nextComment = content.indexOf("\n--", afterValues);
        int searchLimit = content.length();
        if (nextFk > 0) searchLimit = Math.min(searchLimit, nextFk);
        if (nextInsert > 0) searchLimit = Math.min(searchLimit, nextInsert);

        String sectionContent = content.substring(afterValues, searchLimit);
        int lastSemiInSection = sectionContent.lastIndexOf(';');

        String newSectionContent;
        if (lastSemiInSection < 0) {
            String before = sectionContent.trim();
            if (before.isEmpty() || before.replaceAll("\\s", "").startsWith("(")) {
                newSectionContent = "\n" + newRecords + ";\n\n";
            } else {
                newSectionContent = ",\n" + newRecords + ";\n\n";
            }
            log.info("[SQL同步] {} 段无分号，直接追加数据", targetInsert);
        } else {
            String before = sectionContent.substring(0, lastSemiInSection).trim();
            newSectionContent = before + ",\n" + newRecords + ";\n";
        }

        content = content.substring(0, afterValues) + " " + newSectionContent + content.substring(searchLimit);

        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(path.toFile()), StandardCharsets.UTF_8))) {
            writer.write(content);
        }
    }

    // ========== 从 library_db.sql 删除指定记录 ==========
    public void removeFromDataSql(String sqlFileName, String matchValue) {
        Path path = Paths.get(SQL_BASE_DIR + "library_db.sql");
        if (!Files.exists(path)) return;
        try {
            String content = new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
            String[] lines = content.split("\n");
            StringBuilder sb = new StringBuilder();
            int removed = 0;
            for (int i = 0; i < lines.length; i++) {
                String line = lines[i];
                boolean isDataLine = line.trim().startsWith("(") && !line.trim().startsWith("--");
                if (isDataLine && line.contains(matchValue)) {
                    removed++;
                    // 如果上一行是逗号结尾，也需要处理逗号
                    if (sb.length() > 0) {
                        String text = sb.toString();
                        int lastNL = text.lastIndexOf('\n');
                        if (lastNL > 0) {
                            String lastLine = text.substring(lastNL + 1);
                            if (lastLine.trim().endsWith(",")) {
                                sb.setLength(lastNL + 1);
                                sb.append(lastLine.trim().replaceAll(",\\s*$", "")).append("\n");
                            }
                        }
                    }
                    continue;
                }
                sb.append(line).append("\n");
            }
            try (BufferedWriter writer = new BufferedWriter(
                    new OutputStreamWriter(new FileOutputStream(path.toFile()), StandardCharsets.UTF_8))) {
                writer.write(sb.toString());
            }
            if (removed > 0) {
                log.info("[SQL同步] 从 library_db.sql 删除 {} 条匹配 '{}' 的记录", removed, matchValue);
            }
        } catch (IOException e) {
            log.warn("[SQL同步] 删除记录失败：{}", e.getMessage());
        }
    }

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(SqlExportUtil.class);

    // ========== 原全库导出方法（保留，用于特殊情况） ==========
    public void exportDatabaseToSql() {
        String sqlFilePath = "./src/main/resources/sql/library_db.sql";
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(sqlFilePath), StandardCharsets.UTF_8))) {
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
            writer.write("    overdue_days INT DEFAULT 0,\n");
            writer.write("    admin_id INT DEFAULT 0,\n");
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
                    writer.write("    ('" + escapeSql(r.getReaderNo()) + "', '" + escapeSql(r.getReaderName()) + "', '" + escapeSql(r.getGender()) + "', '" + escapeSql(r.getCollege()) + "', '" + escapeSql(r.getMajor()) + "', '" + escapeSql(r.getClassName()) + "', '" + escapeSql(r.getIdentityType()) + "', '" + escapeSql(r.getPhone()) + "', '" + escapeSql(r.getPassword()) + "', " + r.getStatus() + ", " + formatDate(r.getCreateTime()) + ")");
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
                writer.write("INSERT INTO borrow_record (reader_id, book_id, borrow_time, due_time, return_time, status, overdue_days, admin_id) VALUES\n");
                for (int i = 0; i < borrows.size(); i++) {
                    BorrowRecord br = borrows.get(i);
                    writer.write("    (" + br.getReaderId() + ", " + br.getBookId() + ", " + formatDateTime(br.getBorrowTime()) + ", " + formatDateTime(br.getDueTime()) + ", " + formatDateTime(br.getReturnTime()) + ", '" + escapeSql(br.getStatus()) + "', " + (br.getOverdueDays() != null ? br.getOverdueDays() : 0) + ", " + (br.getAdminId() != null ? br.getAdminId() : 0) + ")");
                    if (i < borrows.size() - 1) {
                        writer.write(",\n");
                    } else {
                        writer.write(";\n\n");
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