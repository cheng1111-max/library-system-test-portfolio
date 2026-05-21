package com.example.librarysystem.service;

import com.example.librarysystem.entity.Admin;

public interface AdminService {
    Admin login(String adminAccount, String password);
}