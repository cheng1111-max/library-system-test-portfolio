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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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

            String isbn = book.getIsbn() != null ? book.getIsbn().trim() : null;
            Book existingInDb = null;
            if (isbn != null && !isbn.isEmpty()) {
                existingInDb = dataService.getAllBooks().stream()
                        .filter(b -> isbn.equals(b.getIsbn()))
                        .findFirst()
                        .orElse(null);
            }

            Result<?> result = dataService.getBookService().add(book);
            if (result.getCode() != 200) {
                return result;
            }

            try {
                if (existingInDb != null) {
                    // ISBN已存在，是库存累加操作，更新SQL文件中的库存
                    int newTotalStock = (existingInDb.getTotalStock() != null ? existingInDb.getTotalStock() : 0)
                            + (book.getTotalStock() != null ? book.getTotalStock() : 1);
                    int newAvailableStock = (existingInDb.getAvailableStock() != null ? existingInDb.getAvailableStock() : 0)
                            + (book.getAvailableStock() != null ? book.getAvailableStock() : 1);
                    sqlExportUtil.updateBookStockInSql(isbn, newTotalStock, newAvailableStock);
                } else {
                    // 真正的新增图书，追加到SQL文件
                    sqlExportUtil.appendBooksToSql(java.util.Arrays.asList(book));
                }
            } catch (Exception ex) {
                log.warn("同步图书到SQL文件失败：{}", ex.getMessage());
            }
            log.info("新增/累加图书：{}", book.getBookName());
            return result;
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
        try {
            Book book = dataService.getBookById(id);
            if (book == null) {
                return Result.fail("图书不存在");
            }
            Result<?> result = dataService.getBookService().delete(id.intValue());
            if (result.getCode() != 200) {
                return result;
            }
            if (book.getIsbn() != null) {
                try {
                    sqlExportUtil.removeFromDataSql("library_db.sql", "'" + book.getIsbn() + "'");
                } catch (Exception ex) {
                    log.warn("同步删除到SQL文件失败：{}", ex.getMessage());
                }
            }
            log.info("删除图书：{}", id);
            return Result.success("删除成功");
        } catch (Exception e) {
            String message = e.getMessage();
            if (message != null && (message.contains("foreign key constraint") 
                    || message.contains("外键约束") 
                    || message.contains("FOREIGN KEY"))) {
                String errorMsg = "删除失败：该图书存在借阅记录，无法删除";
                log.error(errorMsg + "，bookId={}", id, e);
                return Result.fail(errorMsg);
            }
            log.error("删除图书失败：", e);
            return Result.fail("删除失败：" + e.getMessage());
        }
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
        String[] columns = {"序号", "书名", "作者", "出版社", "分类", "库存", "状态", "ISBN", "出版日期"};
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < columns.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(columns[i]);
            cell.setCellStyle(headerStyle);
            sheet.setColumnWidth(i, 4000);
        }

        // 5. 填充数据
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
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
            row.createCell(8).setCellValue(book.getPublishDate() != null ? dateFormat.format(book.getPublishDate()) : "");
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
            List<Book> allExisting = dataService.getAllBooks();
            Map<String, Book> existingByIsbn = new HashMap<>();
            for (Book b : allExisting) {
                if (b.getIsbn() != null && !b.getIsbn().trim().isEmpty()) {
                    existingByIsbn.put(b.getIsbn().trim(), b);
                }
            }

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
                    // 导出格式: 序号(0) | 书名(1) | 作者(2) | 出版社(3) | 分类(4) | 库存(5) | 状态(6) | ISBN(7) | 出版日期(8)
                    book.setAuthor(getCellStringValue(row.getCell(2)));
                    book.setPublisher(getCellStringValue(row.getCell(3)));
                    book.setCategory(getCellStringValue(row.getCell(4)));
                    book.setTotalStock(getStockValue(row.getCell(5)));
                    book.setAvailableStock(book.getTotalStock());
                    book.setIsbn(getIsbnValue(row.getCell(7)));
                    Cell dateCell = row.getCell(8);
                    if (dateCell != null) {
                        try {
                            book.setPublishDate(new SimpleDateFormat("yyyy-MM-dd").parse(getCellStringValue(dateCell)));
                        } catch (Exception e) {
                            // 忽略日期解析错误
                        }
                    }
                } else {
                    // 导入格式: 书名(0) | 作者(1) | 出版社(2) | 分类(3) | ISBN(4) | 库存(5) | 日期(6)
                    book.setAuthor(getCellStringValue(row.getCell(1)));
                    book.setPublisher(getCellStringValue(row.getCell(2)));
                    book.setCategory(getCellStringValue(row.getCell(3)));
                    book.setIsbn(getIsbnValue(row.getCell(4)));
                    book.setTotalStock(getStockValue(row.getCell(5)));
                    book.setAvailableStock(book.getTotalStock());
                    Cell dateCell = row.getCell(6);
                    if (dateCell != null) {
                        try {
                            book.setPublishDate(new SimpleDateFormat("yyyy-MM-dd").parse(getCellStringValue(dateCell)));
                        } catch (Exception e) {
                            // 忽略日期解析错误
                        }
                    }
                }

                books.add(book);
            }

            if (books.isEmpty()) {
                return Result.fail("文件中没有可导入的图书数据");
            }

            log.info("开始导入图书，共 {} 条数据", books.size());
            
            // 区分新增图书和库存更新的图书
            List<Book> newBooks = new ArrayList<>();
            Map<String, Integer[]> stockUpdates = new HashMap<>(); // isbn -> [新增totalStock, 新增availableStock]

            for (Book book : books) {
                String isbn = book.getIsbn() != null ? book.getIsbn().trim() : null;
                if (isbn != null && !isbn.isEmpty() && existingByIsbn.containsKey(isbn)) {
                    Book existing = existingByIsbn.get(isbn);
                    int addTotal = book.getTotalStock() != null ? book.getTotalStock() : 1;
                    int addAvailable = book.getAvailableStock() != null ? book.getAvailableStock() : 1;
                    if (stockUpdates.containsKey(isbn)) {
                        Integer[] prev = stockUpdates.get(isbn);
                        prev[0] += addTotal;
                        prev[1] += addAvailable;
                    } else {
                        stockUpdates.put(isbn, new Integer[]{addTotal, addAvailable,
                                existing.getTotalStock() != null ? existing.getTotalStock() : 0,
                                existing.getAvailableStock() != null ? existing.getAvailableStock() : 0});
                    }
                } else {
                    newBooks.add(book);
                }
            }

            Result<?> result = dataService.getBookService().batchAdd(books);
            
            log.info("批量导入图书完成: {}", result.getMsg());
            
            // SQL 同步
            try {
                // 新增的图书追加到SQL
                if (!newBooks.isEmpty()) {
                    sqlExportUtil.appendBooksToSql(newBooks);
                }
                // 库存更新的图书修改SQL中的库存
                for (Map.Entry<String, Integer[]> entry : stockUpdates.entrySet()) {
                    String isbn = entry.getKey();
                    Integer[] vals = entry.getValue();
                    int newTotal = vals[2] + vals[0];
                    int newAvailable = vals[3] + vals[1];
                    sqlExportUtil.updateBookStockInSql(isbn, newTotal, newAvailable);
                }
            } catch (Exception ex) {
                log.warn("同步导入图书到SQL文件失败：{}", ex.getMessage());
            }
            return result;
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