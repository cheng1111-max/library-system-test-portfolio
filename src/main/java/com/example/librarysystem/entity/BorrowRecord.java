package com.example.librarysystem.entity;

import java.util.Date;

public class BorrowRecord {
    private Integer borrowId;
    private String readerNo;   // 用学号关联（稳定不变）
    private Integer bookId;
    private Date borrowTime;
    private Date dueTime;
    private Date returnTime;
    private String status;      // String 类型
    private Integer overdueDays;
    private Integer adminId;

    // 新增字段：读者姓名和书名
    private String readerName;
    private String bookName;

    public BorrowRecord() {}

    // 全参构造函数（包含新增字段）
    public BorrowRecord(Integer borrowId, String readerNo, Integer bookId, Date borrowTime,
                        Date dueTime, Date returnTime, String status,
                        Integer overdueDays, Integer adminId,
                        String readerName, String bookName) {
        this.borrowId = borrowId;
        this.readerNo = readerNo;
        this.bookId = bookId;
        this.borrowTime = borrowTime;
        this.dueTime = dueTime;
        this.returnTime = returnTime;
        this.status = status;
        this.overdueDays = overdueDays;
        this.adminId = adminId;
        this.readerName = readerName;
        this.bookName = bookName;
    }

    // getter/setter
    public Integer getBorrowId() { return borrowId; }
    public void setBorrowId(Integer borrowId) { this.borrowId = borrowId; }

    public Integer getReaderId() { return null; }  // 兼容旧代码，返回 null
    public void setReaderId(Integer readerId) {}  // 兼容旧代码，空实现

    public String getReaderNo() { return readerNo; }
    public void setReaderNo(String readerNo) { this.readerNo = readerNo; }

    public Integer getBookId() { return bookId; }
    public void setBookId(Integer bookId) { this.bookId = bookId; }

    public Date getBorrowTime() { return borrowTime; }
    public void setBorrowTime(Date borrowTime) { this.borrowTime = borrowTime; }

    public Date getDueTime() { return dueTime; }
    public void setDueTime(Date dueTime) { this.dueTime = dueTime; }

    public Date getReturnTime() { return returnTime; }
    public void setReturnTime(Date returnTime) { this.returnTime = returnTime; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Integer getOverdueDays() { return overdueDays; }
    public void setOverdueDays(Integer overdueDays) { this.overdueDays = overdueDays; }

    public Integer getAdminId() { return adminId; }
    public void setAdminId(Integer adminId) { this.adminId = adminId; }

    // 新增字段的 getter/setter
    public String getReaderName() { return readerName; }
    public void setReaderName(String readerName) { this.readerName = readerName; }

    public String getBookName() { return bookName; }
    public void setBookName(String bookName) { this.bookName = bookName; }
}