package com.example.librarysystem.service;

import com.example.librarysystem.entity.Book;
import com.example.librarysystem.utils.Result;
import java.util.List;

public interface BookService {
    Result list();
    Result add(Book book);
    Result update(Book book);
    Result delete(Integer id);
    Result batchAdd(List<Book> books);
    Result page(String keyword, int pageNum, int pageSize);
    Result findPage(Integer bookId, String keyword, int pageSize);
}
