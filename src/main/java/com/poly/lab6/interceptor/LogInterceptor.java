package com.poly.lab6.interceptor;

import com.poly.lab6.dto.SessionUser;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

// Bai 4: ghi log moi request
@Slf4j
@Component
public class LogInterceptor implements HandlerInterceptor {

    private static final String ATTR_START = LogInterceptor.class.getName() + ".start";
    private static final String ATTR_USER = LogInterceptor.class.getName() + ".user";
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    // Chay truoc controller: ghi lai gio bat dau va nguoi dung hien tai
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        request.setAttribute(ATTR_START, System.currentTimeMillis());
        request.setAttribute(ATTR_USER, currentUsername(request));
        return true;
    }

    // Chay sau khi trang da tra ve (ke ca khi AuthInterceptor chan request): ghi mot dong log day du
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        Long start = (Long) request.getAttribute(ATTR_START);
        if (start == null) {
            return;
        }
        long end = System.currentTimeMillis();

        String user = currentUsername(request);
        if (user == null) {
            user = (String) request.getAttribute(ATTR_USER); // vi du sau khi dang xuat
        }
        Object result = request.getAttribute(AuthInterceptor.ATTR_RESULT);

        String url = request.getRequestURI();
        if (request.getQueryString() != null) {
            url += "?" + request.getQueryString();
        }

        log.info("[REQUEST] {} {} | user={} | start={} | end={} | {} ms | {} | status={}",
                request.getMethod(), url, user == null ? "anonymous" : user,
                time(start), time(end), end - start,
                result == null ? AuthInterceptor.ALLOWED : result, response.getStatus());
    }

    private String currentUsername(HttpServletRequest request) {
        HttpSession session = request.getSession(false); // false: khong tao session moi chi de ghi log
        if (session == null) {
            return null;
        }
        Object user = session.getAttribute(AuthInterceptor.SESSION_USER);
        return user instanceof SessionUser u ? u.getUsername() : null;
    }

    private String time(long millis) {
        return LocalTime.ofInstant(Instant.ofEpochMilli(millis), ZoneId.systemDefault()).format(TIME);
    }
}
