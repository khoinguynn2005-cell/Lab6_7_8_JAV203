package com.poly.lab6.service.impl;

import com.poly.lab6.service.MailService;
import com.poly.lab6.service.ServiceException;
import jakarta.mail.internet.AddressException;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.util.HtmlUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

@Slf4j
@Service("mailService")
public class MailServiceImpl implements MailService {

    private static final String DEFAULT_SENDER = "noreply@workshop.local";

    @Autowired
    JavaMailSender mailSender;

    // Tai khoan gui (lay tu bien moi truong MAIL_USERNAME qua application.properties)
    @Value("${spring.mail.username:}")
    String username;

    @Value("${app.mail.queue-capacity:100}")
    int capacity;

    @Value("${app.mail.max-attempts:3}")
    int maxAttempts;

    // Hang doi an toan khi nhieu luong cung truy cap: request dua vao, tac vu nen lay ra
    private final Queue<Mail> queue = new ConcurrentLinkedQueue<>();

    // ===== Gui ngay =====
    @Override
    public void send(Mail mail) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            // Nguoi gui
            String from = username == null || username.isBlank() ? DEFAULT_SENDER : username;
            helper.setFrom(new InternetAddress(from, "Trung tâm Workshop", "UTF-8"));

            // Nguoi nhan
            helper.setTo(split(mail.getTo()));
            if (notBlank(mail.getCc())) {
                helper.setCc(split(mail.getCc()));
            }
            if (notBlank(mail.getBcc())) {
                helper.setBcc(split(mail.getBcc()));
            }

            // Tieu de va noi dung (HTML)
            helper.setSubject(mail.getSubject());
            helper.setText(mail.getBody(), true);

            mailSender.send(message);
        } catch (Exception e) {
            throw new IllegalStateException("Không gửi được email tới " + mail.getTo() + ": " + e.getMessage(), e);
        }
    }

    // ===== Dua vao hang doi =====
    @Override
    public void push(Mail mail) {
        validate(mail);
        if (queue.size() >= capacity) {
            throw new ServiceException("Hàng đợi email đang đầy, vui lòng thử lại sau");
        }
        queue.offer(mail);
        log.info("Da dua email vao hang doi (toi: {}, dang cho: {})", mail.getTo(), queue.size());
    }

    @Override
    public void pushRegistrationConfirmation(String to, String studentName, String workshopTitle,
                                             LocalDate startDate, boolean paid) {
        // Ten sinh vien va tieu de la du lieu nguoi dung nhap, phai ma hoa HTML truoc khi dua vao email
        String name = HtmlUtils.htmlEscape(studentName == null ? "" : studentName);
        String title = HtmlUtils.htmlEscape(workshopTitle == null ? "" : workshopTitle);
        String date = startDate == null ? "" : startDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        String status = paid ? "Đã thanh toán" : "Chưa thanh toán";

        String body = "<div style=\"font-family:Arial,sans-serif;font-size:14px\">"
                + "<h3>Xác nhận đăng ký workshop</h3>"
                + "<p>Xin chào <b>" + name + "</b>,</p>"
                + "<p>Bạn đã đăng ký thành công workshop sau:</p>"
                + "<table cellpadding=\"6\" border=\"1\" style=\"border-collapse:collapse\">"
                + "<tr><td>Workshop</td><td><b>" + title + "</b></td></tr>"
                + "<tr><td>Ngày tổ chức</td><td>" + date + "</td></tr>"
                + "<tr><td>Thanh toán</td><td>" + status + "</td></tr>"
                + "</table>"
                + "<p>Cảm ơn bạn đã tham gia.</p>"
                + "</div>";

        push(Mail.builder()
                .to(to)
                .subject("Xác nhận đăng ký workshop: " + workshopTitle)
                .body(body)
                .build());
    }

    @Override
    public int pendingCount() {
        return queue.size();
    }

    // ===== Tac vu nen: 0,5 giay kiem tra hang doi mot lan =====
    @Scheduled(fixedDelay = 500)
    public void run() {
        int waiting = queue.size(); // chi xu ly so email co mat luc nay, email thu lai de lan sau
        for (int i = 0; i < waiting; i++) {
            Mail mail = queue.poll();
            if (mail == null) {
                return;
            }
            if (System.currentTimeMillis() < mail.getNotBefore()) {
                queue.offer(mail); // chua den gio thu lai
                continue;
            }
            try {
                send(mail);
                log.info("Da gui email toi {}", mail.getTo());
            } catch (Exception e) {
                mail.setAttempts(mail.getAttempts() + 1);
                if (mail.getAttempts() < maxAttempts) {
                    mail.setNotBefore(System.currentTimeMillis() + 2000L * mail.getAttempts());
                    queue.offer(mail);
                    log.warn("Gui email toi {} loi (lan {}/{}), se thu lai: {}",
                            mail.getTo(), mail.getAttempts(), maxAttempts, e.getMessage());
                } else {
                    log.error("Bo email toi {} sau {} lan gui loi: {}",
                            mail.getTo(), mail.getAttempts(), e.getMessage());
                }
            }
        }
    }

    // ===== Ham phu =====
    private void validate(Mail mail) {
        String to = mail.getTo();
        if (to == null || to.isBlank()) {
            throw new ServiceException("Hãy nhập email người nhận");
        }
        if (hasLineBreak(to) || hasLineBreak(mail.getSubject())) {
            throw new ServiceException("Email người nhận và tiêu đề không được xuống dòng");
        }
        try {
            new InternetAddress(to.trim(), true).validate();
        } catch (AddressException e) {
            throw new ServiceException("Email người nhận không hợp lệ");
        }
        if (mail.getSubject() == null || mail.getSubject().isBlank()) {
            throw new ServiceException("Hãy nhập tiêu đề email");
        }
        if (mail.getSubject().length() > 255) {
            throw new ServiceException("Tiêu đề email quá dài (tối đa 255 ký tự)");
        }
        if (mail.getBody() == null || mail.getBody().isBlank()) {
            throw new ServiceException("Hãy nhập nội dung email");
        }
        if (mail.getBody().length() > 20000) {
            throw new ServiceException("Nội dung email quá dài");
        }
    }

    private boolean hasLineBreak(String value) {
        return value != null && (value.indexOf('\r') >= 0 || value.indexOf('\n') >= 0);
    }

    private boolean notBlank(String value) {
        return value != null && !value.isBlank();
    }

    // Nhieu dia chi cach nhau bang dau phay hoac cham phay
    private String[] split(String addresses) {
        return addresses.trim().split("\\s*[,;]\\s*");
    }
}
