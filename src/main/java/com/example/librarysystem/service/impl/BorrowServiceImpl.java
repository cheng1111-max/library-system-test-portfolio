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
import java.util.List;
import java.util.stream.Collectors;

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
        if (readerId == null) {
            return Result.fail("读者ID不能为空");
        }
        if (bookId == null) {
            return Result.fail("图书ID不能为空");
        }

        Reader reader = readerMapper.selectById(readerId);
        if (reader == null) {
            return Result.fail("读者不存在");
        }

        Book book = bookMapper.selectById(bookId);
        if (book == null) {
            return Result.fail("图书不存在");
        }
        if (book.getAvailableStock() == null || book.getAvailableStock() <= 0) {
            return Result.fail("图书库存不足，无法借阅");
        }

        List<BorrowRecord> readerBorrows = borrowRecordMapper.selectByReaderId(readerId);
        long currentBorrowCount = readerBorrows.stream()
                .filter(b -> "借出中".equals(b.getStatus()))
                .count();
        if (currentBorrowCount >= 10) {
            return Result.fail("您已借阅10本图书，已达到上限，无法继续借阅");
        }

        boolean hasOverdue = readerBorrows.stream()
                .anyMatch(b -> "借出中".equals(b.getStatus())
                        && b.getDueTime() != null && b.getDueTime().before(new Date()));
        if (hasOverdue) {
            return Result.fail("该读者有逾期图书未还，无法继续借书");
        }

        book.setAvailableStock(book.getAvailableStock() - 1);
        bookMapper.update(book);

        BorrowRecord borrowRecord = new BorrowRecord();
        borrowRecord.setReaderId(readerId);
        borrowRecord.setBookId(bookId);
        borrowRecord.setBorrowTime(new Date());
        borrowRecord.setDueTime(new Date(System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000));
        borrowRecord.setStatus("借出中");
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

    @Override
    public Result remindOverdueReaders() {
        List<BorrowRecord> allRecords = borrowRecordMapper.selectAll();
        
        List<BorrowRecord> overdueRecords = allRecords.stream()
                .filter(b -> "借出中".equals(b.getStatus())
                        && b.getDueTime() != null
                        && b.getDueTime().before(new Date()))
                .collect(Collectors.toList());

        if (overdueRecords.isEmpty()) {
            return Result.success("当前没有逾期未还的图书");
        }

        StringBuilder reminder = new StringBuilder();
        reminder.append("逾期未还提醒：\n");
        
        for (BorrowRecord record : overdueRecords) {
            Reader reader = readerMapper.selectById(record.getReaderId());
            Book book = bookMapper.selectById(record.getBookId());
            
            long overdueDays = (new Date().getTime() - record.getDueTime().getTime()) / (1000 * 60 * 60 * 24);
            
            reminder.append(String.format("读者【%s】借阅的《%s》已逾期%d天，请尽快归还。\n",
                    reader != null ? reader.getReaderName() : "未知",
                    book != null ? book.getBookName() : "未知",
                    overdueDays));
        }

        return Result.success(reminder.toString());
    }
}