package com.example.librarysystem.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class IndexController {


    // 新增：根路径重定向到登录页
    @GetMapping("/")
    public String root() {
        return "redirect:/login";
    }
    // 登录页
    @GetMapping("/login")
    public String login() {
        return "login";
    }

    // 管理员首页
    /*@GetMapping("/admin/index")
    public String adminIndex() {
        return "admin/index";
    }*/

    // 读者首页
  /*  @GetMapping("/reader/index")
    public String readerIndex() {
        return "reader/index";
    }*/

    // 图书列表页（修改路径，避免和 BookController 的 /book/list 重复）
    @GetMapping("/index/book/list")
    public String bookList() {
        return "book/list";
    }
}