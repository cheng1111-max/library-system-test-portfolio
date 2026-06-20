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

    // —— 12位学号规则相关 ——
    // 统计同一班级（学号前10位相同）已有读者数量
    int countByClassPrefix(String prefix);
    // 检查学号是否已存在
    int countByReaderNo(String readerNo);
    // 按学号查找读者
    Reader findByReaderNo(String readerNo);
}