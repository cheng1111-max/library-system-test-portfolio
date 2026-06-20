package com.example.librarysystem.entity;

import java.util.Date;

public class Reader {
    private Integer readerId;
    private String readerNo;
    private String readerName;
    private String gender;
    private String college;
    private String major;
    private String className;
    private String identityType;
    private String phone;
    private String password;
    private Integer status;
    private Date createTime;
    private Integer registerYear; // 非数据库字段，仅用于前端传"注册年份"生成学号

    public Reader() {}

    public Reader(Integer readerId, String readerNo, String readerName, String gender, String college, String major, String className, String identityType, String phone, String password, Integer status, Date createTime) {
        this.readerId = readerId;
        this.readerNo = readerNo;
        this.readerName = readerName;
        this.gender = gender;
        this.college = college;
        this.major = major;
        this.className = className;
        this.identityType = identityType;
        this.phone = phone;
        this.password = password;
        this.status = status;
        this.createTime = createTime;
    }

    public Integer getReaderId() {
        return readerId;
    }

    public void setReaderId(Integer readerId) {
        this.readerId = readerId;
    }

    public String getReaderNo() {
        return readerNo;
    }

    public void setReaderNo(String readerNo) {
        this.readerNo = readerNo;
    }

    public String getReaderName() {
        return readerName;
    }

    public void setReaderName(String readerName) {
        this.readerName = readerName;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getCollege() {
        return college;
    }

    public void setCollege(String college) {
        this.college = college;
    }

    public String getMajor() {
        return major;
    }

    public void setMajor(String major) {
        this.major = major;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getIdentityType() {
        return identityType;
    }

    public void setIdentityType(String identityType) {
        this.identityType = identityType;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Integer getRegisterYear() {
        return registerYear;
    }

    public void setRegisterYear(Integer registerYear) {
        this.registerYear = registerYear;
    }
}