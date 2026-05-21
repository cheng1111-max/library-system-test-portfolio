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
}