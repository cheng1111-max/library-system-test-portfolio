package com.example.librarysystem.service.impl;

import com.example.librarysystem.entity.Book;
import com.example.librarysystem.mapper.BookMapper;
import com.example.librarysystem.service.BookService;
import com.example.librarysystem.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BookServiceImpl implements BookService {

    @Autowired
    private BookMapper bookMapper;

    @Override
    public Result list() {
        List<Book> list = bookMapper.selectAll();
        return Result.success(list);
    }

    @Override
    public Result add(Book book) {
        bookMapper.insert(book);
        return Result.success("添加成功");
    }

    @Override
    public Result update(Book book) {
        bookMapper.update(book);
        return Result.success("修改成功");
    }

    @Override
    public Result delete(Integer id) {
        bookMapper.deleteById(id);
        return Result.success("删除成功");
    }
}