package com.example.librarysystem.service;

import com.example.librarysystem.entity.Book;
import com.example.librarysystem.entity.BorrowRecord;
import com.example.librarysystem.entity.Notice;
import com.example.librarysystem.entity.Reader;
import com.example.librarysystem.entity.GlobalNotice;
import com.example.librarysystem.mapper.BorrowRecordMapper;
import com.example.librarysystem.mapper.NoticeMapper;
import com.example.librarysystem.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
public class DataService {

    @Autowired
    private BookService bookService;

    @Autowired
    private ReaderService readerService;

    @Autowired
    private BorrowService borrowService;

    @Autowired
    private BorrowRecordMapper borrowRecordMapper;  // ✅ 添加 Mapper

    @Autowired
    private NoticeMapper noticeMapper;  // 个人通知 Mapper

    // ========== 图书相关 ==========
    public List<Book> getAllBooks() {
        Result<List<Book>> result = bookService.list();
        if (result != null && result.getCode() == 200) {
            return result.getData();
        }
        return new ArrayList<>();
    }

    public Book getBookById(Long id) {
        return getAllBooks().stream()
                .filter(b -> b.getBookId().equals(id.intValue()))
                .findFirst()
                .orElse(null);
    }

    public List<Book> getAvailableBooks() {
        return getAllBooks().stream()
                .filter(b -> b.getAvailableStock() != null && b.getAvailableStock() > 0)
                .collect(Collectors.toList());
    }

    public void addBook(Book book) {
        bookService.add(book);
    }

    public void updateBook(Book book) {
        bookService.update(book);
    }

    public void deleteBook(Long id) {
        bookService.delete(id.intValue());
    }

    public BookService getBookService() {
        return bookService;
    }

    public ReaderService getReaderService() {
        return readerService;
    }

    // ========== 读者相关 ==========
    public List<Reader> getAllReaders() {
        Result<List<Reader>> result = readerService.list();
        if (result != null && result.getCode() == 200) {
            return result.getData();
        }
        return new ArrayList<>();
    }

    public Reader getReaderById(Integer id) {
        return getAllReaders().stream()
                .filter(r -> r.getReaderId().equals(id))
                .findFirst()
                .orElse(null);
    }

    public void addReader(Reader reader) {
        readerService.add(reader);
    }

    public void updateReader(Reader reader) {
        readerService.update(reader);
    }

    public void deleteReader(Integer id) {
        readerService.delete(id);
    }

    // ========== 借阅相关（使用 Mapper 直接查询数据库） ==========

    public List<BorrowRecord> getAllBorrowRecords() {
        return borrowRecordMapper.selectAll();
    }

    public List<BorrowRecord> getBorrowRecordsByReaderNo(String readerNo) {
        return borrowRecordMapper.selectByReaderNo(readerNo);
    }

    public void addBorrowRecord(BorrowRecord record) {
        borrowRecordMapper.insert(record);
    }

    public void updateBorrowRecord(BorrowRecord record) {
        borrowRecordMapper.update(record);
    }

    public void returnBook(Integer borrowId) {
        BorrowRecord record = borrowRecordMapper.selectById(borrowId);
        if (record != null) {
            record.setReturnTime(new Date());
            record.setStatus("已归还");
            borrowRecordMapper.update(record);
        }
    }

    public void renewBook(Integer borrowId) {
        BorrowRecord record = borrowRecordMapper.selectById(borrowId);
        if (record != null) {
            Calendar cal = Calendar.getInstance();
            cal.setTime(record.getDueTime());
            cal.add(Calendar.DAY_OF_MONTH, 14);
            record.setDueTime(cal.getTime());
            borrowRecordMapper.update(record);
        }
    }

    // ========== 全局公告相关 ==========
    private static List<GlobalNotice> noticeList = new ArrayList<>();
    private static Integer nextNoticeId = 3;

    static {
        // 使用固定时间，不再变化
        Date fixedTime = new Date(2026 - 1900, 5, 19, 10, 0, 0); // 2026年6月19日 10:00:00
        noticeList.add(new GlobalNotice(1, "系统升级通知", "图书馆系统将于本周六22:00-24:00进行升级维护，届时将暂停服务，请谅解。", 1, 2, fixedTime, fixedTime));
        noticeList.add(new GlobalNotice(2, "新书到馆", "本周新到《Java核心技术》、《Spring Boot实战》等热门图书，欢迎借阅！", 1, 1, fixedTime, fixedTime));
    }

    public List<GlobalNotice> getAllNotices() {
        return new ArrayList<>(noticeList);
    }

    public List<GlobalNotice> getPublishedNotices() {
        return noticeList.stream()
                .filter(n -> n.getStatus() == 1)
                .collect(Collectors.toList());
    }

    public GlobalNotice getNoticeById(Integer id) {
        return noticeList.stream()
                .filter(n -> n.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    public void addNotice(GlobalNotice notice) {
        notice.setId(nextNoticeId++);
        notice.setCreateTime(new Date());
        notice.setUpdateTime(new Date());
        noticeList.add(notice);
    }

    public void updateNotice(GlobalNotice notice) {
        for (int i = 0; i < noticeList.size(); i++) {
            if (noticeList.get(i).getId().equals(notice.getId())) {
                notice.setUpdateTime(new Date());
                noticeList.set(i, notice);
                break;
            }
        }
    }

    public void deleteNotice(Integer id) {
        noticeList.removeIf(n -> n.getId().equals(id));
    }

    // ========== 个人通知相关 ==========
    public List<Notice> getNoticesByReaderNo(String readerNo) {
        return noticeMapper.selectByReaderNo(readerNo);
    }

    public List<Notice> getAllPersonalNotices() {
        return noticeMapper.selectAll();
    }

    public void addNotice(Notice notice) {
        noticeMapper.insert(notice);
    }

    public void markNoticeAsRead(Integer noticeId) {
        Notice notice = noticeMapper.selectById(noticeId);
        if (notice != null) {
            notice.setIsRead(1);
            noticeMapper.update(notice);
        }
    }
}