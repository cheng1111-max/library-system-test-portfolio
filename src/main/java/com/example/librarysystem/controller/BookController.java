package com.example.librarysystem.controller;

import com.example.librarysystem.utils.Result;
import com.example.librarysystem.entity.Book;
import com.example.librarysystem.service.DataService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

@Controller
@RequestMapping("/admin")
@Slf4j
public class BookController {

    @Autowired
    private DataService dataService;

    @Autowired
    private com.example.librarysystem.utils.SqlExportUtil sqlExportUtil;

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

    // 获取图书列表（分页）
    @GetMapping("/books/page")
    @ResponseBody
    public Result<?> getBooksPage(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        return dataService.getBookService().page(keyword, pageNum, pageSize);
    }

    // 新增图书
    @PostMapping("/books/add")
    @ResponseBody
    public Result<?> addBook(@RequestBody Book book) {
        try {
            if (book.getAvailableStock() == null) {
                book.setAvailableStock(1);
            }
            if (book.getTotalStock() == null) {
                book.setTotalStock(1);
            }
            dataService.addBook(book);
            try {
                sqlExportUtil.appendBooksToSql(java.util.Arrays.asList(book));
            } catch (Exception ex) {
                log.warn("同步图书到SQL文件失败：{}", ex.getMessage());
            }
            log.info("新增图书：{}", book.getBookName());
            return Result.success(book);
        } catch (Exception e) {
            log.error("新增图书失败：", e);
            return Result.fail("新增图书失败：" + e.getMessage());
        }
    }

    // 修改图书
    @PutMapping("/books/update")
    @ResponseBody
    public Result<?> updateBook(@RequestBody Book book) {
        Book existing = dataService.getBookById(book.getBookId().longValue());
        if (existing == null) {
            return Result.fail("图书不存在");
        }
        dataService.updateBook(book);
        log.info("修改图书：{}", book.getBookName());
        return Result.success(book);
    }

    // 删除图书
    @DeleteMapping("/books/delete/{id}")
    @ResponseBody
    public Result<?> deleteBook(@PathVariable Long id) {
        Book book = dataService.getBookById(id);
        dataService.deleteBook(id);
        if (book != null && book.getIsbn() != null) {
            sqlExportUtil.removeFromDataSql("book_data.sql", "'" + book.getIsbn() + "'");
        }
        log.info("删除图书：{}", id);
        return Result.success("删除成功");
    }

    // 导出图书 Excel
    @GetMapping("/books/export")
    public void exportBooks(HttpServletResponse response) throws IOException {
        // 1. 获取所有图书
        List<Book> books = dataService.getAllBooks();

        // 2. 创建 Excel 工作簿
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("图书列表");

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
        String[] columns = {"序号", "书名", "作者", "出版社", "分类", "库存", "状态", "ISBN"};
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < columns.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(columns[i]);
            cell.setCellStyle(headerStyle);
            sheet.setColumnWidth(i, 4000);
        }

        // 5. 填充数据
        int rowNum = 1;
        for (Book book : books) {
            Row row = sheet.createRow(rowNum);
            row.createCell(0).setCellValue(rowNum);
            row.createCell(1).setCellValue(book.getBookName() != null ? book.getBookName() : "");
            row.createCell(2).setCellValue(book.getAuthor() != null ? book.getAuthor() : "");
            row.createCell(3).setCellValue(book.getPublisher() != null ? book.getPublisher() : "");
            row.createCell(4).setCellValue(book.getCategory() != null ? book.getCategory() : "");
            row.createCell(5).setCellValue(book.getAvailableStock() != null ? book.getAvailableStock() : 0);
            row.createCell(6).setCellValue(book.getStatus());
            row.createCell(7).setCellValue(book.getIsbn() != null ? book.getIsbn() : "");
            rowNum++;
        }

        // 6. 设置响应头，让浏览器下载
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=books_" + LocalDate.now() + ".xlsx");

        workbook.write(response.getOutputStream());
        workbook.close();
    }

    // 导入图书 Excel
    @PostMapping("/books/import")
    @ResponseBody
    public Result<?> importBooks(@RequestParam("file") MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            return Result.fail("请选择要导入的文件");
        }

        String filename = file.getOriginalFilename();
        if (filename == null || (!filename.endsWith(".xlsx") && !filename.endsWith(".xls"))) {
            return Result.fail("请上传 Excel 文件 (.xlsx 或 .xls)");
        }

        try (Workbook workbook = WorkbookFactory.create(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);
            List<Book> books = new ArrayList<>();
            List<Book> allExisting = dataService.getAllBooks();  // 获取现有图书用于重复检查
            int skippedCount = 0;  // 记录跳过的重复数据数量

            // 从第1行开始跳过表头
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                // 获取第0列的值判断格式
                Cell firstCell = row.getCell(0);
                String firstValue = getCellStringValue(firstCell);
                
                // 判断格式：如果第0列是纯数字且第1列有值，说明是导出格式(有序号列)
                boolean isExportFormat = firstValue != null && firstValue.matches("\\d+") && row.getCell(1) != null;
                
                int nameCol = isExportFormat ? 1 : 0;
                Cell nameCell = row.getCell(nameCol);
                String bookName = getCellStringValue(nameCell);
                
                if (bookName == null || bookName.trim().isEmpty()) {
                    continue;
                }

                Book book = new Book();
                book.setBookName(bookName.trim());
                
                if (isExportFormat) {
                    // 导出格式: 序号(0) | 书名(1) | 作者(2) | 出版社(3) | 分类(4) | 库存(5) | 状态(6) | ISBN(7)
                    book.setAuthor(getCellStringValue(row.getCell(2)));
                    book.setPublisher(getCellStringValue(row.getCell(3)));
                    book.setCategory(getCellStringValue(row.getCell(4)));
                    book.setTotalStock(getStockValue(row.getCell(5)));
                    book.setAvailableStock(book.getTotalStock());
                    book.setIsbn(getIsbnValue(row.getCell(7)));
                } else {
                    // 导入格式: 书名(0) | 作者(1) | 出版社(2) | 分类(3) | 位置(4) | ISBN(5) | 简介(6) | 库存(7) | 日期(8)
                    book.setAuthor(getCellStringValue(row.getCell(1)));
                    book.setPublisher(getCellStringValue(row.getCell(2)));
                    book.setCategory(getCellStringValue(row.getCell(3)));
                    book.setLocation(getCellStringValue(row.getCell(4)));
                    book.setIsbn(getIsbnValue(row.getCell(5)));
                    book.setBookIntro(getCellStringValue(row.getCell(6)));
                    book.setTotalStock(getStockValue(row.getCell(7)));
                    book.setAvailableStock(book.getTotalStock());
                    
                    Cell dateCell = row.getCell(8);
                    if (dateCell != null) {
                        try {
                            book.setPublishDate(new SimpleDateFormat("yyyy-MM-dd").parse(getCellStringValue(dateCell)));
                        } catch (Exception e) {
                            // 忽略日期解析错误
                        }
                    }
                }

                // ===== 重复检查：基于 ISBN 或 书名 =====
                String isbn = book.getIsbn();
                boolean isDuplicate = false;
                if (isbn != null && !isbn.trim().isEmpty()) {
                    // ISBN 不为空时，优先用 ISBN 检查（ISBN 是唯一键）
                    isDuplicate = allExisting.stream()
                            .anyMatch(b -> isbn.trim().equals(b.getIsbn()));
                } else {
                    // ISBN 为空时，用书名+作者组合检查
                    String author = book.getAuthor() != null ? book.getAuthor().trim() : "";
                    isDuplicate = allExisting.stream()
                            .anyMatch(b -> bookName.trim().equals(b.getBookName()) 
                                    && author.equals(b.getAuthor() != null ? b.getAuthor().trim() : ""));
                }
                
                if (isDuplicate) {
                    skippedCount++;
                    log.info("跳过重复图书：书名={}, ISBN={}", bookName, isbn);
                    continue;  // 跳过已存在的图书
                }

                books.add(book);
            }

            if (books.isEmpty()) {
                String msg = skippedCount > 0 
                        ? "文件中所有图书都已存在（跳过 " + skippedCount + " 条重复数据）"
                        : "文件中没有可导入的图书数据";
                return Result.fail(msg);
            }

            log.info("开始导入图书，共 {} 条数据", books.size());
            
            int count = 0;
            List<Book> batch = new ArrayList<>();
            int batchSize = 100;

            for (Book book : books) {
                batch.add(book);
                if (batch.size() >= batchSize) {
                    try {
                        dataService.getBookService().batchAdd(batch);
                        count += batch.size();
                    } catch (Exception e) {
                        log.error("批量插入失败，批次大小: {}", batch.size(), e);
                        // 降级为逐条插入
                        for (Book b : batch) {
                            try {
                                dataService.getBookService().add(b);
                                count++;
                            } catch (Exception ex) {
                                log.warn("单条插入失败，书名: {}, ISBN: {}", b.getBookName(), b.getIsbn(), ex);
                            }
                        }
                    }
                    batch.clear();
                }
            }
            if (!batch.isEmpty()) {
                try {
                    dataService.getBookService().batchAdd(batch);
                    count += batch.size();
                } catch (Exception e) {
                    log.error("批量插入失败，批次大小: {}", batch.size(), e);
                    for (Book b : batch) {
                        try {
                            dataService.getBookService().add(b);
                            count++;
                        } catch (Exception ex) {
                            log.warn("单条插入失败，书名: {}, ISBN: {}", b.getBookName(), b.getIsbn(), ex);
                        }
                    }
                }
            }

            log.info("批量导入图书完成，成功 {} 条，跳过重复 {} 条", count, skippedCount);
            sqlExportUtil.appendBooksToSql(books);
            String msg = "成功导入 " + count + " 本图书";
            if (skippedCount > 0) {
                msg += "（跳过 " + skippedCount + " 条重复数据）";
            }
            return Result.success(msg);
        } catch (Exception e) {
            log.error("导入图书失败", e);
            return Result.fail("导入失败：" + e.getMessage());
        }
    }

    @GetMapping("/books/sync-sql")
    @ResponseBody
    public Result syncSql() {
        try {
            sqlExportUtil.exportDatabaseToSql();
            return Result.success("数据库已同步到 library_db.sql");
        } catch (Exception e) {
            log.error("同步SQL文件失败", e);
            return Result.fail("同步失败：" + e.getMessage());
        }
    }

    @GetMapping("/books/find-page")
    @ResponseBody
    public Result findBookPage(
            @RequestParam Integer bookId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "10") int pageSize) {
        return dataService.getBookService().findPage(bookId, keyword, pageSize);
    }

    private int getStockValue(Cell cell) {
        if (cell == null) return 1;
        try {
            return (int) cell.getNumericCellValue();
        } catch (Exception e) {
            try {
                String str = getCellStringValue(cell);
                return str.isEmpty() ? 1 : Integer.parseInt(str.trim());
            } catch (Exception ex) {
                return 1;
            }
        }
    }

    private String getIsbnValue(Cell cell) {
        if (cell == null) return "";
        try {
            if (cell.getCellType() == CellType.NUMERIC) {
                double num = cell.getNumericCellValue();
                if (num == Math.floor(num)) {
                    return String.valueOf((long) num);
                }
                return String.valueOf(num);
            }
            return getCellStringValue(cell);
        } catch (Exception e) {
            return getCellStringValue(cell);
        }
    }

    private String getCellStringValue(Cell cell) {
        if (cell == null) return "";
        try {
            switch (cell.getCellType()) {
                case STRING:
                    return cell.getStringCellValue().trim();
                case NUMERIC:
                    if (DateUtil.isCellDateFormatted(cell)) {
                        return new SimpleDateFormat("yyyy-MM-dd").format(cell.getDateCellValue());
                    }
                    double num = cell.getNumericCellValue();
                    if (num == Math.floor(num) && num >= 0) {
                        return String.valueOf((long) num);
                    }
                    return String.valueOf(num);
                case BOOLEAN:
                    return String.valueOf(cell.getBooleanCellValue());
                case FORMULA:
                    try {
                        return cell.getStringCellValue();
                    } catch (Exception e) {
                        try {
                            return String.valueOf(cell.getNumericCellValue());
                        } catch (Exception ex) {
                            return "";
                        }
                    }
                default:
                    return "";
            }
        } catch (Exception e) {
            return "";
        }
    }
}