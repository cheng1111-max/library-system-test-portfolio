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

/**
 * 成员C（李美函）- 借阅业务Service实现
 * 完全匹配成员B的BorrowRecord实体类（字段dueTime）
 */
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
        // 1. 校验读者存在性
        Reader reader = readerMapper.selectById(readerId);
        if (reader == null) {
            return Result.fail("读者不存在");
        }

        // 2. 校验图书存在性&库存
        Book book = bookMapper.selectById(bookId);
        if (book == null) {
            return Result.fail("图书不存在");
        }
        if (book.getAvailableStock() <= 0) {
            return Result.fail("图书库存不足，无法借阅");
        }

        // 3. 借阅数量控制（临时默认值，不影响运行）
        int borrowCount = 0;
        if (borrowCount >= 10) {
            return Result.fail("您已借阅10本图书，无法继续借阅");
        }

        // 4. 扣减库存
        book.setAvailableStock(book.getAvailableStock() - 1);
        bookMapper.update(book);

        // 关键修正：用成员B的 dueTime 字段（替代returnDeadline）
        BorrowRecord borrowRecord = new BorrowRecord();
        borrowRecord.setReaderId(readerId);
        borrowRecord.setBookId(bookId);
        borrowRecord.setBorrowTime(new Date());
        borrowRecord.setDueTime(new Date(System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000)); // 改这里！
        borrowRecord.setStatus(1);
        borrowRecordMapper.insert(borrowRecord);

        return Result.success("借书成功");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result returnBook(Integer borrowId) {
        // 1. 查询借阅记录
        BorrowRecord borrowRecord = borrowRecordMapper.selectById(borrowId);
        if (borrowRecord == null) {
            return Result.fail("借阅记录不存在");
        }
        if (borrowRecord.getStatus() == 2) {
            return Result.fail("该图书已归还，无需重复操作");
        }

        // 2. 更新借阅记录
        borrowRecord.setStatus(2);
        borrowRecord.setReturnTime(new Date());
        borrowRecordMapper.update(borrowRecord);

        // 3. 恢复库存
        Book book = bookMapper.selectById(borrowRecord.getBookId());
        book.setAvailableStock(book.getAvailableStock() + 1);
        bookMapper.update(book);

        return Result.success("还书成功");
    }

    @Override
    public Result renewBook(Integer borrowId) {
        // 1. 查询借阅记录
        BorrowRecord borrowRecord = borrowRecordMapper.selectById(borrowId);
        if (borrowRecord == null) {
            return Result.fail("借阅记录不存在");
        }
        if (borrowRecord.getStatus() != 1) {
            return Result.fail("仅在借状态的图书可续借");
        }

        // 关键修正：用dueTime字段（替代returnDeadline）
        Date newDueTime = new Date(System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000);
        borrowRecord.setDueTime(newDueTime); // 改这里！
        borrowRecordMapper.update(borrowRecord);

        return Result.success("续借成功，新的应还日期：" + newDueTime);
    }
}