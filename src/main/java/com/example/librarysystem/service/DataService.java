package com.example.librarysystem.service;

import com.example.librarysystem.entity.Book;
import com.example.librarysystem.entity.BorrowRecord;
import com.example.librarysystem.entity.Reader;
import com.example.librarysystem.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.example.librarysystem.entity.GlobalNotice;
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

    // ========== 图书相关（完全使用队友的 BookService） ==========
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

    // ========== 读者相关（使用队友的 ReaderService） ==========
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

    // ========== 借阅相关（Mock 数据，适配队友的 BorrowRecord） ==========
    private static List<BorrowRecord> borrowList = new ArrayList<>();
    private static Integer nextBorrowId = 4;

    static {
        // 初始化 Mock 借阅数据（使用 setter 方式，适配队友的 BorrowRecord）
        Calendar cal = Calendar.getInstance();

        // 借阅记录1：读者ID=1 借了 图书ID=1
        cal.add(Calendar.DAY_OF_MONTH, -5);
        Date borrowDate1 = cal.getTime();
        cal.add(Calendar.DAY_OF_MONTH, 9);
        Date dueDate1 = cal.getTime();

        BorrowRecord record1 = new BorrowRecord();
        record1.setBorrowId(1);
        record1.setReaderId(1);
        record1.setBookId(1);
        record1.setBorrowTime(borrowDate1);
        record1.setDueTime(dueDate1);
        record1.setReturnTime(null);
        record1.setStatus(1);  // 1=借出中
        record1.setOverdueDays(0);
        borrowList.add(record1);

        // 借阅记录2：读者ID=2 借了 图书ID=2（已归还）
        cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, -10);
        Date borrowDate2 = cal.getTime();
        cal.add(Calendar.DAY_OF_MONTH, 14);
        Date dueDate2 = cal.getTime();

        BorrowRecord record2 = new BorrowRecord();
        record2.setBorrowId(2);
        record2.setReaderId(2);
        record2.setBookId(2);
        record2.setBorrowTime(borrowDate2);
        record2.setDueTime(dueDate2);
        record2.setReturnTime(new Date());
        record2.setStatus(2);  // 2=已归还
        record2.setOverdueDays(0);
        borrowList.add(record2);

        // 借阅记录3：读者ID=1 借了 图书ID=4
        BorrowRecord record3 = new BorrowRecord();
        record3.setBorrowId(3);
        record3.setReaderId(1);
        record3.setBookId(4);
        record3.setBorrowTime(new Date());
        record3.setDueTime(getDueDate(14));
        record3.setReturnTime(null);
        record3.setStatus(1);  // 1=借出中
        record3.setOverdueDays(0);
        borrowList.add(record3);
    }

    private static Date getDueDate(int days) {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, days);
        return cal.getTime();
    }

    public List<BorrowRecord> getAllBorrowRecords() {
        return new ArrayList<>(borrowList);
    }

    public List<BorrowRecord> getBorrowRecordsByReaderId(Integer readerId) {
        return getAllBorrowRecords().stream()
                .filter(r -> r.getReaderId().equals(readerId))
                .collect(Collectors.toList());
    }

    public void addBorrowRecord(BorrowRecord record) {
        Result result = borrowService.borrowBook(record.getReaderId(), record.getBookId());
        if (result != null && result.getCode() == 200) {
            record.setBorrowId(nextBorrowId++);
            borrowList.add(record);
        }
    }

    public void updateBorrowRecord(BorrowRecord record) {
        for (int i = 0; i < borrowList.size(); i++) {
            if (borrowList.get(i).getBorrowId().equals(record.getBorrowId())) {
                borrowList.set(i, record);
                break;
            }
        }
    }

    public void returnBook(Integer borrowId) {
        borrowService.returnBook(borrowId);
        for (BorrowRecord record : borrowList) {
            if (record.getBorrowId().equals(borrowId)) {
                record.setReturnTime(new Date());
                record.setStatus(2);
                break;
            }
        }
    }

    public void renewBook(Integer borrowId) {
        borrowService.renewBook(borrowId);
        for (BorrowRecord record : borrowList) {
            if (record.getBorrowId().equals(borrowId)) {
                Calendar cal = Calendar.getInstance();
                cal.setTime(record.getDueTime());
                cal.add(Calendar.DAY_OF_MONTH, 14);
                record.setDueTime(cal.getTime());
                break;
            }
        }
    }
    // ========== 全局公告相关（独立 Mock 数据） ==========
    private static List<GlobalNotice> noticeList = new ArrayList<>();
    private static Integer nextNoticeId = 3;

    static {
        noticeList.add(new GlobalNotice(1, "系统升级通知", "图书馆系统将于本周六22:00-24:00进行升级维护，届时将暂停服务，请谅解。", 1, 2, new Date(), new Date()));
        noticeList.add(new GlobalNotice(2, "新书到馆", "本周新到《Java核心技术》、《Spring Boot实战》等热门图书，欢迎借阅！", 1, 1, new Date(), new Date()));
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
}