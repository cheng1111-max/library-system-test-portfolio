package com.example.librarysystem.service;

import com.example.librarysystem.entity.Reader;
import com.example.librarysystem.utils.Result;

public interface ReaderService {
    Result login(Integer readerId, String password);
    Result list();
    Result add(Reader reader);
    Result update(Reader reader);
    Result delete(Integer id);
}