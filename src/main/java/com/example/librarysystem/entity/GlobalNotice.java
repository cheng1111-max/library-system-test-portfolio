package com.example.librarysystem.entity;

import java.util.Date;

/**
 * 全局公告实体（独立于队友的 Notice）
 */
public class GlobalNotice {
    private Integer id;
    private String title;
    private String content;
    private Integer status;      // 1=发布，0=草稿
    private Integer priority;    // 1=普通，2=重要
    private Date createTime;
    private Date updateTime;

    // 无参构造
    public GlobalNotice() {}

    // 全参构造
    public GlobalNotice(Integer id, String title, String content, Integer status, Integer priority, Date createTime, Date updateTime) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.status = status;
        this.priority = priority;
        this.createTime = createTime;
        this.updateTime = updateTime;
    }

    // getter 和 setter
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }

    public Integer getPriority() { return priority; }
    public void setPriority(Integer priority) { this.priority = priority; }

    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }

    public Date getUpdateTime() { return updateTime; }
    public void setUpdateTime(Date updateTime) { this.updateTime = updateTime; }
}