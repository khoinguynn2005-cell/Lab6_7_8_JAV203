package com.poly.lab6.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.io.Serializable;

// Thong tin nguoi dang nhap luu trong session. Khong chua mat khau.
@Getter
@AllArgsConstructor
public class SessionUser implements Serializable {

    private final String username;
    private final String fullname;
    private final String role; // ADMIN, STAFF hoac USER

    public boolean isAdmin() {
        return "ADMIN".equals(role);
    }

    // ADMIN hoac STAFF
    public boolean isStaff() {
        return "ADMIN".equals(role) || "STAFF".equals(role);
    }
}
