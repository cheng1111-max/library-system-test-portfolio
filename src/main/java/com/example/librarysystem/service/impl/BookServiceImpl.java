package com.example.librarysystem.service.impl;

import com.example.librarysystem.entity.Book;
import com.example.librarysystem.mapper.BookMapper;
import com.example.librarysystem.service.BookService;
import com.example.librarysystem.utils.PageResult;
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

    @Override
    public Result batchAdd(List<Book> books) {
        if (books == null || books.isEmpty()) {
            return Result.fail("导入数据不能为空");
        }
        int total = books.size();
        int success = bookMapper.batchInsert(books);
        int skipped = total - success;
        String message = String.format("成功导入 %d 本图书", success);
        if (skipped > 0) {
            message += String.format("，跳过重复记录 %d 条", skipped);
        }
        return Result.success(message);
    }

    @Override
    public Result page(String keyword, int pageNum, int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<Book> list = bookMapper.selectPage(keyword, offset, pageSize);
        int total = bookMapper.count(keyword);
        PageResult<Book> pageResult = PageResult.of(list, pageNum, pageSize, total);
        return Result.success(pageResult);
    }

    @Override
    public Result findPage(Integer bookId, String keyword, int pageSize) {
        int rowNumber = bookMapper.countBeforeBookId(bookId, keyword);
        if (rowNumber <= 0) rowNumber = 1;
        int pageNum = (rowNumber - 1) / pageSize + 1;
        return Result.success(pageNum);
    }
}