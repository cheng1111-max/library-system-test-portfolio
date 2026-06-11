package com.example.librarysystem.controller;

import com.example.librarysystem.utils.Result;
import com.example.librarysystem.entity.Admin;
import com.example.librarysystem.entity.Book;
import com.example.librarysystem.entity.BorrowRecord;
import com.example.librarysystem.service.AdminService;
import com.example.librarysystem.service.DataService;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@Controller
@RequestMapping("/admin")
@Slf4j
public class AdminController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private DataService dataService;

    @PostMapping("/login")
    @ResponseBody
    public Result<?> login(@RequestParam String adminAccount,
                           @RequestParam String password,
                           HttpSession session) {
        log.info("管理员登录请求：{}", adminAccount);
        Admin admin = adminService.login(adminAccount, password);
        if (admin != null) {
            session.setAttribute("admin", admin);
            return Result.success("登录成功");
        } else {
            return Result.fail("账号或密码错误");
        }
    }

    @GetMapping("/index")
    public String index(HttpSession session, Model model) {
        Admin admin = (Admin) session.getAttribute("admin");
        if (admin == null) {
            return "redirect:/login";
        }
        model.addAttribute("admin", admin);

        Map<String, Object> stats = getDashboardStats();
        model.addAttribute("stats", stats);

        return "admin/index";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.removeAttribute("admin");
        return "redirect:/login";
    }

    private Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();

        // 1. 馆藏总量
        List<Book> allBooks = dataService.getAllBooks();
        int totalStock = allBooks.stream()
                .mapToInt(b -> b.getAvailableStock() != null ? b.getAvailableStock() : 0)
                .sum();
        stats.put("totalStock", totalStock);

        // 2. 今日借阅数量
        List<BorrowRecord> allRecords = dataService.getAllBorrowRecords();
        Calendar todayStart = Calendar.getInstance();
        todayStart.set(Calendar.HOUR_OF_DAY, 0);
        todayStart.set(Calendar.MINUTE, 0);
        todayStart.set(Calendar.SECOND, 0);
        Date todayStartDate = todayStart.getTime();

        long todayBorrowCount = allRecords.stream()
                .filter(r -> r.getBorrowTime() != null && r.getBorrowTime().after(todayStartDate))
                .count();
        stats.put("todayBorrowCount", todayBorrowCount);

        // 3. 逾期未还数量（status 为 "借出中" 且超过应还日期）
        long overdueCount = allRecords.stream()
                .filter(r -> "借出中".equals(r.getStatus())   // ✅ 改为字符串比较
                        && r.getDueTime() != null
                        && r.getDueTime().before(new Date()))
                .count();
        stats.put("overdueCount", overdueCount);

        // 4. 当前借出数量（status 为 "借出中"）
        long borrowedCount = allRecords.stream()
                .filter(r -> "借出中".equals(r.getStatus()))   // ✅ 改为字符串比较
                .count();
        stats.put("borrowedCount", borrowedCount);

        // 5. 读者总数（status 为 1 表示启用，这里是 Integer）
        long readerCount = dataService.getAllReaders().stream()
                .filter(r -> r.getStatus() != null && r.getStatus() == 1)
                .count();
        stats.put("readerCount", readerCount);

        // 6. 图书种类数
        long categoryCount = allBooks.stream()
                .map(Book::getCategory)
                .filter(c -> c != null && !c.trim().isEmpty())
                .distinct()
                .count();
        stats.put("categoryCount", categoryCount);

        return stats;
    }

    @GetMapping("/stats")
    @ResponseBody
    public Result<?> getStats() {
        return Result.success(getDashboardStats());
    }
}