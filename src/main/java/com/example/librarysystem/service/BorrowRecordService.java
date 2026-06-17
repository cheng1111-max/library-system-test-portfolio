package com.example.librarysystem.service;

import com.example.librarysystem.entity.BorrowRecord;
import com.example.librarysystem.utils.Result;

public interface BorrowRecordService {
    Result list();
    Result add(BorrowRecord record);
    Result update(BorrowRecord record);
    Result delete(Integer id);
    Result page(String keyword, int pageNum, int pageSize);
    Result findPage(Integer borrowId, String keyword, int pageSize);
}