package com.example.librarysystem.service;

import com.example.librarysystem.entity.Reader;
import com.example.librarysystem.utils.Result;

public interface ReaderService {
    // 修正：登录参数从(String readerNo, String password) 改成 (Integer readerId, String password)
    Result login(Integer readerId, String password);
    Result list();
    Result add(Reader reader);
    Result update(Reader reader);
    Result delete(Integer id);
}