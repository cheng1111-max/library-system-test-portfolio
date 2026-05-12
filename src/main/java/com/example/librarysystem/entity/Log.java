package com.example.librarysystem.entity;

import java.util.Date;

public class Log {
    private Integer logId;
    private String operateUser;
    private String userRole;
    private String operateContent;
    private Date operateTime;
    private String operateIp;

    public Log() {}
    public Log(Integer logId, String operateUser, String userRole, String operateContent, Date operateTime, String operateIp) {
        this.logId = logId;
        this.operateUser = operateUser;
        this.userRole = userRole;
        this.operateContent = operateContent;
        this.operateTime = operateTime;
        this.operateIp = operateIp;
    }

    public Integer getLogId() { return logId; }
    public void setLogId(Integer logId) { this.logId = logId; }
    public String getOperateUser() { return operateUser; }
    public void setOperateUser(String operateUser) { this.operateUser = operateUser; }
    public String getUserRole() { return userRole; }
    public void setUserRole(String userRole) { this.userRole = userRole; }
    public String getOperateContent() { return operateContent; }
    public void setOperateContent(String operateContent) { this.operateContent = operateContent; }
    public Date getOperateTime() { return operateTime; }
    public void setOperateTime(Date operateTime) { this.operateTime = operateTime; }
    public String getOperateIp() { return operateIp; }
    public void setOperateIp(String operateIp) { this.operateIp = operateIp; }
}
