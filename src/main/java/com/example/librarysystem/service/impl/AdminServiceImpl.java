package com.example.librarysystem.service.impl;

import com.example.librarysystem.entity.Admin;
import com.example.librarysystem.service.AdminService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import com.example.librarysystem.utils.Result;   // 队友的 Result 在 utils 包
import com.example.librarysystem.entity.Admin;
import com.example.librarysystem.mapper.AdminMapper;  // 确认队友是否有 AdminMapper
import java.util.Date;

@Service
@Slf4j
public class AdminServiceImpl implements AdminService {

    @Override
    public Admin login(String adminAccount, String password) {
        // 1. 非空校验
        if (adminAccount == null || adminAccount.trim().isEmpty()
                || password == null || password.trim().isEmpty()) {
            log.warn("管理员登录失败：账号或密码为空");
            return null;
        }

        // 2. 写死测试账号（暂时不连数据库）
        if ("admin".equals(adminAccount) && "123456".equals(password)) {
            Admin admin = new Admin();
            admin.setAdminId(1);                    // ✅ Integer 用 1
            admin.setAdminAccount("admin");
            admin.setAdminName("系统管理员");
            admin.setPassword(null);
            admin.setStatus(1);
            admin.setPermissionLevel(1);
            admin.setCreateTime(new Date());        // ✅ Date 类型

            log.info("管理员登录成功：{}", adminAccount);
            return admin;
        }

        // 3. 登录失败
        log.warn("管理员登录失败：账号{}密码错误", adminAccount);
        return null;
    }
}