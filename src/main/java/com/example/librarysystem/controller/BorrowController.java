package com.example.librarysystem.controller;

import com.example.librarysystem.service.BorrowRecordService;
import com.example.librarysystem.service.BorrowService;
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
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
@Controller
@RequestMapping("/admin")
@Slf4j
public class BorrowController {

    @Autowired
    private DataService dataService;

    @Autowired
    private BorrowService borrowService;

    @Autowired
    private BorrowRecordService borrowRecordService;

    @Autowired
    private com.example.librarysystem.utils.SqlExportUtil sqlExportUtil;

    @GetMapping("/borrows")
    public String borrowsPage() {
        return "admin/borrows";
    }

    @GetMapping("/borrows/list")
    @ResponseBody
    public Result getBorrowList(@RequestParam(required = false) String keyword,
                                @RequestParam(required = false) String filter) {
        List<BorrowRecord> result = dataService.getAllBorrowRecords();

        // 筛选逻辑
        if ("today".equals(filter)) {
            Calendar todayStart = Calendar.getInstance();
            todayStart.set(Calendar.HOUR_OF_DAY, 0);
            todayStart.set(Calendar.MINUTE, 0);
            todayStart.set(Calendar.SECOND, 0);
            Date todayStartDate = todayStart.getTime();
            result = result.stream()
                    .filter(r -> r.getBorrowTime() != null && r.getBorrowTime().after(todayStartDate))
                    .collect(Collectors.toList());
            log.info("筛选今日借阅，共 {} 条", result.size());
        } else if ("borrowed".equals(filter)) {
            result = result.stream()
                    .filter(r -> "借出中".equals(r.getStatus()))
                    .collect(Collectors.toList());
            log.info("筛选当前借出，共 {} 条", result.size());
        } else if ("overdue".equals(filter)) {
            result = result.stream()
                    .filter(r -> "借出中".equals(r.getStatus())
                            && r.getDueTime() != null
                            && r.getDueTime().before(new Date()))
                    .collect(Collectors.toList());
            log.info("筛选逾期未还，共 {} 条", result.size());
        }

        // 关键词搜索
        if (keyword != null && !keyword.trim().isEmpty()) {
            result = result.stream()
                    .filter(b -> b.getReaderId().toString().contains(keyword)
                            || b.getBookId().toString().contains(keyword))
                    .collect(Collectors.toList());
        }

        return Result.success(result);
    }

    @GetMapping("/borrows/page")
    @ResponseBody
    public Result getBorrowPage(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        return borrowRecordService.page(keyword, pageNum, pageSize);
    }

    @GetMapping("/borrows/available-books")
    @ResponseBody
    public Result getAvailableBooks() {
        List<Book> available = dataService.getAvailableBooks();
        return Result.success(available);
    }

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
                             @RequestParam Integer bookId) {
        try {
            Reader reader = dataService.getReaderById(readerId);
            if (reader == null) {
                return Result.fail("读者不存在");
            }
            if (reader.getStatus() == 0) {
                return Result.fail("读者账号已被禁用，无法借书");
            }
            Book book = dataService.getBookById(bookId.longValue());
            if (book == null) {
                return Result.fail("图书不存在");
            }

            if (!"可借".equals(book.getStatus())) {
                return Result.fail("图书已被借出");
            }

            if (book.getAvailableStock() == null || book.getAvailableStock() <= 0) {
                return Result.fail("图书库存不足，无法借阅");
            }

            List<BorrowRecord> readerBorrows = dataService.getBorrowRecordsByReaderNo(reader.getReaderNo());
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

            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.DAY_OF_MONTH, 30);
            Date dueTime = cal.getTime();

            BorrowRecord record = new BorrowRecord();
            record.setReaderNo(reader.getReaderNo());
            record.setBookId(bookId);
            record.setBorrowTime(new Date());
            record.setDueTime(dueTime);
            record.setStatus("借出中");
            record.setReturnTime(null);
            record.setOverdueDays(0);
            record.setAdminId(0);

            dataService.addBorrowRecord(record);

            book.setAvailableStock(book.getAvailableStock() - 1);
            dataService.updateBook(book);

            // SQL 同步用 try-catch 包装，避免文件操作异常影响主流程
            try {
                sqlExportUtil.appendBorrowsToSql(java.util.Arrays.asList(record));
            } catch (Exception ex) {
                log.warn("同步借阅记录到SQL文件失败：{}", ex.getMessage());
            }

            log.info("借书成功：读者【{}】借了《{}》", reader.getReaderName(), book.getBookName());
            return Result.success(record.getBorrowId());
        } catch (Exception e) {
            log.error("借书失败：readerId={}, bookId={}, 错误：", readerId, bookId, e);
            return Result.fail("借书失败：" + e.getMessage());
        }
    }

    // 还书
    @PutMapping("/borrows/return/{id}")
    @ResponseBody
    public Result returnBook(@PathVariable Integer id) {
        List<BorrowRecord> allRecords = dataService.getAllBorrowRecords();
        for (BorrowRecord record : allRecords) {
            if (record.getBorrowId().equals(id) && "借出中".equals(record.getStatus())) {  // ✅ 改为字符串比较
                record.setReturnTime(new Date());
                record.setStatus("已归还");  // ✅ 改为字符串
                dataService.updateBorrowRecord(record);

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
            if (record.getBorrowId().equals(id) && "借出中".equals(record.getStatus())) {  // ✅ 改为字符串比较
                if (record.getDueTime() != null && record.getDueTime().before(new Date())) {
                    return Result.fail("图书已逾期，无法续借，请先还书");
                }

                Calendar cal = Calendar.getInstance();
                cal.setTime(record.getDueTime());
                cal.add(Calendar.DAY_OF_MONTH, 30);
                record.setDueTime(cal.getTime());
                dataService.updateBorrowRecord(record);

                log.info("续借成功：借阅记录ID {}", id);
                return Result.success("续借成功，新应还日期：" + record.getDueTime().toLocaleString());
            }
        }
        return Result.fail("借阅记录不存在或已归还");
    }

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

    // 查询某条借阅记录在第几页
    @GetMapping("/borrows/find-page")
    @ResponseBody
    public Result findBorrowPage(
            @RequestParam Integer borrowId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "10") int pageSize) {
        return borrowRecordService.findPage(borrowId, keyword, pageSize);
    }

    @PostMapping("/borrows/remind-overdue")
    @ResponseBody
    public Result remindOverdueReaders() {
        return borrowService.remindOverdueReaders();
    }

    // 导出借阅记录 Excel
    @GetMapping("/borrows/export")
    public void exportBorrowRecords(HttpServletResponse response) throws IOException {
        // 1. 获取所有借阅记录
        List<BorrowRecord> records = dataService.getAllBorrowRecords();

        // 2. 创建 Excel 工作簿
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("借阅记录");

        // 3. 创建表头样式
        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);
        headerStyle.setBorderBottom(BorderStyle.THIN);
        headerStyle.setBorderTop(BorderStyle.THIN);
        headerStyle.setBorderLeft(BorderStyle.THIN);
        headerStyle.setBorderRight(BorderStyle.THIN);

        // 4. 创建表头
        String[] columns = {"序号", "读者ID", "读者姓名", "图书ID", "书名", "借书日期", "应还日期", "实际还书日期", "状态"};
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < columns.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(columns[i]);
            cell.setCellStyle(headerStyle);
            sheet.setColumnWidth(i, 4000);
        }

        // 5. 填充数据
        int rowNum = 1;
        for (BorrowRecord record : records) {
            Row row = sheet.createRow(rowNum);
            row.createCell(0).setCellValue(rowNum);
            row.createCell(1).setCellValue(record.getReaderId());
            row.createCell(2).setCellValue(record.getReaderName() != null ? record.getReaderName() : "");
            row.createCell(3).setCellValue(record.getBookId());
            row.createCell(4).setCellValue(record.getBookName() != null ? record.getBookName() : "");

            // 借书日期
            if (record.getBorrowTime() != null) {
                row.createCell(5).setCellValue(record.getBorrowTime().toString());
            } else {
                row.createCell(5).setCellValue("");
            }

            // 应还日期
            if (record.getDueTime() != null) {
                row.createCell(6).setCellValue(record.getDueTime().toString());
            } else {
                row.createCell(6).setCellValue("");
            }

            // 实际还书日期
            if (record.getReturnTime() != null) {
                row.createCell(7).setCellValue(record.getReturnTime().toString());
            } else {
                row.createCell(7).setCellValue("");
            }

            // 状态
            String statusText = record.getStatus();
            if ("借出中".equals(statusText) && record.getDueTime() != null && record.getDueTime().before(new Date())) {
                statusText = "逾期";
            }
            row.createCell(8).setCellValue(statusText);
            rowNum++;
        }

        // 6. 设置响应头，让浏览器下载
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=borrows_" + LocalDate.now() + ".xlsx");

        workbook.write(response.getOutputStream());
        workbook.close();
    }
}