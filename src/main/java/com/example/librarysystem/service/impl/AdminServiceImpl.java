package com.example.librarysystem.service.impl;

import com.example.librarysystem.entity.Admin;
import com.example.librarysystem.service.AdminService;
import com.example.librarysystem.utils.PasswordUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import com.example.librarysystem.utils.Result;
import com.example.librarysystem.entity.Admin;
import java.util.Date;

@Service
@Slf4j
public class AdminServiceImpl implements AdminService {

    // 写死的管理员账号密码（课程设计简化）
    // 真实登录时：对输入的密码用 PasswordUtil.hash() 加密后和这个值比较
    private static final String ADMIN_ACCOUNT = "admin";
    private static final String ADMIN_PASSWORD = "123456";

    @Override
    public Admin login(String adminAccount, String password) {
        // 1. 非空校验
        if (adminAccount == null || adminAccount.trim().isEmpty()
                || password == null || password.trim().isEmpty()) {
            log.warn("管理员登录失败：账号或密码为空");
            return null;
        }

        // 2. 账号校验 + 密码校验（支持明文和 hash 两种方式）
        boolean passwordOk = PasswordUtil.verify(password, PasswordUtil.hash(ADMIN_PASSWORD))
                || password.equals(ADMIN_PASSWORD);
        if (ADMIN_ACCOUNT.equals(adminAccount) && passwordOk) {
            Admin admin = new Admin();
            admin.setAdminId(1);
            admin.setAdminAccount(ADMIN_ACCOUNT);
            admin.setAdminName("系统管理员");
            admin.setPassword(null);
            admin.setStatus(1);
            admin.setPermissionLevel(1);
            admin.setCreateTime(new Date());

            log.info("管理员登录成功：{}", adminAccount);
            return admin;
        }

        // 3. 登录失败
        log.warn("管理员登录失败：账号{}密码错误", adminAccount);
        return null;
    }
}
