package com.example.librarysystem.controller;

import com.example.librarysystem.service.DataService;
import com.example.librarysystem.utils.PasswordUtil;
import com.example.librarysystem.utils.Result;
import com.example.librarysystem.utils.TokenManager;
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

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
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

    @Autowired
    private TokenManager tokenManager;

    // ========== 读者端（前台）==========

    @PostMapping("/login")
    @ResponseBody
    public Result login(@RequestParam String readerAccount,
                        @RequestParam String password,
                        HttpSession session) {
        log.info("读者登录请求：{}", readerAccount);

        List<Reader> allReaders = dataService.getAllReaders();

        Reader reader = allReaders.stream()
                .filter(r -> readerAccount.equals(r.getReaderNo()))
                .findFirst()
                .orElse(null);

        if (reader != null) {
            // 用 PasswordUtil 验证密码（支持明文旧数据和 hash 新数据）
            boolean passwordOk = PasswordUtil.verify(password, reader.getPassword())
                    || reader.getPassword().equals(password);
            if (passwordOk) {
                if (reader.getStatus() == 0) {
                    return Result.fail("账号已被禁用，请联系管理员");
                }
                // 关键：生成 token，不同浏览器/标签页拿到的 token 都不一样
                String token = tokenManager.createReaderToken(reader);
                log.info("读者登录成功：{}，token={}", reader.getReaderName(), token.substring(0, 8) + "...");

                // 同时写入 session 作为备用（防止 URL 跳转时丢失 token）
                session.setAttribute("reader", reader);

                java.util.Map<String, Object> data = new java.util.HashMap<>();
                data.put("token", token);
                data.put("reader", reader);
                return Result.success(data);
            }
        }

        // 备用：写死测试账号
        if ("reader001".equals(readerAccount) && "123456".equals(password)) {
            Reader mockReader = new Reader();
            mockReader.setReaderId(1);
            mockReader.setReaderNo("reader001");
            mockReader.setReaderName("张三");
            mockReader.setStatus(1);
            String token = tokenManager.createReaderToken(mockReader);
            session.setAttribute("reader", mockReader);
            java.util.Map<String, Object> data = new java.util.HashMap<>();
            data.put("token", token);
            data.put("reader", mockReader);
            return Result.success(data);
        }

        return Result.fail("账号或密码错误");
    }

    /**
     * 从请求中提取 token，解析出当前读者
     * 失败返回 null
     */
    private Reader getCurrentReader(String token) {
        if (token == null || token.isEmpty()) return null;
        Object obj = tokenManager.getReaderUser(token);
        return (obj instanceof Reader) ? (Reader) obj : null;
    }

    @GetMapping("/index")
    public String index(@RequestParam(required = false) String token,
                        @RequestHeader(value = "Authorization", required = false) String authHeader,
                        HttpSession session, Model model) {
        // 优先使用 token，其次 session（兼容旧代码）
        Reader reader = getCurrentReader(TokenManager.extractToken(authHeader, null, token));
        if (reader == null) reader = (Reader) session.getAttribute("reader");

        if (reader == null) {
            return "redirect:/login";
        }
        model.addAttribute("reader", reader);
        model.addAttribute("token", TokenManager.extractToken(authHeader, null, token));
        return "reader/index";
    }

    @GetMapping("/logout")
    public String logout(@RequestParam(required = false) String token,
                         @RequestHeader(value = "Authorization", required = false) String authHeader,
                         HttpSession session) {
        String t = TokenManager.extractToken(authHeader, null, token);
        if (t != null) tokenManager.removeToken(t);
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

    @GetMapping("/college-major")
    @ResponseBody
    public Result getCollegeMajorList() {
        java.util.List<java.util.Map<String, Object>> result = new java.util.ArrayList<>();
        for (java.util.Map.Entry<String, String> entry : com.example.librarysystem.utils.MajorCodeUtil.getCollegeCodeMap().entrySet()) {
            java.util.Map<String, Object> item = new java.util.LinkedHashMap<>();
            item.put("college", entry.getKey());
            item.put("code", entry.getValue());
            java.util.List<String> majors = new java.util.ArrayList<>();
            for (String key : com.example.librarysystem.utils.MajorCodeUtil.getCollegeMajorCodeMap().keySet()) {
                if (key.startsWith(entry.getKey() + ",")) {
                    String major = key.substring(entry.getKey().length() + 1);
                    if (!majors.contains(major)) majors.add(major);
                }
            }
            item.put("majors", majors);
            result.add(item);
        }
        return Result.success(result);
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
            // —— 1. 规范化字段 ——
            if (reader.getIdentityType() == null || reader.getIdentityType().trim().isEmpty()) reader.setIdentityType("学生");
            boolean isTeacher = com.example.librarysystem.utils.MajorCodeUtil.isTeacher(reader.getIdentityType());

            if (!isTeacher) {
                if (reader.getClassName() == null || reader.getClassName().trim().isEmpty()) reader.setClassName("1");
                String fullClassName = com.example.librarysystem.utils.MajorCodeUtil.buildClassName(reader.getMajor(), reader.getClassName());
                if (!fullClassName.isEmpty()) {
                    reader.setClassName(fullClassName);
                }
            } else {
                reader.setClassName("");
            }

            // —— 2. 自动生成学号 ——
            if (isTeacher) {
                String teacherNo = "T" + String.format("%03d", System.currentTimeMillis() % 1000);
                int guard = 0;
                while (readerService.countByReaderNo(teacherNo) > 0 && guard < 99) {
                    teacherNo = "T" + String.format("%03d", (System.currentTimeMillis() + guard) % 1000);
                    guard++;
                }
                reader.setReaderNo(teacherNo);
            } else {
                int year;
                if (reader.getRegisterYear() != null && reader.getRegisterYear() >= 2000 && reader.getRegisterYear() <= 2100) {
                    year = reader.getRegisterYear();
                } else {
                    year = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR);
                }
                int classNo = com.example.librarysystem.utils.MajorCodeUtil.parseClassNumber(reader.getClassName());
                if (classNo == 0) classNo = 1;
                String collegeCode = com.example.librarysystem.utils.MajorCodeUtil.getCollegeCode(reader.getCollege());
                String majorCode = com.example.librarysystem.utils.MajorCodeUtil.getMajorCode(reader.getCollege(), reader.getMajor());
                String classPrefix = String.format("%04d%02d%02d%02d", year,
                        Integer.parseInt(collegeCode), Integer.parseInt(majorCode), classNo);
                int existingInClass = readerService.countByClassPrefix(classPrefix);
                if (existingInClass >= com.example.librarysystem.utils.MajorCodeUtil.CLASS_CAPACITY) {
                    return Result.fail("该班级（" + year + "级 " + reader.getCollege() + " " + reader.getMajor() + " " + reader.getClassName()
                            + "）已满（最多" + com.example.librarysystem.utils.MajorCodeUtil.CLASS_CAPACITY + "人），请调整班级号");
                }
                int seqNo = existingInClass + 1;
                String generatedNo = com.example.librarysystem.utils.MajorCodeUtil.buildReaderNo(year, collegeCode, majorCode, classNo, seqNo);
                if (readerService.countByReaderNo(generatedNo) > 0) {
                    for (int s = seqNo + 1; s <= 99; s++) {
                        String tryNo = com.example.librarysystem.utils.MajorCodeUtil.buildReaderNo(year, collegeCode, majorCode, classNo, s);
                        if (readerService.countByReaderNo(tryNo) == 0) { generatedNo = tryNo; break; }
                    }
                }
                reader.setReaderNo(generatedNo);
            }

            // —— 3. 其他默认值 & 写入 ——
            reader.setStatus(1);
            // ✅ 默认密码 123456 用 MD5 加盐加密后再存
            reader.setPassword(PasswordUtil.hash("123456"));
            if (isTeacher) {
                reader.setCreateTime(new java.util.Date());
            } else {
                reader.setCreateTime(parseRegisterDate(reader.getReaderNo(), reader.getRegisterYear()));
            }
            dataService.addReader(reader);

            try {
                sqlExportUtil.appendReadersToSql(java.util.Arrays.asList(reader));
            } catch (Exception ex) {
                log.warn("同步读者到SQL文件失败：{}", ex.getMessage());
            }
            log.info("新增读者：{} ({})", reader.getReaderNo(), reader.getReaderName());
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

        // 空值回退为旧值（班级/身份/性别/学院/专业/手机号）
        if (reader.getClassName() == null || reader.getClassName().trim().isEmpty()) reader.setClassName(existing.getClassName());
        if (reader.getIdentityType() == null || reader.getIdentityType().trim().isEmpty()) reader.setIdentityType(existing.getIdentityType());
        if (reader.getGender() == null || reader.getGender().trim().isEmpty()) reader.setGender(existing.getGender());
        if (reader.getCollege() == null || reader.getCollege().trim().isEmpty()) reader.setCollege(existing.getCollege());
        if (reader.getMajor() == null || reader.getMajor().trim().isEmpty()) reader.setMajor(existing.getMajor());
        if (reader.getPhone() == null || reader.getPhone().trim().isEmpty()) reader.setPhone(existing.getPhone());

        // 学号不可修改，强制沿用原值
        reader.setReaderNo(existing.getReaderNo());

        dataService.updateReader(reader);
        log.info("修改读者：{}", reader.getReaderNo());
        return Result.success(reader);
    }

    @DeleteMapping("/delete/{id}")
    @ResponseBody
    public Result deleteReader(@PathVariable Integer id) {
        try {
            Reader reader = dataService.getReaderById(id);
            if (reader == null) {
                return Result.fail("读者不存在");
            }
            Result result = dataService.getReaderService().delete(id);
            if (result.getCode() != 200) {
                return result;
            }
            if (reader.getReaderNo() != null) {
                try {
                    sqlExportUtil.removeFromDataSql("reader_data.sql", "'" + reader.getReaderNo() + "'");
                } catch (Exception ex) {
                    log.warn("同步删除到SQL文件失败：{}", ex.getMessage());
                }
            }
            log.info("删除读者：{}", id);
            return Result.success("删除成功");
        } catch (Exception e) {
            String message = e.getMessage();
            if (message != null && (message.contains("foreign key constraint")
                    || message.contains("外键约束")
                    || message.contains("FOREIGN KEY"))) {
                String errorMsg = "删除失败：该读者存在借阅记录，无法删除";
                log.error(errorMsg + "，readerId={}", id, e);
                return Result.fail(errorMsg);
            }
            log.error("删除读者失败：", e);
            return Result.fail("删除失败：" + e.getMessage());
        }
    }

    @PutMapping("/resetPassword/{id}")
    @ResponseBody
    public Result resetPassword(@PathVariable Integer id) {
        Reader reader = dataService.getReaderById(id);
        if (reader == null) {
            return Result.fail("读者不存在");
        }
        // ✅ 重置为 123456 的 MD5 加盐加密值
        reader.setPassword(PasswordUtil.hash("123456"));
        dataService.updateReader(reader);
        log.info("重置密码：{}", reader.getReaderNo());
        return Result.success("密码已重置为123456");
    }

    // ========== 读者端功能 ==========

    @GetMapping("/books")
    public String booksPage(@RequestParam(required = false) String token,
                            @RequestHeader(value = "Authorization", required = false) String authHeader,
                            HttpSession session, Model model) {
        Reader reader = getCurrentReader(TokenManager.extractToken(authHeader, null, token));
        if (reader == null) reader = (Reader) session.getAttribute("reader");
        if (reader == null) {
            return "redirect:/login";
        }
        model.addAttribute("reader", reader);
        model.addAttribute("token", TokenManager.extractToken(authHeader, null, token));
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
    public String myBorrowsPage(@RequestParam(required = false) String token,
                                @RequestHeader(value = "Authorization", required = false) String authHeader,
                                HttpSession session, Model model) {
        Reader reader = getCurrentReader(TokenManager.extractToken(authHeader, null, token));
        if (reader == null) reader = (Reader) session.getAttribute("reader");
        if (reader == null) {
            return "redirect:/login";
        }
        model.addAttribute("reader", reader);
        model.addAttribute("token", TokenManager.extractToken(authHeader, null, token));
        return "reader/my-borrows";
    }

    @GetMapping("/my-borrows/list")
    @ResponseBody
    public Result getMyBorrows(@RequestParam(required = false) String token,
                               @RequestHeader(value = "Authorization", required = false) String authHeader,
                               HttpSession session) {
        Reader reader = getCurrentReader(TokenManager.extractToken(authHeader, null, token));
        if (reader == null) reader = (Reader) session.getAttribute("reader");
        if (reader == null) {
            return Result.fail("请先登录");
        }
        List<BorrowRecord> myRecords = dataService.getBorrowRecordsByReaderNo(reader.getReaderNo());
        return Result.success(myRecords);
    }

    // ========== 个人信息管理 ==========

    @GetMapping("/profile")
    public String profilePage(@RequestParam(required = false) String token,
                              @RequestHeader(value = "Authorization", required = false) String authHeader,
                              HttpSession session, Model model) {
        Reader reader = getCurrentReader(TokenManager.extractToken(authHeader, null, token));
        if (reader == null) reader = (Reader) session.getAttribute("reader");
        if (reader == null) {
            return "redirect:/login";
        }
        model.addAttribute("reader", reader);
        model.addAttribute("token", TokenManager.extractToken(authHeader, null, token));
        return "reader/profile";
    }

    @GetMapping("/profile/info")
    @ResponseBody
    public Result getProfileInfo(@RequestParam(required = false) String token,
                                 @RequestHeader(value = "Authorization", required = false) String authHeader,
                                 HttpSession session) {
        Reader reader = getCurrentReader(TokenManager.extractToken(authHeader, null, token));
        if (reader == null) reader = (Reader) session.getAttribute("reader");
        if (reader == null) {
            return Result.fail("请先登录");
        }
        reader.setPassword(null);
        return Result.success(reader);
    }

    @PutMapping("/profile/update")
    @ResponseBody
    public Result updateProfile(@RequestBody Reader updatedReader,
                                @RequestParam(required = false) String token,
                                @RequestHeader(value = "Authorization", required = false) String authHeader,
                                HttpSession session) {
        Reader tokenReader = getCurrentReader(TokenManager.extractToken(authHeader, null, token));
        Reader sessionReader = (tokenReader != null) ? tokenReader : (Reader) session.getAttribute("reader");
        if (sessionReader == null) {
            return Result.fail("请先登录");
        }

        // 从数据库重新获取完整信息（包含密码）
        Reader realReader = dataService.getReaderById(sessionReader.getReaderId());
        if (realReader == null) {
            return Result.fail("用户不存在");
        }

        // 只修改手机号（保留密码和其他所有字段）
        if (updatedReader.getPhone() != null && !updatedReader.getPhone().isEmpty()) {
            realReader.setPhone(updatedReader.getPhone());
        }

        dataService.updateReader(realReader);

        log.info("读者{}修改了个人信息", realReader.getReaderNo());
        return Result.success("修改成功");
    }

    @PutMapping("/profile/change-password")
    @ResponseBody
    public Result changePassword(@RequestParam String oldPassword,
                                 @RequestParam String newPassword,
                                 @RequestParam(required = false) String token,
                                 @RequestHeader(value = "Authorization", required = false) String authHeader,
                                 HttpSession session) {
        Reader tokenReader = getCurrentReader(TokenManager.extractToken(authHeader, null, token));
        Reader sessionReader = (tokenReader != null) ? tokenReader : (Reader) session.getAttribute("reader");
        if (sessionReader == null) {
            return Result.fail("请先登录");
        }

        Reader realReader = dataService.getReaderById(sessionReader.getReaderId());
        if (realReader == null) {
            return Result.fail("用户不存在");
        }

        // 支持两种方式验证旧密码：明文（老数据） 和 hash（新数据）
        boolean oldPwdOk = PasswordUtil.verify(oldPassword, realReader.getPassword())
                || realReader.getPassword().equals(oldPassword);
        if (!oldPwdOk) {
            return Result.fail("原密码错误");
        }

        if (newPassword == null || newPassword.length() < 6) {
            return Result.fail("新密码长度不能少于6位");
        }

        // 新密码加密后存储
        realReader.setPassword(PasswordUtil.hash(newPassword));
        dataService.updateReader(realReader);

        log.info("读者{}修改了密码", realReader.getReaderNo());
        return Result.success("密码修改成功");
    }

    // ========== 图书详情 ==========

    @GetMapping("/book/{id}")
    public String bookDetailPage(@PathVariable Long id,
                                @RequestParam(required = false) String token,
                                @RequestHeader(value = "Authorization", required = false) String authHeader,
                                HttpSession session, Model model) {
        Reader reader = getCurrentReader(TokenManager.extractToken(authHeader, null, token));
        if (reader == null) reader = (Reader) session.getAttribute("reader");
        if (reader == null) {
            return "redirect:/login";
        }
        Book book = dataService.getBookById(id);
        if (book == null) {
            return "redirect:/reader/books";
        }
        model.addAttribute("reader", reader);
        model.addAttribute("book", book);
        model.addAttribute("token", TokenManager.extractToken(authHeader, null, token));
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
        List<Reader> readers = dataService.getAllReaders();
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("读者列表");

        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);
        headerStyle.setBorderBottom(BorderStyle.THIN);
        headerStyle.setBorderTop(BorderStyle.THIN);
        headerStyle.setBorderLeft(BorderStyle.THIN);
        headerStyle.setBorderRight(BorderStyle.THIN);

        // 新表头：加入 班级、身份
        String[] columns = {"序号", "账号", "姓名", "性别", "学院", "专业", "班级", "身份", "手机号", "状态", "注册时间"};
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < columns.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(columns[i]);
            cell.setCellStyle(headerStyle);
            sheet.setColumnWidth(i, 4000);
        }

        int rowNum = 1;
        for (Reader reader : readers) {
            Row row = sheet.createRow(rowNum);
            row.createCell(0).setCellValue(rowNum);
            row.createCell(1).setCellValue(reader.getReaderNo() != null ? reader.getReaderNo() : "");
            row.createCell(2).setCellValue(reader.getReaderName() != null ? reader.getReaderName() : "");
            row.createCell(3).setCellValue(reader.getGender() != null ? reader.getGender() : "");
            row.createCell(4).setCellValue(reader.getCollege() != null ? reader.getCollege() : "");
            row.createCell(5).setCellValue(reader.getMajor() != null ? reader.getMajor() : "");
            row.createCell(6).setCellValue(reader.getClassName() != null ? reader.getClassName() : "");
            row.createCell(7).setCellValue(reader.getIdentityType() != null ? reader.getIdentityType() : "");
            row.createCell(8).setCellValue(reader.getPhone() != null ? reader.getPhone() : "");
            row.createCell(9).setCellValue(reader.getStatus() != null && reader.getStatus() == 1 ? "启用" : "禁用");
            String createTimeStr = "";
            if (reader.getCreateTime() != null) {
                java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
                createTimeStr = sdf.format(reader.getCreateTime());
            }
            row.createCell(10).setCellValue(createTimeStr);
            rowNum++;
        }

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
            List<Reader> allExisting = dataService.getAllReaders();
            java.util.Set<String> existingNos = new java.util.HashSet<>();
            for (Reader r : allExisting) {
                if (r.getReaderNo() != null) existingNos.add(r.getReaderNo());
            }

            // ===== 1. 表头自动识别（按关键字匹配，不依赖列顺序）=====
            String[] noKeys = {"账号", "学号", "reader_no", "readerNo", "编号", "工号"};
            String[] nameKeys = {"姓名", "名字", "reader_name", "readerName"};
            String[] genderKeys = {"性别", "gender"};
            String[] collegeKeys = {"学院", "学校", "college"};
            String[] majorKeys = {"专业", "major"};
            String[] classKeys = {"班级", "class_name", "className", "class"};
            String[] identityKeys = {"身份", "类型", "identity_type", "identityType", "身份类型"};
            String[] phoneKeys = {"手机号", "电话", "手机", "phone", "联系方式"};
            String[] statusKeys = {"状态", "是否启用", "status"};

            Row headerRow = sheet.getRow(0);
            int colNo = -1, colName = -1, colGender = -1, colCollege = -1,
                colMajor = -1, colClass = -1, colIdentity = -1, colPhone = -1, colStatus = -1;

            if (headerRow != null) {
                int lastCol = headerRow.getLastCellNum();
                for (int c = 0; c < lastCol; c++) {
                    String header = getCellStringValue(headerRow.getCell(c));
                    if (header == null || header.isEmpty()) continue;
                    String h = header.toLowerCase();
                    if (colNo < 0 && matchAny(h, noKeys)) colNo = c;
                    else if (colName < 0 && matchAny(h, nameKeys)) colName = c;
                    else if (colGender < 0 && matchAny(h, genderKeys)) colGender = c;
                    else if (colCollege < 0 && matchAny(h, collegeKeys)) colCollege = c;
                    else if (colMajor < 0 && matchAny(h, majorKeys)) colMajor = c;
                    else if (colClass < 0 && matchAny(h, classKeys)) colClass = c;
                    else if (colIdentity < 0 && matchAny(h, identityKeys)) colIdentity = c;
                    else if (colPhone < 0 && matchAny(h, phoneKeys)) colPhone = c;
                    else if (colStatus < 0 && matchAny(h, statusKeys)) colStatus = c;
                }
            }
            log.info("读者导入：表头识别结果 账号={} 姓名={} 性别={} 学院={} 专业={} 班级={} 身份={} 手机={} 状态={}",
                    colNo, colName, colGender, colCollege, colMajor, colClass, colIdentity, colPhone, colStatus);

            // ===== 2. 读取 Excel 行，收集待导入读者 =====
            //   维护一个"同班级已分配人数"的计数器，用于自动生成12位学号时的班内序号
            java.util.Map<String, Integer> classSeqCounter = new java.util.HashMap<>();
            //   用于本批次去重
            java.util.Set<String> batchNoSet = new java.util.HashSet<>();

            List<Reader> readers = new ArrayList<>();
            int skippedCount = 0;
            int classFullCount = 0;

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                // 读取姓名（必填）
                String name = colName >= 0 ? getCellStringValue(row.getCell(colName)) : "";
                if (name == null || name.trim().isEmpty()) continue;

                // 读取学号（可能为空，需要自动生成）
                String rawNo = colNo >= 0 ? getCellStringValue(row.getCell(colNo)) : "";
                // 读取其他字段
                String gender = colGender >= 0 ? getCellStringValue(row.getCell(colGender)) : "";
                String college = colCollege >= 0 ? getCellStringValue(row.getCell(colCollege)) : "";
                String major = colMajor >= 0 ? getCellStringValue(row.getCell(colMajor)) : "";
                String className = colClass >= 0 ? getCellStringValue(row.getCell(colClass)) : "";
                String identity = colIdentity >= 0 ? getCellStringValue(row.getCell(colIdentity)) : "";
                String phone = colPhone >= 0 ? getCellStringValue(row.getCell(colPhone)) : "";
                String statusStr = colStatus >= 0 ? getCellStringValue(row.getCell(colStatus)) : "";

                // 规范化班级/身份默认值
                if (className == null || className.trim().isEmpty()) className = "1班";
                if (identity == null || identity.trim().isEmpty()) identity = "学生";
                boolean isTeacher = com.example.librarysystem.utils.MajorCodeUtil.isTeacher(identity);

                // ====== 处理学号：12位规则 ======
                String finalNo = null;
                String trimmedNo = rawNo == null ? "" : rawNo.trim();

                // 教师身份直接用原始值（T开头），不进入12位规则校验
                if (isTeacher && trimmedNo != null && !trimmedNo.isEmpty()) {
                    if (existingNos.contains(trimmedNo) || batchNoSet.contains(trimmedNo)) {
                        skippedCount++;
                        continue;
                    }
                    finalNo = trimmedNo;
                } else if (isTeacher) {
                    // 教师且学号为空，自动分配一个教师号
                    String tNo = "T" + String.format("%03d", (900 + batchNoSet.size() % 100));
                    int guard = 0;
                    while ((existingNos.contains(tNo) || batchNoSet.contains(tNo)) && guard < 99) {
                        tNo = "T" + String.format("%03d", (900 + batchNoSet.size() + guard) % 1000);
                        guard++;
                    }
                    finalNo = tNo;
                } else if (com.example.librarysystem.utils.MajorCodeUtil.isValidReaderNo(trimmedNo)) {
                    // Excel已填12位：检查重复与班级上限
                    if (existingNos.contains(trimmedNo) || batchNoSet.contains(trimmedNo)) {
                        skippedCount++;
                        continue;
                    }
                    String prefix = com.example.librarysystem.utils.MajorCodeUtil.getClassPrefix(trimmedNo);
                    int alreadyInClass = readerService.countByClassPrefix(prefix)
                            + classSeqCounter.getOrDefault(prefix, 0);
                    if (alreadyInClass >= com.example.librarysystem.utils.MajorCodeUtil.CLASS_CAPACITY) {
                        classFullCount++;
                        continue;
                    }
                    finalNo = trimmedNo;
                    classSeqCounter.put(prefix, classSeqCounter.getOrDefault(prefix, 0) + 1);
                } else {
                    // Excel未填或不是12位：按"年份+学院+专业+班级"自动生成12位学号
                    int year = com.example.librarysystem.utils.MajorCodeUtil.parseYearFromReaderNo(trimmedNo);
                    if (year < 2000 || year > 2100) {
                        year = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR);
                    }
                    String collegeCode = com.example.librarysystem.utils.MajorCodeUtil.getCollegeCode(college);
                    String majorCode = com.example.librarysystem.utils.MajorCodeUtil.getMajorCode(college, major);
                    int classNo = com.example.librarysystem.utils.MajorCodeUtil.parseClassNumber(className);
                    if (classNo == 0) classNo = 1;

                    String classPrefix = String.format("%04d%02d%02d%02d", year,
                            Integer.parseInt(collegeCode), Integer.parseInt(majorCode), classNo);
                    int existingInClass = readerService.countByClassPrefix(classPrefix)
                            + classSeqCounter.getOrDefault(classPrefix, 0);
                    if (existingInClass >= com.example.librarysystem.utils.MajorCodeUtil.CLASS_CAPACITY) {
                        classFullCount++;
                        continue;
                    }
                    int seqNo = existingInClass + 1;
                    String generated = com.example.librarysystem.utils.MajorCodeUtil.buildReaderNo(year, collegeCode, majorCode, classNo, seqNo);
                    int guard = 0;
                    while ((existingNos.contains(generated) || batchNoSet.contains(generated)) && guard < 99) {
                        seqNo++;
                        if (seqNo > 99) break;
                        generated = com.example.librarysystem.utils.MajorCodeUtil.buildReaderNo(year, collegeCode, majorCode, classNo, seqNo);
                        guard++;
                    }
                    if (existingNos.contains(generated) || batchNoSet.contains(generated)) {
                        skippedCount++;
                        continue;
                    }
                    finalNo = generated;
                    classSeqCounter.put(classPrefix, classSeqCounter.getOrDefault(classPrefix, 0) + 1);
                }

                batchNoSet.add(finalNo);

                // ====== 构建读者对象 ======
                Reader reader = new Reader();
                reader.setReaderNo(finalNo);
                reader.setReaderName(name.trim());
                reader.setGender(gender != null && !gender.isEmpty() ? gender : "男");
                reader.setCollege(college != null && !college.isEmpty() ? college : "未知学院");
                reader.setMajor(major != null && !major.isEmpty() ? major : "未知专业");
                reader.setClassName(className.trim());
                reader.setIdentityType(identity.trim());

                // 手机号兜底查找
                if (phone == null || phone.isEmpty()) {
                    for (int c = Math.max(colNo, colName) + 1; c < row.getLastCellNum(); c++) {
                        String v = getCellStringValue(row.getCell(c));
                        if (v != null && v.matches("1\\d{10}")) { phone = v; break; }
                    }
                }
                reader.setPhone(phone);

                if (statusStr != null && (statusStr.contains("禁用") || statusStr.contains("0")
                        || statusStr.toLowerCase().contains("disable"))) {
                    reader.setStatus(0);
                } else {
                    reader.setStatus(1);
                }reader.setStatus(1);
                // ✅ Excel导入时，密码用 MD5 加盐加密后存储
                reader.setPassword(PasswordUtil.hash("123456"));
                reader.setCreateTime(parseRegisterDate(finalNo, null));
                readers.add(reader);
            }

            if (readers.isEmpty()) {
                String msg;
                if (skippedCount > 0 && classFullCount > 0) {
                    msg = "导入失败：跳过 " + skippedCount + " 条重复数据，另有 " + classFullCount + " 条因班级已满（30人上限）被跳过";
                } else if (classFullCount > 0) {
                    msg = "导入失败：共 " + classFullCount + " 条因班级已满（30人上限）被跳过";
                } else if (skippedCount > 0) {
                    msg = "文件中所有读者账号都已存在（跳过 " + skippedCount + " 条重复数据）";
                } else {
                    msg = "文件中没有可导入的读者数据";
                }
                return Result.fail(msg);
            }

            // ===== 3. 按学号排序，同年份同前缀的读者连续插入 =====
            readers.sort(Comparator.comparing(Reader::getReaderNo));

            // ===== 4. 分批批量插入 =====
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

            // 同步到本地 SQL 脚本
            try {
                sqlExportUtil.appendReadersToSql(readers);
            } catch (Exception ex) {
                log.warn("同步读者到SQL文件失败：{}", ex.getMessage());
            }

            log.info("批量导入读者：成功 {} 条，跳过重复 {} 条，班级已满跳过 {} 条", count, skippedCount, classFullCount);
            StringBuilder msg = new StringBuilder("成功导入 ").append(count).append(" 位读者");
            if (skippedCount > 0) msg.append("，跳过 ").append(skippedCount).append(" 条重复");
            if (classFullCount > 0) msg.append("，").append(classFullCount).append(" 条因班级已满（30人）跳过");
            return Result.success(msg.toString());
        } catch (Exception e) {
            log.error("导入读者失败", e);
            return Result.fail("导入失败：" + e.getMessage());
        }
    }

    // 辅助：判断字符串是否包含任一关键字
    private boolean matchAny(String text, String[] keywords) {
        if (text == null) return false;
        for (String k : keywords) {
            if (text.contains(k.toLowerCase())) return true;
        }
        return false;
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

    private java.util.Date parseRegisterDate(String readerNo, Integer registerYear) {
        if (registerYear != null && registerYear >= 2000 && registerYear <= 2100) {
            java.util.Calendar cal = java.util.Calendar.getInstance();
            cal.set(registerYear, 8, 1, 0, 0, 0);
            cal.set(java.util.Calendar.MILLISECOND, 0);
            return cal.getTime();
        }
        if (readerNo != null && readerNo.length() >= 4) {
            try {
                int year = Integer.parseInt(readerNo.substring(0, 4));
                if (year >= 2000 && year <= 2100) {
                    java.util.Calendar cal = java.util.Calendar.getInstance();
                    cal.set(year, 8, 1, 0, 0, 0);
                    cal.set(java.util.Calendar.MILLISECOND, 0);
                    return cal.getTime();
                }
            } catch (NumberFormatException ignored) {}
        }
        return new java.util.Date();
    }
}