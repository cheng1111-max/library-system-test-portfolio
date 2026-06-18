package com.example.librarysystem.service;

import com.example.librarysystem.entity.Reader;
import com.example.librarysystem.utils.Result;
import java.util.List;

public interface ReaderService {
    Result login(Integer readerId, String password);
    Result list();
    Result add(Reader reader);
    Result update(Reader reader);
    Result delete(Integer id);
    Result batchAdd(List<Reader> readers);
    Result page(String keyword, int pageNum, int pageSize);
    Result findPage(Integer readerId, String keyword, int pageSize);
}