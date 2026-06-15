package com.example.librarysystem.controller;

import com.example.librarysystem.service.DataService;
import com.example.librarysystem.utils.Result;
import com.example.librarysystem.entity.Book;
import com.example.librarysystem.entity.BorrowRecord;
import com.example.librarysystem.entity.Reader;
import com.example.librarysystem.service.ReaderService;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;           // ✅ 添加
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.poi.ss.usermodel.*;      // ✅ 添加
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

@Controller
@RequestMapping("/reader")
@Slf4j
public class ReaderController {

    @Autowired
    private ReaderService readerService;

    @Autowired
    private DataService dataService;

    // ========== 读者端（前台） ==========

    @PostMapping("/login")
    @ResponseBody
    public Result login(@RequestParam String readerAccount,
                        @RequestParam String password,
                        HttpSession session) {
        log.info("读者登录请求：{}", readerAccount);

        // 从数据库获取真实读者信息（用 readerNo 匹配账号）
        List<Reader> allReaders = dataService.getAllReaders();

        //=================调试============================================
        log.info("数据库中共有 {} 位读者", allReaders.size());  // ✅ 添加
        log.info("第一位读者账号：{}", allReaders.isEmpty() ? "无" : allReaders.get(0).getReaderNo());  // ✅ 添加
        //=========================调试结束=====================================


        Reader reader = allReaders.stream()
                .filter(r -> readerAccount.equals(r.getReaderNo()))
                .findFirst()
                .orElse(null);

        //====================调试========================================
        log.info("匹配到的读者：{}", reader != null ? reader.getReaderName() : "null");  // ✅ 添加
        //==========================调试结束==============================

        if (reader != null && password.equals(reader.getPassword())) {
            // 添加状态检查
            if (reader.getStatus() == 0) {
                return Result.fail("账号已被禁用，请联系管理员");
            }
            session.setAttribute("reader", reader);
            return Result.success("登录成功");
        }

        // 备用：写死测试账号
        if ("reader001".equals(readerAccount) && "123456".equals(password)) {
            Reader mockReader = new Reader();
            mockReader.setReaderId(1);
            mockReader.setReaderNo("reader001");
            mockReader.setReaderName("张三");
            mockReader.setStatus(1);
            session.setAttribute("reader", mockReader);
            return Result.success("登录成功");
        }

        return Result.fail("账号或密码错误");
    }

    @GetMapping("/index")
    public String index(HttpSession session, Model model) {
        Reader reader = (Reader) session.getAttribute("reader");
        if (reader == null) {
            return "redirect:/login";
        }
        model.addAttribute("reader", reader);
        return "reader/index";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.removeAttribute("reader");
        return "redirect:/login";
    }

    // ========== 管理员端（后台管理读者） ==========

    @GetMapping("/manage")
    public String managePage() {
        return "admin/readers";
    }

    @GetMapping("/list")
    @ResponseBody
    public Result getReaderList(@RequestParam(required = false) String keyword) {
        List<Reader> result = dataService.getAllReaders();
        if (keyword != null && !keyword.trim().isEmpty()) {
            String lowerKeyword = keyword.toLowerCase();
            result = result.stream()
                    .filter(r -> (r.getReaderNo() != null && r.getReaderNo().toLowerCase().contains(lowerKeyword))
                            || (r.getReaderName() != null && r.getReaderName().toLowerCase().contains(lowerKeyword))
                            || (r.getPhone() != null && r.getPhone().contains(keyword)))  // 手机号不需要转小写
                    .collect(Collectors.toList());
        }
        return Result.success(result);
    }

    @PostMapping("/add")
    @ResponseBody
    public Result addReader(@RequestBody Reader reader) {
        boolean exists = dataService.getAllReaders().stream()
                .anyMatch(r -> r.getReaderNo() != null && r.getReaderNo().equals(reader.getReaderNo()));
        if (exists) {
            return Result.fail("账号已存在");
        }
        reader.setStatus(1);
        reader.setCreateTime(new java.util.Date());
        dataService.addReader(reader);
        log.info("新增读者：{}", reader.getReaderNo());
        return Result.success(reader);
    }

    @PutMapping("/update")
    @ResponseBody
    public Result updateReader(@RequestBody Reader reader) {
        Reader existing = dataService.getReaderById(reader.getReaderId());
        if (existing == null) {
            return Result.fail("读者不存在");
        }
        reader.setPassword(existing.getPassword());
        reader.setCreateTime(existing.getCreateTime());
        dataService.updateReader(reader);
        log.info("修改读者：{}", reader.getReaderNo());
        return Result.success(reader);
    }

    @DeleteMapping("/delete/{id}")
    @ResponseBody
    public Result deleteReader(@PathVariable Integer id) {
        dataService.deleteReader(id);
        log.info("删除读者：{}", id);
        return Result.success("删除成功");
    }

    @PutMapping("/resetPassword/{id}")
    @ResponseBody
    public Result resetPassword(@PathVariable Integer id) {
        Reader reader = dataService.getReaderById(id);
        if (reader == null) {
            return Result.fail("读者不存在");
        }
        reader.setPassword("123456");
        dataService.updateReader(reader);
        log.info("重置密码：{}", reader.getReaderNo());
        return Result.success("密码已重置为123456");
    }

    // ========== 读者端功能 ==========

    @GetMapping("/books")
    public String booksPage(HttpSession session, Model model) {
        Reader reader = (Reader) session.getAttribute("reader");
        if (reader == null) {
            return "redirect:/login";
        }
        model.addAttribute("reader", reader);
        return "reader/books";
    }

    @GetMapping("/books/list")
    @ResponseBody
    public Result getBookListForReader(@RequestParam(required = false) String keyword) {
        List<Book> allBooks = dataService.getAllBooks();
        if (keyword != null && !keyword.trim().isEmpty()) {
            allBooks = allBooks.stream()
                    .filter(b -> (b.getBookName() != null && b.getBookName().contains(keyword))
                            || (b.getAuthor() != null && b.getAuthor().contains(keyword)))
                    .collect(Collectors.toList());
        }
        return Result.success(allBooks);
    }

    @GetMapping("/my-borrows")
    public String myBorrowsPage(HttpSession session, Model model) {
        Reader reader = (Reader) session.getAttribute("reader");
        if (reader == null) {
            return "redirect:/login";
        }
        model.addAttribute("reader", reader);
        return "reader/my-borrows";
    }

    @GetMapping("/my-borrows/list")
    @ResponseBody
    public Result getMyBorrows(HttpSession session) {
        Reader reader = (Reader) session.getAttribute("reader");
        if (reader == null) {
            return Result.fail("请先登录");
        }
        List<BorrowRecord> myRecords = dataService.getBorrowRecordsByReaderId(reader.getReaderId());
        return Result.success(myRecords);
    }

    // ========== 个人信息管理 ==========

    @GetMapping("/profile")
    public String profilePage(HttpSession session, Model model) {
        Reader reader = (Reader) session.getAttribute("reader");
        if (reader == null) {
            return "redirect:/login";
        }
        model.addAttribute("reader", reader);
        return "reader/profile";
    }

    @GetMapping("/profile/info")
    @ResponseBody
    public Result getProfileInfo(HttpSession session) {
        Reader reader = (Reader) session.getAttribute("reader");
        if (reader == null) {
            return Result.fail("请先登录");
        }
        reader.setPassword(null);
        return Result.success(reader);
    }

    @PutMapping("/profile/update")
    @ResponseBody
    public Result updateProfile(@RequestBody Reader updatedReader, HttpSession session) {
        Reader sessionReader = (Reader) session.getAttribute("reader");
        if (sessionReader == null) {
            return Result.fail("请先登录");
        }

        // 只允许修改姓名、电话（没有 email 字段）
        sessionReader.setReaderName(updatedReader.getReaderName());
        sessionReader.setPhone(updatedReader.getPhone());

        dataService.updateReader(sessionReader);
        session.setAttribute("reader", sessionReader);

        log.info("读者{}修改了个人信息", sessionReader.getReaderNo());
        return Result.success("修改成功");
    }

    @PutMapping("/profile/change-password")
    @ResponseBody
    public Result changePassword(@RequestParam String oldPassword,
                                 @RequestParam String newPassword,
                                 HttpSession session) {
        Reader sessionReader = (Reader) session.getAttribute("reader");
        if (sessionReader == null) {
            return Result.fail("请先登录");
        }

        Reader realReader = dataService.getReaderById(sessionReader.getReaderId());
        if (realReader == null) {
            return Result.fail("用户不存在");
        }

        if (!realReader.getPassword().equals(oldPassword)) {
            return Result.fail("原密码错误");
        }

        if (newPassword == null || newPassword.length() < 6) {
            return Result.fail("新密码长度不能少于6位");
        }

        realReader.setPassword(newPassword);
        dataService.updateReader(realReader);
        sessionReader.setPassword(null);

        log.info("读者{}修改了密码", sessionReader.getReaderNo());
        return Result.success("密码修改成功");
    }

    // ========== 图书详情 ==========

    @GetMapping("/book/{id}")
    public String bookDetailPage(@PathVariable Long id, HttpSession session, Model model) {
        Reader reader = (Reader) session.getAttribute("reader");
        if (reader == null) {
            return "redirect:/login";
        }
        Book book = dataService.getBookById(id);
        if (book == null) {
            return "redirect:/reader/books";
        }
        model.addAttribute("reader", reader);
        model.addAttribute("book", book);
        return "reader/book-detail";
    }

    @GetMapping("/book/detail/{id}")
    @ResponseBody
    public Result getBookDetail(@PathVariable Long id) {
        Book book = dataService.getBookById(id);
        if (book == null) {
            return Result.fail("图书不存在");
        }
        return Result.success(book);
    }

    // ========== 导出读者 Excel ==========
    @GetMapping("/export")
    public void exportReaders(HttpServletResponse response) throws IOException {
        // 1. 获取所有读者
        List<Reader> readers = dataService.getAllReaders();

        // 2. 创建 Excel 工作簿
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("读者列表");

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
        String[] columns = {"序号", "账号", "姓名", "性别", "学院", "专业", "手机号", "状态", "注册时间"};
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < columns.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(columns[i]);
            cell.setCellStyle(headerStyle);
            sheet.setColumnWidth(i, 4000);
        }

        // 5. 填充数据
        int rowNum = 1;
        for (Reader reader : readers) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(reader.getReaderId());
            row.createCell(1).setCellValue(reader.getReaderNo() != null ? reader.getReaderNo() : "");
            row.createCell(2).setCellValue(reader.getReaderName() != null ? reader.getReaderName() : "");
            row.createCell(3).setCellValue(reader.getGender() != null ? reader.getGender() : "");
            row.createCell(4).setCellValue(reader.getCollege() != null ? reader.getCollege() : "");
            row.createCell(5).setCellValue(reader.getMajor() != null ? reader.getMajor() : "");
            row.createCell(6).setCellValue(reader.getPhone() != null ? reader.getPhone() : "");
            row.createCell(7).setCellValue(reader.getStatus() == 1 ? "启用" : "禁用");
            row.createCell(8).setCellValue(reader.getCreateTime() != null ? reader.getCreateTime().toString() : "");
        }

        // 6. 设置响应头
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=readers_" + LocalDate.now() + ".xlsx");

        workbook.write(response.getOutputStream());
        workbook.close();
    }
}