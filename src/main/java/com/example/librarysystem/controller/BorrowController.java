package com.example.librarysystem.controller;

import com.example.librarysystem.service.DataService;
import com.example.librarysystem.utils.Result;
import com.example.librarysystem.entity.Book;
import com.example.librarysystem.entity.BorrowRecord;
import com.example.librarysystem.entity.Reader;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
@Slf4j
public class BorrowController {

    @Autowired
    private DataService dataService;

    // ========== 页面跳转 ==========

    @GetMapping("/borrows")
    public String borrowsPage() {
        return "admin/borrows";
    }

    // ========== API 接口 ==========

    // 获取借阅记录列表
    @GetMapping("/borrows/list")
    @ResponseBody
    public Result getBorrowList(@RequestParam(required = false) String keyword) {
        List<BorrowRecord> result = dataService.getAllBorrowRecords();
        if (keyword != null && !keyword.trim().isEmpty()) {
            // 注意：BorrowRecord 没有 readerName 和 bookName，需要从关联查询获取
            // 这里暂时只按 readerId 和 bookId 过滤（简单处理）
            result = result.stream()
                    .filter(b -> b.getReaderId().toString().contains(keyword)
                            || b.getBookId().toString().contains(keyword))
                    .collect(Collectors.toList());
        }
        return Result.success(result);
    }

    // 获取可借图书列表
    @GetMapping("/borrows/available-books")
    @ResponseBody
    public Result getAvailableBooks() {
        List<Book> available = dataService.getAvailableBooks();
        return Result.success(available);
    }

    // 获取所有启用中的读者列表
    @GetMapping("/borrows/readers")
    @ResponseBody
    public Result getReaders() {
        List<Reader> activeReaders = dataService.getAllReaders().stream()
                .filter(r -> r.getStatus() != null && r.getStatus() == 1)
                .collect(Collectors.toList());
        return Result.success(activeReaders);
    }

    // 借书
    @PostMapping("/borrows/borrow")
    @ResponseBody
    public Result borrowBook(@RequestParam Integer readerId,
                             @RequestParam Long bookId) {
        // 1. 查找读者
        Reader reader = dataService.getReaderById(readerId);
        if (reader == null) {
            return Result.fail("读者不存在");
        }

        // 2. 查找图书
        Book book = dataService.getBookById(bookId);
        if (book == null) {
            return Result.fail("图书不存在");
        }

        // 3. 检查图书是否可借
        if (!"可借".equals(book.getStatus())) {
            return Result.fail("图书已被借出");
        }

        // 4. 检查库存
        if (book.getAvailableStock() == null || book.getAvailableStock() <= 0) {
            return Result.fail("图书库存不足，无法借阅");
        }

        // 5. 检查读者借阅数量（最多借5本）
        List<BorrowRecord> readerBorrows = dataService.getBorrowRecordsByReaderId(readerId);
        long currentBorrowCount = readerBorrows.stream()
                .filter(b -> b.getStatus() != null && b.getStatus() == 1)  // status=1 表示借出中
                .count();
        if (currentBorrowCount >= 5) {
            return Result.fail("您已借阅5本图书，已达到上限，无法继续借阅");
        }

        // 6. 检查读者是否有逾期未还图书
        boolean hasOverdue = readerBorrows.stream()
                .anyMatch(b -> b.getStatus() != null && b.getStatus() == 1
                        && b.getDueTime() != null && b.getDueTime().before(new Date()));
        if (hasOverdue) {
            return Result.fail("该读者有逾期图书未还，无法继续借书");
        }

        // 7. 创建借阅记录
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, 14); // 借期14天
        Date dueTime = cal.getTime();

        BorrowRecord record = new BorrowRecord();
        record.setReaderId(readerId);
        record.setBookId(bookId.intValue());  // Long → Integer
        record.setBorrowTime(new Date());
        record.setDueTime(dueTime);
        record.setStatus(1);  // 1=借出中
        record.setReturnTime(null);
        record.setOverdueDays(0);

        dataService.addBorrowRecord(record);

        // 8. 更新图书状态和库存
        book.setAvailableStock(book.getAvailableStock() - 1);
        dataService.updateBook(book);

        log.info("借书成功：读者【{}】借了《{}》", reader.getReaderName(), book.getBookName());
        return Result.success("借书成功");
    }

    // 还书
    @PutMapping("/borrows/return/{id}")
    @ResponseBody
    public Result returnBook(@PathVariable Integer id) {
        List<BorrowRecord> allRecords = dataService.getAllBorrowRecords();
        for (BorrowRecord record : allRecords) {
            if (record.getBorrowId().equals(id) && record.getStatus() == 1) {
                record.setReturnTime(new Date());
                record.setStatus(2);  // 2=已归还
                dataService.updateBorrowRecord(record);

                // 更新图书状态和库存
                Book book = dataService.getBookById(record.getBookId().longValue());
                if (book != null) {
                    book.setAvailableStock(book.getAvailableStock() + 1);
                    dataService.updateBook(book);
                }

                log.info("还书成功：借阅记录ID {}", id);
                return Result.success("还书成功");
            }
        }
        return Result.fail("借阅记录不存在或已归还");
    }

    // 续借
    @PutMapping("/borrows/renew/{id}")
    @ResponseBody
    public Result renewBook(@PathVariable Integer id) {
        List<BorrowRecord> allRecords = dataService.getAllBorrowRecords();
        for (BorrowRecord record : allRecords) {
            if (record.getBorrowId().equals(id) && record.getStatus() == 1) {
                // 检查是否逾期
                if (record.getDueTime() != null && record.getDueTime().before(new Date())) {
                    return Result.fail("图书已逾期，无法续借，请先还书");
                }

                // 续借14天
                Calendar cal = Calendar.getInstance();
                cal.setTime(record.getDueTime());
                cal.add(Calendar.DAY_OF_MONTH, 14);
                record.setDueTime(cal.getTime());
                dataService.updateBorrowRecord(record);

                log.info("续借成功：借阅记录ID {}", id);
                return Result.success("续借成功，新应还日期：" + record.getDueTime().toLocaleString());
            }
        }
        return Result.fail("借阅记录不存在或已归还");
    }

    // ========== 辅助方法 ==========

    @GetMapping("/borrows/record/{id}")
    @ResponseBody
    public Result getBorrowRecord(@PathVariable Integer id) {
        BorrowRecord record = dataService.getAllBorrowRecords().stream()
                .filter(r -> r.getBorrowId().equals(id))
                .findFirst()
                .orElse(null);
        if (record == null) {
            return Result.fail("记录不存在");
        }
        return Result.success(record);
    }
}