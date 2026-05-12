package com.example.librarysystem.entity;

import java.util.Date;

public class Admin {
    private Integer adminId;
    private String adminAccount;
    private String adminName;
    private String password;
    private Integer permissionLevel;
    private Integer status;
    private Date createTime;

    public Admin() {}
    public Admin(Integer adminId, String adminAccount, String adminName, String password, Integer permissionLevel, Integer status, Date createTime) {
        this.adminId = adminId;
        this.adminAccount = adminAccount;
        this.adminName = adminName;
        this.password = password;
        this.permissionLevel = permissionLevel;
        this.status = status;
        this.createTime = createTime;
    }

    public Integer getAdminId() { return adminId; }
    public void setAdminId(Integer adminId) { this.adminId = adminId; }
    public String getAdminAccount() { return adminAccount; }
    public void setAdminAccount(String adminAccount) { this.adminAccount = adminAccount; }
    public String getAdminName() { return adminName; }
    public void setAdminName(String adminName) { this.adminName = adminName; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public Integer getPermissionLevel() { return permissionLevel; }
    public void setPermissionLevel(Integer permissionLevel) { this.permissionLevel = permissionLevel; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }
}
