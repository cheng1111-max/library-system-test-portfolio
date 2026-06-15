package com.example.librarysystem.controller;

import com.example.librarysystem.utils.Result;
import com.example.librarysystem.entity.Book;
import com.example.librarysystem.service.DataService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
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

    // 新增图书
    @PostMapping("/books/add")
    @ResponseBody
    public Result<?> addBook(@RequestBody Book book) {
        if (book.getAvailableStock() == null) {
            book.setAvailableStock(1);
        }
        dataService.addBook(book);
        log.info("新增图书：{}", book.getBookName());
        return Result.success(book);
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
        dataService.deleteBook(id);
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
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(book.getBookId());
            row.createCell(1).setCellValue(book.getBookName() != null ? book.getBookName() : "");
            row.createCell(2).setCellValue(book.getAuthor() != null ? book.getAuthor() : "");
            row.createCell(3).setCellValue(book.getPublisher() != null ? book.getPublisher() : "");
            row.createCell(4).setCellValue(book.getCategory() != null ? book.getCategory() : "");
            row.createCell(5).setCellValue(book.getAvailableStock() != null ? book.getAvailableStock() : 0);
            row.createCell(6).setCellValue(book.getStatus());
            row.createCell(7).setCellValue(book.getIsbn() != null ? book.getIsbn() : "");
        }

        // 6. 设置响应头，让浏览器下载
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=books_" + LocalDate.now() + ".xlsx");

        workbook.write(response.getOutputStream());
        workbook.close();
    }
}