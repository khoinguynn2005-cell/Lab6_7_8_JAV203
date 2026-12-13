package com.poly.lab6.controller;

import com.poly.lab6.service.AccountService;
import com.poly.lab6.service.MailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminController {

    @Autowired
    AccountService accountService;

    @Autowired
    MailService mailService;

    // Chi tai khoan ADMIN vao duoc (AuthInterceptor chan cac role con lai)
    @GetMapping("/admin/index")
    public String index(Model model) {
        model.addAttribute("accounts", accountService.findAll());
        model.addAttribute("pendingMails", mailService.pendingCount());
        return "admin/index";
    }
}
