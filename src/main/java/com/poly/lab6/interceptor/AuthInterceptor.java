package com.poly.lab6.interceptor;

import com.poly.lab6.dto.SessionUser;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.server.PathContainer;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.util.ServletRequestPathUtils;
import org.springframework.web.util.pattern.PathPattern;
import org.springframework.web.util.pattern.PathPatternParser;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

// Bai 5: kiem tra dang nhap va phan quyen truoc khi vao controller
@Component
public class AuthInterceptor implements HandlerInterceptor {

    public static final String SESSION_USER = "user";   // thong tin nguoi dang nhap trong session
    public static final String SECURE_URI = "secureUri"; // trang dang vao do, de quay lai sau khi dang nhap
    public static final String ATTR_RESULT = "auth.result"; // LogInterceptor doc ket qua nay

    public static final String ALLOWED = "ALLOWED";
    public static final String BLOCKED_NOT_LOGGED_IN = "BLOCKED (chua dang nhap)";
    public static final String BLOCKED_FORBIDDEN = "BLOCKED (khong du quyen)";

    private static final Set<String> ADMIN_ONLY = Set.of("ADMIN");
    private static final Set<String> ADMIN_OR_STAFF = Set.of("ADMIN", "STAFF");

    // Mau duong dan -> cac role duoc phep. Dung PathPattern cua Spring de khop giong cach Spring tim controller.
    private static final Map<PathPattern, Set<String>> RULES = new LinkedHashMap<>();

    static {
        PathPatternParser parser = PathPatternParser.defaultInstance;
        RULES.put(parser.parse("/admin/**"), ADMIN_ONLY);
        RULES.put(parser.parse("/workshop/manage/**"), ADMIN_OR_STAFF);
        RULES.put(parser.parse("/registration/**"), ADMIN_OR_STAFF);
        RULES.put(parser.parse("/report/**"), ADMIN_OR_STAFF);
        RULES.put(parser.parse("/**"), ADMIN_OR_STAFF);

    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        HttpSession session = request.getSession(false);
        SessionUser user = session == null ? null : (SessionUser) session.getAttribute(SESSION_USER);

        // 1. Chua dang nhap: nho trang dang vao (chi voi GET) roi chuyen den trang dang nhap
        if (user == null) {
            if ("GET".equals(request.getMethod())) {
                request.getSession().setAttribute(SECURE_URI, requestedUri(request));
            }
            request.setAttribute(ATTR_RESULT, BLOCKED_NOT_LOGGED_IN);
            response.sendRedirect(request.getContextPath() + "/auth/login");
            return false;
        }

        // 2. Da dang nhap nhung role khong nam trong danh sach duoc phep
        Set<String> allowedRoles = allowedRoles(request);
        if (allowedRoles != null && !allowedRoles.contains(user.getRole())) {
            request.setAttribute(ATTR_RESULT, BLOCKED_FORBIDDEN);
            response.sendRedirect(request.getContextPath() + "/auth/access-denied");
            return false;
        }

        request.setAttribute(ATTR_RESULT, ALLOWED);
        return true;
    }

    private Set<String> allowedRoles(HttpServletRequest request) {
        PathContainer path = pathWithinApplication(request);
        for (Map.Entry<PathPattern, Set<String>> rule : RULES.entrySet()) {
            if (rule.getKey().matches(path)) {
                return rule.getValue();
            }
        }
        return null; // khong co luat rieng: chi can da dang nhap
    }

    private PathContainer pathWithinApplication(HttpServletRequest request) {
        var requestPath = ServletRequestPathUtils.hasParsedRequestPath(request)
                ? ServletRequestPathUtils.getParsedRequestPath(request)
                : ServletRequestPathUtils.parseAndCache(request);
        return requestPath.pathWithinApplication();
    }

    // Duong dan trong ung dung kem query, vi du /registration/search?paid=true
    private String requestedUri(HttpServletRequest request) {
        String path = pathWithinApplication(request).value();
        String query = request.getQueryString();
        return query == null ? path : path + "?" + query;
    }
}
