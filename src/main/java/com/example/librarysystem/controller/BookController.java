package com.example.librarysystem.controller;

import com.example.librarysystem.utils.Result;
import com.example.librarysystem.entity.Book;
import com.example.librarysystem.service.DataService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
@Slf4j
public class BookController {

    @Autowired
    private DataService dataService;   // ✅ 添加 DataService 注入

    // 图书管理页面
    @GetMapping("/books")
    public String booksPage() {
        return "admin/books";
    }

    // 获取图书列表（API接口）
    @GetMapping("/books/list")
    @ResponseBody
    public Result<?> getBooks(@RequestParam(required = false) String keyword) {
        List<Book> allBooks = dataService.getAllBooks();
        if (keyword != null && !keyword.trim().isEmpty()) {
            String lowerKeyword = keyword.toLowerCase();
            allBooks = allBooks.stream()
                    .filter(b -> (b.getBookName() != null && b.getBookName().toLowerCase().contains(lowerKeyword))
                            || (b.getAuthor() != null && b.getAuthor().toLowerCase().contains(lowerKeyword)))
                    .collect(Collectors.toList());
        }
        return Result.success(allBooks);
    }

    // 新增图书
    @PostMapping("/books/add")
    @ResponseBody
    public Result<?> addBook(@RequestBody Book book) {
        // 设置默认值（注意：不需要 setStatus，status 是计算属性）
        if (book.getAvailableStock() == null) {
            book.setAvailableStock(1);
        }
        dataService.addBook(book);
        log.info("新增图书：{}", book.getBookName());
        return Result.success(book);
    }

    // 修改图书
    @PutMapping("/books/update")
    @ResponseBody
    public Result<?> updateBook(@RequestBody Book book) {
        Book existing = dataService.getBookById(book.getBookId().longValue());
        if (existing == null) {
            return Result.fail("图书不存在");
        }
        // 保留原有库存逻辑（不需要 setStatus）
        if (book.getAvailableStock() != null && book.getAvailableStock() > 0 && existing.getAvailableStock() == 0) {
            // 库存从0变为正数，状态会自动变为"可借"，无需手动设置
        }
        dataService.updateBook(book);
        log.info("修改图书：{}", book.getBookName());
        return Result.success(book);
    }

    // 删除图书
    @DeleteMapping("/books/delete/{id}")
    @ResponseBody
    public Result<?> deleteBook(@PathVariable Long id) {
        dataService.deleteBook(id);
        log.info("删除图书：{}", id);
        return Result.success("删除成功");
    }
}