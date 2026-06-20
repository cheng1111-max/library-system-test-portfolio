package com.example.librarysystem.controller;

import com.example.librarysystem.utils.Result;
import com.example.librarysystem.entity.GlobalNotice;  // 改用 GlobalNotice
import com.example.librarysystem.service.DataService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;
import java.util.List;

@Controller
@Slf4j
public class NoticeController {

    @Autowired
    private DataService dataService;

    // ========== 管理员端 ==========

    @GetMapping("/admin/notices")
    public String adminNoticesPage() {
        return "admin/notices";
    }

    @GetMapping("/admin/notices/list")
    @ResponseBody
    public Result getNoticeList() {
        return Result.success(dataService.getAllNotices());
    }

    @PostMapping("/admin/notices/add")
    @ResponseBody
    public Result addNotice(@RequestBody GlobalNotice notice) {
        dataService.addNotice(notice);
        log.info("新增公告：{}", notice.getTitle());
        return Result.success(notice);
    }

    @PutMapping("/admin/notices/update")
    @ResponseBody
    public Result updateNotice(@RequestBody GlobalNotice notice) {
        GlobalNotice existing = dataService.getNoticeById(notice.getId());
        if (existing == null) {
            return Result.fail("公告不存在");
        }
        dataService.updateNotice(notice);
        log.info("修改公告：{}", notice.getTitle());
        return Result.success(notice);
    }

    @DeleteMapping("/admin/notices/delete/{id}")
    @ResponseBody
    public Result deleteNotice(@PathVariable Integer id) {
        dataService.deleteNotice(id);
        log.info("删除公告：{}", id);
        return Result.success("删除成功");
    }

    // ========== 读者端 ==========

    @GetMapping("/reader/notices")
    public String readerNoticesPage(HttpSession session, Model model) {
        model.addAttribute("reader", session.getAttribute("reader"));
        return "reader/notices";
    }

    @GetMapping("/reader/notices/list")
    @ResponseBody
    public Result getPublishedNotices() {
        return Result.success(dataService.getPublishedNotices());
    }

    @GetMapping("/reader/notice/{id}")
    public String noticeDetailPage(@PathVariable Integer id, HttpSession session, Model model) {
        model.addAttribute("reader", session.getAttribute("reader"));
        GlobalNotice notice = dataService.getNoticeById(id);
        model.addAttribute("notice", notice);
        return "reader/notice-detail";
    }

    // ========== 个人通知（来自 notice 表） ==========
    @GetMapping("/reader/my-notices")
    public String myNoticesPage(HttpSession session, Model model) {
        model.addAttribute("reader", session.getAttribute("reader"));
        return "reader/my-notices";
    }

    @GetMapping("/reader/my-notices/list")
    @ResponseBody
    public Result getMyNotices(HttpSession session) {
        com.example.librarysystem.entity.Reader reader = (com.example.librarysystem.entity.Reader) session.getAttribute("reader");
        if (reader == null) {
            return Result.fail("请先登录");
        }
        return Result.success(dataService.getNoticesByReaderNo(reader.getReaderNo()));
    }

    @PutMapping("/reader/my-notices/read/{id}")
    @ResponseBody
    public Result markAsRead(@PathVariable Integer id, HttpSession session) {
        com.example.librarysystem.entity.Reader reader = (com.example.librarysystem.entity.Reader) session.getAttribute("reader");
        if (reader == null) {
            return Result.fail("请先登录");
        }
        dataService.markNoticeAsRead(id);
        return Result.success("已标记为已读");
    }

    // ========== 首页借阅提醒（逾期+即将到期） ==========
    @GetMapping("/reader/borrow-summary")
    @ResponseBody
    public Result getBorrowSummary(HttpSession session) {
        com.example.librarysystem.entity.Reader reader = (com.example.librarysystem.entity.Reader) session.getAttribute("reader");
        if (reader == null) {
            return Result.fail("请先登录");
        }

        java.util.Map<String, Object> summary = new java.util.HashMap<>();
        java.util.List<com.example.librarysystem.entity.BorrowRecord> all =
            dataService.getBorrowRecordsByReaderNo(reader.getReaderNo());

        java.util.List<com.example.librarysystem.entity.BorrowRecord> overdueList = new java.util.ArrayList<>();
        java.util.List<com.example.librarysystem.entity.BorrowRecord> upcomingList = new java.util.ArrayList<>();
        java.util.List<com.example.librarysystem.entity.BorrowRecord> activeList = new java.util.ArrayList<>();

        long nowMs = System.currentTimeMillis();
        long oneDay = 24L * 60 * 60 * 1000;
        for (com.example.librarysystem.entity.BorrowRecord br : all) {
            if (br.getReturnTime() != null) continue;
            if (br.getDueTime() == null) continue;
            long daysLeft = (br.getDueTime().getTime() - nowMs) / oneDay;
            if (daysLeft < 0) {
                br.setOverdueDays((int) Math.abs(daysLeft));
                overdueList.add(br);
            } else if (daysLeft <= 7) {
                br.setOverdueDays((int) daysLeft);
                upcomingList.add(br);
            } else {
                br.setOverdueDays((int) daysLeft);
                activeList.add(br);
            }
        }

        summary.put("overdueList", overdueList);
        summary.put("upcomingList", upcomingList);
        summary.put("activeList", activeList);
        summary.put("overdueCount", overdueList.size());
        summary.put("upcomingCount", upcomingList.size());
        summary.put("activeCount", activeList.size());
        return Result.success(summary);
    }
}