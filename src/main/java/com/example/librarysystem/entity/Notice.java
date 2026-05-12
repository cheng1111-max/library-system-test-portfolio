package com.example.librarysystem.entity;

import java.util.Date;

public class Notice {
    private Integer noticeId;
    private Integer readerId;
    private Integer borrowId;
    private String content;
    private String noticeType;
    private Date sendTime;
    private Integer isRead;

    public Notice() {}
    public Notice(Integer noticeId, Integer readerId, Integer borrowId, String content, String noticeType, Date sendTime, Integer isRead) {
        this.noticeId = noticeId;
        this.readerId = readerId;
        this.borrowId = borrowId;
        this.content = content;
        this.noticeType = noticeType;
        this.sendTime = sendTime;
        this.isRead = isRead;
    }

    public Integer getNoticeId() { return noticeId; }
    public void setNoticeId(Integer noticeId) { this.noticeId = noticeId; }
    public Integer getReaderId() { return readerId; }
    public void setReaderId(Integer readerId) { this.readerId = readerId; }
    public Integer getBorrowId() { return borrowId; }
    public void setBorrowId(Integer borrowId) { this.borrowId = borrowId; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getNoticeType() { return noticeType; }
    public void setNoticeType(String noticeType) { this.noticeType = noticeType; }
    public Date getSendTime() { return sendTime; }
    public void setSendTime(Date sendTime) { this.sendTime = sendTime; }
    public Integer getIsRead() { return isRead; }
    public void setIsRead(Integer isRead) { this.isRead = isRead; }
}