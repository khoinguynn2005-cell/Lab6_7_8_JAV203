package com.poly.lab6.controller;

import com.poly.lab6.dto.SessionUser;
import com.poly.lab6.interceptor.AuthInterceptor;
import com.poly.lab6.service.AccountService;
import com.poly.lab6.service.ServiceException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;

@Controller
public class AuthController {

    @Autowired
    AccountService accountService;

    @GetMapping("/auth/login")
    public String loginForm(Model model, @RequestParam(required = false) String logout) {
        if (logout != null) {
            model.addAttribute("message", "Bạn đã đăng xuất");
        }
        return "auth/login";
    }

    @PostMapping("/auth/login")
    public String login(@RequestParam(defaultValue = "") String username,
                        @RequestParam(defaultValue = "") String password,
                        HttpServletRequest request, Model model) {
        try {
            SessionUser user = accountService.login(username, password);

            HttpSession session = request.getSession();
            String target = (String) session.getAttribute(AuthInterceptor.SECURE_URI);
            request.changeSessionId(); // doi ma phien sau khi dang nhap de chong chiem phien
            session.setAttribute(AuthInterceptor.SESSION_USER, user);
            session.removeAttribute(AuthInterceptor.SECURE_URI);

            return "redirect:" + (isSafe(target) ? target : defaultPage(user));
        } catch (ServiceException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("username", username);
            return "auth/login";
        }
    }

    @GetMapping("/auth/logout")
    public String logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return "redirect:/auth/login?logout";
    }

    // Da dang nhap nhung khong du quyen
    @GetMapping("/auth/access-denied")
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String accessDenied() {
        return "auth/access-denied";
    }

    // Chi chuyen den duong dan noi bo trong ung dung, khong chuyen ra trang ngoai
    private boolean isSafe(String target) {
        return target != null && target.startsWith("/") && !target.startsWith("//")
                && !target.contains("\\") && !target.startsWith("/auth/");
    }

    private String defaultPage(SessionUser user) {
        if (user.isAdmin()) {
            return "/admin/index";
        }
        return user.isStaff() ? "/workshop/manage/index" : "/workshop/index";
    }
}
