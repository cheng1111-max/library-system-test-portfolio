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
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;           // ✅ 添加
import java.time.LocalDate;
import java.util.ArrayList;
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

    @Autowired
    private com.example.librarysystem.utils.SqlExportUtil sqlExportUtil;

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
                            || (r.getPhone() != null && r.getPhone().contains(keyword)))
                    .collect(Collectors.toList());
        }
        return Result.success(result);
    }

    @GetMapping("/page")
    @ResponseBody
    public Result getReaderPage(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        return readerService.page(keyword, pageNum, pageSize);
    }

    @GetMapping("/readers/find-page")
    @ResponseBody
    public Result findReaderPage(
            @RequestParam Integer readerId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "10") int pageSize) {
        return readerService.findPage(readerId, keyword, pageSize);
    }

    @PostMapping("/add")
    @ResponseBody
    public Result addReader(@RequestBody Reader reader) {
        try {
            boolean exists = dataService.getAllReaders().stream()
                    .anyMatch(r -> r.getReaderNo() != null && r.getReaderNo().equals(reader.getReaderNo()));
            if (exists) {
                return Result.fail("账号已存在");
            }
            reader.setStatus(1);
            reader.setPassword("123456");
            if (reader.getClassName() == null || reader.getClassName().isEmpty()) reader.setClassName("无");
            if (reader.getIdentityType() == null || reader.getIdentityType().isEmpty()) reader.setIdentityType("学生");
            reader.setCreateTime(parseRegisterDate(reader.getReaderNo()));
            dataService.addReader(reader);
            try {
                sqlExportUtil.appendReadersToSql(java.util.Arrays.asList(reader));
            } catch (Exception ex) {
                log.warn("同步读者到SQL文件失败：{}", ex.getMessage());
            }
            log.info("新增读者：{}", reader.getReaderNo());
            return Result.success(reader);
        } catch (Exception e) {
            log.error("新增读者失败：", e);
            return Result.fail("新增读者失败：" + e.getMessage());
        }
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
        if (reader.getClassName() == null || reader.getClassName().isEmpty()) reader.setClassName(existing.getClassName());
        if (reader.getIdentityType() == null || reader.getIdentityType().isEmpty()) reader.setIdentityType(existing.getIdentityType());
        if (reader.getGender() == null || reader.getGender().isEmpty()) reader.setGender(existing.getGender());
        if (reader.getCollege() == null || reader.getCollege().isEmpty()) reader.setCollege(existing.getCollege());
        if (reader.getMajor() == null || reader.getMajor().isEmpty()) reader.setMajor(existing.getMajor());
        if (reader.getPhone() == null || reader.getPhone().isEmpty()) reader.setPhone(existing.getPhone());
        dataService.updateReader(reader);
        log.info("修改读者：{}", reader.getReaderNo());
        return Result.success(reader);
    }

    @DeleteMapping("/delete/{id}")
    @ResponseBody
    public Result deleteReader(@PathVariable Integer id) {
        Reader reader = dataService.getReaderById(id);
        dataService.deleteReader(id);
        if (reader != null && reader.getReaderNo() != null) {
            sqlExportUtil.removeFromDataSql("reader_data.sql", "'" + reader.getReaderNo() + "'");
        }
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
    public Result getBookListForReader(@RequestParam(required = false) String keyword,
                                       @RequestParam(defaultValue = "1") int pageNum,
                                       @RequestParam(defaultValue = "10") int pageSize) {
        return dataService.getBookService().page(keyword, pageNum, pageSize);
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

        // ✅ 从数据库重新获取完整信息（包含密码）
        Reader realReader = dataService.getReaderById(sessionReader.getReaderId());
        if (realReader == null) {
            return Result.fail("用户不存在");
        }

        // ✅ 只修改手机号（保留密码和其他所有字段）
        if (updatedReader.getPhone() != null && !updatedReader.getPhone().isEmpty()) {
            realReader.setPhone(updatedReader.getPhone());
        }

        dataService.updateReader(realReader);
        session.setAttribute("reader", realReader);

        log.info("读者{}修改了个人信息", realReader.getReaderNo());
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
            Row row = sheet.createRow(rowNum);
            row.createCell(0).setCellValue(rowNum);
            row.createCell(1).setCellValue(reader.getReaderNo() != null ? reader.getReaderNo() : "");
            row.createCell(2).setCellValue(reader.getReaderName() != null ? reader.getReaderName() : "");
            row.createCell(3).setCellValue(reader.getGender() != null ? reader.getGender() : "");
            row.createCell(4).setCellValue(reader.getCollege() != null ? reader.getCollege() : "");
            row.createCell(5).setCellValue(reader.getMajor() != null ? reader.getMajor() : "");
            row.createCell(6).setCellValue(reader.getPhone() != null ? reader.getPhone() : "");
            row.createCell(7).setCellValue(reader.getStatus() == 1 ? "启用" : "禁用");
            row.createCell(8).setCellValue(reader.getCreateTime() != null ? reader.getCreateTime().toString() : "");
            rowNum++;
        }

        // 6. 设置响应头
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=readers_" + LocalDate.now() + ".xlsx");

        workbook.write(response.getOutputStream());
        workbook.close();
    }

    // 导入读者 Excel
    @PostMapping("/import")
    @ResponseBody
    public Result<?> importReaders(@RequestParam("file") MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            return Result.fail("请选择要导入的文件");
        }

        String filename = file.getOriginalFilename();
        if (filename == null || (!filename.endsWith(".xlsx") && !filename.endsWith(".xls"))) {
            return Result.fail("请上传 Excel 文件 (.xlsx 或 .xls)");
        }

        try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);
            List<Reader> readers = new ArrayList<>();
            List<Reader> allExisting = dataService.getAllReaders();

            // ===== 格式检测：第0列若是纯数字序号 且 第1列是账号格式，判定为【导出格式】 =====
            boolean isExportFormat = false;
            for (int i = 1; i <= Math.min(3, sheet.getLastRowNum()); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                String firstCol = getCellStringValue(row.getCell(0));
                String secondCol = getCellStringValue(row.getCell(1));
                if (firstCol != null && firstCol.matches("\\d+")
                        && secondCol != null && !secondCol.trim().isEmpty()) {
                    isExportFormat = true; // 导出格式：0=序号,1=账号,...
                    break;
                }
            }
            log.info("读者导入格式判定：{}", isExportFormat ? "导出格式(有序号列)" : "普通导入格式");

            // 从第1行开始跳过表头
            int skippedCount = 0;  // 记录跳过的重复数据数量
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                int offset = isExportFormat ? 1 : 0; // 导出格式整体向右偏移1列

                // 获取账号（必填）
                String readerNo = getCellStringValue(row.getCell(offset));
                if (readerNo == null || readerNo.trim().isEmpty()) {
                    continue;
                }

                // 检查账号是否已存在
                boolean exists = allExisting.stream()
                        .anyMatch(r -> readerNo.trim().equals(r.getReaderNo()));
                if (exists) {
                    skippedCount++;
                    log.info("跳过重复读者：账号={}", readerNo.trim());
                    continue;
                }

                Reader reader = new Reader();
                reader.setReaderNo(readerNo.trim());
                reader.setReaderName(getCellStringValue(row.getCell(offset + 1)));  // 姓名
                reader.setGender(getCellStringValue(row.getCell(offset + 2)));      // 性别
                reader.setCollege(getCellStringValue(row.getCell(offset + 3)));     // 学院
                reader.setMajor(getCellStringValue(row.getCell(offset + 4)));       // 专业

                // 手机号（导出格式在 offset+5，否则在后面的列）
                String phone = getCellStringValue(row.getCell(offset + 5));
                if (phone == null || phone.isEmpty()) {
                    phone = getCellStringValue(row.getCell(offset + 6));
                }
                reader.setPhone(phone);

                // 状态列："启用/禁用"转为 1/0
                String statusStr = getCellStringValue(row.getCell(offset + 6));
                if (statusStr == null || statusStr.isEmpty()) {
                    statusStr = getCellStringValue(row.getCell(offset + 7));
                }
                if (statusStr != null && statusStr.contains("禁用")) {
                    reader.setStatus(0);
                } else {
                    reader.setStatus(1); // 默认启用
                }

                reader.setPassword("123456");
                reader.setCreateTime(parseRegisterDate(reader.getReaderNo()));
                readers.add(reader);
            }

            if (readers.isEmpty()) {
                String msg = skippedCount > 0 
                        ? "文件中所有读者账号都已存在（跳过 " + skippedCount + " 条重复数据）"
                        : "文件中没有可导入的读者数据";
                return Result.fail(msg);
            }

            // 批量插入
            int count = 0;
            List<Reader> batch = new ArrayList<>();
            int batchSize = 500;

            for (Reader reader : readers) {
                batch.add(reader);
                if (batch.size() >= batchSize) {
                    readerService.batchAdd(batch);
                    count += batch.size();
                    batch.clear();
                }
            }
            if (!batch.isEmpty()) {
                readerService.batchAdd(batch);
                count += batch.size();
            }

            log.info("批量导入读者：共 {} 条，跳过重复 {} 条", count, skippedCount);
            sqlExportUtil.appendReadersToSql(readers);
            String msg = "成功导入 " + count + " 位读者";
            if (skippedCount > 0) {
                msg += "（跳过 " + skippedCount + " 条重复数据）";
            }
            return Result.success(msg);
        } catch (Exception e) {
            log.error("导入读者失败", e);
            return Result.fail("导入失败：" + e.getMessage());
        }
    }

    // 获取单元格字符串值
    private String getCellStringValue(Cell cell) {
        if (cell == null) return "";
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return new java.text.SimpleDateFormat("yyyy-MM-dd").format(cell.getDateCellValue());
                }
                return String.valueOf((long) cell.getNumericCellValue());
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                try {
                    return String.valueOf((long) cell.getNumericCellValue());
                } catch (Exception e) {
                    return cell.getStringCellValue();
                }
            default:
                return "";
        }
    }

    private java.util.Date parseRegisterDate(String readerNo) {
        if (readerNo == null || readerNo.length() < 4) {
            return new java.util.Date();
        }
        try {
            String yearStr = readerNo.substring(0, 4);
            int year = Integer.parseInt(yearStr);
            java.util.Calendar calendar = java.util.Calendar.getInstance();
            calendar.set(year, 8, 1, 0, 0, 0);
            calendar.set(java.util.Calendar.MILLISECOND, 0);
            return calendar.getTime();
        } catch (NumberFormatException e) {
            return new java.util.Date();
        }
    }
}