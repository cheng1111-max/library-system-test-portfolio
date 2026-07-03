package com.example.librarysystem.service.impl;

import com.example.librarysystem.entity.Book;
import com.example.librarysystem.mapper.BookMapper;
import com.example.librarysystem.service.BookService;
import com.example.librarysystem.utils.PageResult;
import com.example.librarysystem.utils.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.SQLException;
import java.util.List;

@Service
@Slf4j
public class BookServiceImpl implements BookService {

    @Autowired
    private BookMapper bookMapper;

    @Override
    public Result list() {
        List<Book> list = bookMapper.selectAll();
        return Result.success(list);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result add(Book book) {
        if (book.getIsbn() != null && !book.getIsbn().trim().isEmpty()) {
            Book existing = bookMapper.selectByIsbn(book.getIsbn().trim());
            if (existing != null) {
                int newTotalStock = (existing.getTotalStock() != null ? existing.getTotalStock() : 0) 
                        + (book.getTotalStock() != null ? book.getTotalStock() : 1);
                int newAvailableStock = (existing.getAvailableStock() != null ? existing.getAvailableStock() : 0) 
                        + (book.getAvailableStock() != null ? book.getAvailableStock() : 1);
                bookMapper.updateStockByIsbn(existing.getIsbn(), newTotalStock, newAvailableStock);
                log.info("图书ISBN重复，自动累加库存：ISBN={}, 原库存={}, 新增={}, 新库存={}", 
                        book.getIsbn(), existing.getTotalStock(), book.getTotalStock(), newTotalStock);
                existing.setTotalStock(newTotalStock);
                existing.setAvailableStock(newAvailableStock);
                return Result.success("图书已存在，库存已累加：" + newTotalStock, existing);
            }
        }
        bookMapper.insert(book);
        log.info("新增图书成功：书名={}, ISBN={}", book.getBookName(), book.getIsbn());
        return Result.success("添加成功", book);
    }

    @Override
    public Result update(Book book) {
        bookMapper.update(book);
        return Result.success("修改成功");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result delete(Integer id) {
        try {
            bookMapper.deleteById(id);
            log.info("删除图书成功：bookId={}", id);
            return Result.success("删除成功");
        } catch (Exception e) {
            String message = e.getMessage();
            if (message != null && (message.contains("foreign key constraint") 
                    || message.contains("外键约束") 
                    || message.contains("FOREIGN KEY"))) {
                String errorMsg = "删除失败：该图书存在借阅记录，无法删除";
                log.error(errorMsg + "，bookId={}", id, e);
                return Result.fail(errorMsg);
            }
            log.error("删除图书失败：bookId={}", id, e);
            return Result.fail("删除失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result batchAdd(List<Book> books) {
        if (books == null || books.isEmpty()) {
            return Result.fail("导入数据不能为空");
        }
        int success = 0;
        int updated = 0;
        for (Book book : books) {
            try {
                if (book.getIsbn() != null && !book.getIsbn().trim().isEmpty()) {
                    Book existing = bookMapper.selectByIsbn(book.getIsbn().trim());
                    if (existing != null) {
                        int newTotalStock = (existing.getTotalStock() != null ? existing.getTotalStock() : 0) 
                                + (book.getTotalStock() != null ? book.getTotalStock() : 1);
                        int newAvailableStock = (existing.getAvailableStock() != null ? existing.getAvailableStock() : 0) 
                                + (book.getAvailableStock() != null ? book.getAvailableStock() : 1);
                        bookMapper.updateStockByIsbn(existing.getIsbn(), newTotalStock, newAvailableStock);
                        updated++;
                        log.info("批量导入-ISBN重复累加库存：书名={}, ISBN={}, 新库存={}", 
                                book.getBookName(), book.getIsbn(), newTotalStock);
                        continue;
                    }
                }
                bookMapper.insert(book);
                success++;
            } catch (Exception e) {
                log.warn("批量导入-单条失败：书名={}, ISBN={}, 错误={}", 
                        book.getBookName(), book.getIsbn(), e.getMessage());
            }
        }
        String message = String.format("成功导入 %d 本图书", success);
        if (updated > 0) {
            message += String.format("，更新库存 %d 本", updated);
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