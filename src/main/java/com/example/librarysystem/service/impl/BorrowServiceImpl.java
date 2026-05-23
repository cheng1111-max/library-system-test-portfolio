package com.example.librarysystem.service.impl;

import com.example.librarysystem.entity.Book;
import com.example.librarysystem.entity.BorrowRecord;
import com.example.librarysystem.entity.Reader;
import com.example.librarysystem.mapper.BookMapper;
import com.example.librarysystem.mapper.BorrowRecordMapper;
import com.example.librarysystem.mapper.ReaderMapper;
import com.example.librarysystem.service.BorrowService;
import com.example.librarysystem.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

@Service
public class BorrowServiceImpl implements BorrowService {

    @Autowired
    private BorrowRecordMapper borrowRecordMapper;
    @Autowired
    private BookMapper bookMapper;
    @Autowired
    private ReaderMapper readerMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result borrowBook(Integer readerId, Integer bookId) {
        Reader reader = readerMapper.selectById(readerId);
        if (reader == null) {
            return Result.fail("读者不存在");
        }

        Book book = bookMapper.selectById(bookId);
        if (book == null) {
            return Result.fail("图书不存在");
        }
        if (book.getAvailableStock() <= 0) {
            return Result.fail("图书库存不足，无法借阅");
        }

        int borrowCount = 0;
        if (borrowCount >= 10) {
            return Result.fail("您已借阅10本图书，无法继续借阅");
        }

        book.setAvailableStock(book.getAvailableStock() - 1);
        bookMapper.update(book);

        BorrowRecord borrowRecord = new BorrowRecord();
        borrowRecord.setReaderId(readerId);
        borrowRecord.setBookId(bookId);
        borrowRecord.setBorrowTime(new Date());
        borrowRecord.setDueTime(new Date(System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000));
        borrowRecord.setStatus("借出中");  // ✅ 改为字符串
        borrowRecordMapper.insert(borrowRecord);

        return Result.success("借书成功");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result returnBook(Integer borrowId) {
        BorrowRecord borrowRecord = borrowRecordMapper.selectById(borrowId);
        if (borrowRecord == null) {
            return Result.fail("借阅记录不存在");
        }
        if ("已归还".equals(borrowRecord.getStatus())) {  // ✅ 改为字符串比较
            return Result.fail("该图书已归还，无需重复操作");
        }

        borrowRecord.setStatus("已归还");  // ✅ 改为字符串
        borrowRecord.setReturnTime(new Date());
        borrowRecordMapper.update(borrowRecord);

        Book book = bookMapper.selectById(borrowRecord.getBookId());
        book.setAvailableStock(book.getAvailableStock() + 1);
        bookMapper.update(book);

        return Result.success("还书成功");
    }

    @Override
    public Result renewBook(Integer borrowId) {
        BorrowRecord borrowRecord = borrowRecordMapper.selectById(borrowId);
        if (borrowRecord == null) {
            return Result.fail("借阅记录不存在");
        }
        if (!"借出中".equals(borrowRecord.getStatus())) {  // ✅ 改为字符串比较
            return Result.fail("仅在借状态的图书可续借");
        }

        Date newDueTime = new Date(System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000);
        borrowRecord.setDueTime(newDueTime);
        borrowRecordMapper.update(borrowRecord);

        return Result.success("续借成功，新的应还日期：" + newDueTime);
    }
}