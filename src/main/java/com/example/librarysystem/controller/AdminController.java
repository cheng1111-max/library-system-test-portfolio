package com.example.librarysystem.controller;

import com.example.librarysystem.utils.Result;
import com.example.librarysystem.utils.TokenManager;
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
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
@Slf4j
public class AdminController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private DataService dataService;

    @Autowired
    private TokenManager tokenManager;

    /**
     * 从请求中解析 token，再获取当前管理员信息
     * 优先 token，其次 session，都没有返回 null
     */
    private Admin getCurrentAdmin(String token) {
        if (token != null && !token.isEmpty()) {
            Object obj = tokenManager.getAdminUser(token);
            if (obj instanceof Admin) return (Admin) obj;
        }
        return null;
    }

    @PostMapping("/login")
    @ResponseBody
    public Result<?> login(@RequestParam String adminAccount,
                           @RequestParam String password,
                           HttpSession session) {
        log.info("管理员登录请求：{}", adminAccount);
        Admin admin = adminService.login(adminAccount, password);
        if (admin != null) {
            // 生成独立的管理员 token（和读者 token 不一样）
            String token = tokenManager.createAdminToken(admin);
            session.setAttribute("admin", admin);
            Map<String, Object> data = new HashMap<>();
            data.put("token", token);
            data.put("admin", admin);
            return Result.success(data);
        } else {
            return Result.fail("账号或密码错误");
        }
    }

    @GetMapping("/index")
    public String index(@RequestParam(required = false) String token,
                        @RequestHeader(value = "Authorization", required = false) String authHeader,
                        HttpSession session, Model model) {
        String t = TokenManager.extractToken(authHeader, null, token);
        Admin admin = getCurrentAdmin(t);
        if (admin == null) admin = (Admin) session.getAttribute("admin");

        if (admin == null) {
            return "redirect:/login";
        }
        model.addAttribute("admin", admin);
        model.addAttribute("token", t);

        Map<String, Object> stats = getDashboardStats();
        model.addAttribute("stats", stats);

        return "admin/index";
    }

    @GetMapping("/logout")
    public String logout(@RequestParam(required = false) String token,
                         @RequestHeader(value = "Authorization", required = false) String authHeader,
                         HttpSession session) {
        String t = TokenManager.extractToken(authHeader, null, token);
        if (t != null) tokenManager.removeToken(t);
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

        // 3. 逾期未还数量
        long overdueCount = allRecords.stream()
                .filter(r -> "借出中".equals(r.getStatus())
                        && r.getDueTime() != null
                        && r.getDueTime().before(new Date()))
                .count();
        stats.put("overdueCount", overdueCount);

        // 4. 当前借出数量
        long borrowedCount = allRecords.stream()
                .filter(r -> "借出中".equals(r.getStatus()))
                .count();
        stats.put("borrowedCount", borrowedCount);

        // 5. 读者总数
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

        // 7. 借阅排行榜（前5名）
        List<Map<String, Object>> borrowRanking = getBorrowRanking();
        stats.put("borrowRanking", borrowRanking);

        return stats;
    }

    // 获取借阅排行榜（前5名）
    private List<Map<String, Object>> getBorrowRanking() {
        List<BorrowRecord> allRecords = dataService.getAllBorrowRecords();

        Map<Integer, Integer> bookBorrowCount = new HashMap<>();
        for (BorrowRecord record : allRecords) {
            int bookId = record.getBookId();
            bookBorrowCount.put(bookId, bookBorrowCount.getOrDefault(bookId, 0) + 1);
        }

        List<Book> allBooks = dataService.getAllBooks();
        Map<Integer, Book> bookMap = allBooks.stream()
                .collect(Collectors.toMap(Book::getBookId, b -> b, (a, b) -> a));

        List<Map<String, Object>> ranking = new ArrayList<>();
        for (Map.Entry<Integer, Integer> entry : bookBorrowCount.entrySet()) {
            Book book = bookMap.get(entry.getKey());
            if (book != null) {
                Map<String, Object> item = new HashMap<>();
                item.put("bookId", book.getBookId());
                item.put("bookName", book.getBookName());
                item.put("author", book.getAuthor());
                item.put("borrowCount", entry.getValue());
                ranking.add(item);
            }
        }

        ranking.sort((a, b) -> (int) b.get("borrowCount") - (int) a.get("borrowCount"));
        return ranking.size() > 5 ? ranking.subList(0, 5) : ranking;
    }

    @GetMapping("/stats")
    @ResponseBody
    public Result<?> getStats() {
        return Result.success(getDashboardStats());
    }
}
