package com.poly.lab6.service;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

public interface MailService {

    // Noi dung mot email. from de trong thi dung tai khoan gui mac dinh.
    // attempts va notBefore chi de hang doi theo doi viec thu lai.
    @Data
    @Builder
    class Mail {
        private String from;
        private String to;
        private String cc;
        private String bcc;
        private String subject;
        private String body; // noi dung HTML
        private int attempts;
        private long notBefore;
    }

    // Gui ngay trong luong hien tai, cho den khi xong (cham, co the loi)
    void send(Mail mail);

    default void send(String to, String subject, String body) {
        this.send(Mail.builder().to(to).subject(subject).body(body).build());
    }

    // Dua vao hang doi, tac vu nen se gui sau (khong lam cham request)
    void push(Mail mail);

    default void push(String to, String subject, String body) {
        this.push(Mail.builder().to(to).subject(subject).body(body).build());
    }

    // Tao va dua email xac nhan dang ky workshop vao hang doi
    void pushRegistrationConfirmation(String to, String studentName, String workshopTitle,
                                      LocalDate startDate, boolean paid);

    // So email dang cho gui
    int pendingCount();
}
