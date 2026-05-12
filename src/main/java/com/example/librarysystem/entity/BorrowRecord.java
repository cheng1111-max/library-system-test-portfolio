package com.example.librarysystem.entity;

import java.util.Date;

public class BorrowRecord {
    private Integer borrowId;
    private Integer readerId;
    private Integer bookId;
    private Date borrowTime;
    private Date dueTime;
    private Date returnTime;
    private Integer status;
    private Integer overdueDays;
    private Integer adminId;

    public BorrowRecord() {}
    public BorrowRecord(Integer borrowId, Integer readerId, Integer bookId, Date borrowTime, Date dueTime, Date returnTime, Integer status, Integer overdueDays, Integer adminId) {
        this.borrowId = borrowId;
        this.readerId = readerId;
        this.bookId = bookId;
        this.borrowTime = borrowTime;
        this.dueTime = dueTime;
        this.returnTime = returnTime;
        this.status = status;
        this.overdueDays = overdueDays;
        this.adminId = adminId;
    }

    public Integer getBorrowId() { return borrowId; }
    public void setBorrowId(Integer borrowId) { this.borrowId = borrowId; }
    public Integer getReaderId() { return readerId; }
    public void setReaderId(Integer readerId) { this.readerId = readerId; }
    public Integer getBookId() { return bookId; }
    public void setBookId(Integer bookId) { this.bookId = bookId; }
    public Date getBorrowTime() { return borrowTime; }
    public void setBorrowTime(Date borrowTime) { this.borrowTime = borrowTime; }
    public Date getDueTime() { return dueTime; }
    public void setDueTime(Date dueTime) { this.dueTime = dueTime; }
    public Date getReturnTime() { return returnTime; }
    public void setReturnTime(Date returnTime) { this.returnTime = returnTime; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public Integer getOverdueDays() { return overdueDays; }
    public void setOverdueDays(Integer overdueDays) { this.overdueDays = overdueDays; }
    public Integer getAdminId() { return adminId; }
    public void setAdminId(Integer adminId) { this.adminId = adminId; }
}
