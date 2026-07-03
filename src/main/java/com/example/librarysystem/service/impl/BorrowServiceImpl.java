package com.example.librarysystem.service.impl;

import com.example.librarysystem.entity.Book;
import com.example.librarysystem.entity.BorrowRecord;
import com.example.librarysystem.entity.Notice;
import com.example.librarysystem.entity.Reader;
import com.example.librarysystem.mapper.BookMapper;
import com.example.librarysystem.mapper.BorrowRecordMapper;
import com.example.librarysystem.mapper.NoticeMapper;
import com.example.librarysystem.mapper.ReaderMapper;
import com.example.librarysystem.service.BorrowService;
import com.example.librarysystem.utils.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class BorrowServiceImpl implements BorrowService {

    @Autowired
    private BorrowRecordMapper borrowRecordMapper;
    @Autowired
    private BookMapper bookMapper;
    @Autowired
    private ReaderMapper readerMapper;
    @Autowired
    private NoticeMapper noticeMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result borrowBook(Integer readerId, Integer bookId) {
        try {
            if (readerId == null) {
                return Result.fail("读者ID不能为空");
            }
            if (bookId == null) {
                return Result.fail("图书ID不能为空");
            }

            Reader reader = readerMapper.selectById(readerId);
            if (reader == null) {
                log.warn("借书失败：读者不存在，readerId={}", readerId);
                return Result.fail("读者不存在");
            }

            Book book = bookMapper.selectById(bookId);
            if (book == null) {
                log.warn("借书失败：图书不存在，bookId={}", bookId);
                return Result.fail("图书不存在");
            }
            if (book.getAvailableStock() == null || book.getAvailableStock() <= 0) {
                log.warn("借书失败：图书库存不足，bookId={}, availableStock={}", bookId, book.getAvailableStock());
                return Result.fail("图书库存不足，无法借阅");
            }

            List<BorrowRecord> readerBorrows = borrowRecordMapper.selectByReaderNo(reader.getReaderNo());
            long currentBorrowCount = readerBorrows.stream()
                    .filter(b -> "借出中".equals(b.getStatus()))
                    .count();
            if (currentBorrowCount >= 10) {
                log.warn("借书失败：读者已达借阅上限，readerId={}, currentBorrowCount={}", readerId, currentBorrowCount);
                return Result.fail("您已借阅10本图书，已达到上限，无法继续借阅");
            }

            boolean hasOverdue = readerBorrows.stream()
                    .anyMatch(b -> "借出中".equals(b.getStatus())
                            && b.getDueTime() != null && b.getDueTime().before(new Date()));
            if (hasOverdue) {
                log.warn("借书失败：读者有逾期图书未还，readerId={}", readerId);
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

            log.info("借书成功：readerId={}, readerName={}, bookId={}, bookName={}", 
                    readerId, reader.getReaderName(), bookId, book.getBookName());
            return Result.success("借书成功");
        } catch (Exception e) {
            log.error("借书失败：readerId={}, bookId={}", readerId, bookId, e);
            return Result.fail("借书失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result returnBook(Integer borrowId) {
        try {
            BorrowRecord borrowRecord = borrowRecordMapper.selectById(borrowId);
            if (borrowRecord == null) {
                log.warn("还书失败：借阅记录不存在，borrowId={}", borrowId);
                return Result.fail("借阅记录不存在");
            }
            if ("已归还".equals(borrowRecord.getStatus())) {
                log.warn("还书失败：图书已归还，borrowId={}", borrowId);
                return Result.fail("该图书已归还，无需重复操作");
            }

            borrowRecord.setStatus("已归还");
            borrowRecord.setReturnTime(new Date());
            borrowRecordMapper.update(borrowRecord);

            Book book = bookMapper.selectById(borrowRecord.getBookId());
            if (book == null) {
                log.warn("还书警告：图书不存在，bookId={}", borrowRecord.getBookId());
                return Result.success("还书成功，但对应图书记录已不存在");
            }
            book.setAvailableStock(book.getAvailableStock() + 1);
            bookMapper.update(book);

            log.info("还书成功：borrowId={}, bookId={}", borrowId, borrowRecord.getBookId());
            return Result.success("还书成功");
        } catch (Exception e) {
            log.error("还书失败：borrowId={}", borrowId, e);
            return Result.fail("还书失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result renewBook(Integer borrowId) {
        try {
            BorrowRecord borrowRecord = borrowRecordMapper.selectById(borrowId);
            if (borrowRecord == null) {
                log.warn("续借失败：借阅记录不存在，borrowId={}", borrowId);
                return Result.fail("借阅记录不存在");
            }
            if (!"借出中".equals(borrowRecord.getStatus())) {
                log.warn("续借失败：图书状态不是借出中，borrowId={}, status={}", borrowId, borrowRecord.getStatus());
                return Result.fail("仅在借状态的图书可续借");
            }

            if (borrowRecord.getDueTime() != null && borrowRecord.getDueTime().before(new Date())) {
                log.warn("续借失败：图书已逾期，borrowId={}", borrowId);
                return Result.fail("图书已逾期，无法续借，请先还书");
            }

            Date newDueTime = new Date(System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000);
            borrowRecord.setDueTime(newDueTime);
            borrowRecordMapper.update(borrowRecord);

            log.info("续借成功：borrowId={}, newDueTime={}", borrowId, newDueTime);
            return Result.success("续借成功，新的应还日期：" + newDueTime);
        } catch (Exception e) {
            log.error("续借失败：borrowId={}", borrowId, e);
            return Result.fail("续借失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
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

        int successCount = 0;
        StringBuilder reminder = new StringBuilder();
        reminder.append("已向 ").append(overdueRecords.size()).append(" 位读者发送逾期提醒：\n");

        for (BorrowRecord record : overdueRecords) {
            Reader reader = readerMapper.selectByReaderNo(record.getReaderNo());
            Book book = bookMapper.selectById(record.getBookId());

            long overdueDays = (new Date().getTime() - record.getDueTime().getTime()) / (1000 * 60 * 60 * 24);

            String content = String.format("您借阅的《%s》已逾期%d天，请尽快归还。",
                    book != null ? book.getBookName() : "未知",
                    overdueDays);

            Notice notice = new Notice();
            notice.setReaderNo(record.getReaderNo());
            notice.setBorrowId(record.getBorrowId());
            notice.setContent(content);
            notice.setNoticeType("逾期提醒");
            notice.setIsRead(0);
            notice.setSendTime(new Date());

            int row = noticeMapper.insert(notice);
            if (row > 0) successCount++;

            reminder.append(String.format("读者【%s】《%s》已逾期%d天。\n",
                    reader != null ? reader.getReaderName() : "未知",
                    book != null ? book.getBookName() : "未知",
                    overdueDays));
        }

        reminder.append("\n共成功发送 ").append(successCount).append(" 条逾期提醒通知，已同步到读者端\"我的通知\"。");
        return Result.success(reminder.toString());
    }
}