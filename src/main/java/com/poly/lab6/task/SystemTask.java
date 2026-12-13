package com.poly.lab6.task;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// Bai 1: tac vu chay nen, khong can nguoi dung gui request
@Slf4j
@Component
public class SystemTask {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    // Cho 5 giay SAU KHI lan truoc chay xong moi chay lan tiep theo; bat dau sau khi khoi dong 5 giay
    @Scheduled(fixedDelay = 5000, initialDelay = 5000)
    public void checkSystem() {
        log.info("[TASK fixedDelay] He thong dang chay - {}", LocalDateTime.now().format(TIME));
    }

    // Giay thu 0 cua moi phut (cron cua Spring co 6 truong: giay phut gio ngay thang thu)
    @Scheduled(cron = "0 */1 * * * *")
    public void checkEveryMinute() {
        log.info("[TASK cron] Tac vu chay moi phut - {}", LocalDateTime.now().format(TIME));
    }
}
