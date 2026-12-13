package com.poly.lab6.controller;

import com.poly.lab6.service.MailService;
import com.poly.lab6.service.ServiceException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.util.HtmlUtils;

@Controller
public class MailController {

    private static final int MAX_BODY = 2000;

    @Autowired
    MailService mailService;

    @GetMapping("/mail/index")
    public String index(Model model) {
        model.addAttribute("pending", mailService.pendingCount());
        return "mail/index";
    }

    // Khong gui ngay: dua vao hang doi de tac vu nen gui, nguoi dung khong phai cho
    @PostMapping("/mail/send")
    public String send(@RequestParam(defaultValue = "") String to,
                       @RequestParam(defaultValue = "") String subject,
                       @RequestParam(defaultValue = "") String body,
                       RedirectAttributes redirect) {
        try {
            if (body.length() > MAX_BODY) {
                throw new ServiceException("Nội dung quá dài (tối đa " + MAX_BODY + " ký tự)");
            }
            // Noi dung nguoi dung nhap la chu thuong: ma hoa HTML roi doi xuong dong thanh <br>
            String html = HtmlUtils.htmlEscape(body).replace("\r\n", "<br>").replace("\n", "<br>");
            mailService.push(to, subject, html);
            redirect.addFlashAttribute("message", "Email đã được đưa vào hàng đợi, hệ thống sẽ gửi ngay");
        } catch (ServiceException e) {
            redirect.addFlashAttribute("error", e.getMessage());
            redirect.addFlashAttribute("to", to);
            redirect.addFlashAttribute("subject", subject);
            redirect.addFlashAttribute("body", body);
        }
        return "redirect:/mail/index";
    }
}
