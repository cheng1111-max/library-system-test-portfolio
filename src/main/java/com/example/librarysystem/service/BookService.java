package com.example.librarysystem.service;

import com.example.librarysystem.entity.Book;
import com.example.librarysystem.utils.Result;

public interface BookService {
    Result list();
    Result add(Book book);
    Result update(Book book);
    Result delete(Integer id);
}
