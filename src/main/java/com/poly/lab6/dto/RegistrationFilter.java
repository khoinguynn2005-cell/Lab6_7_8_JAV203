package com.poly.lab6.dto;

import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

// Du lieu nguoi dung nhap tren form tim kiem luot dang ky
@Getter
@Setter
public class RegistrationFilter {

    private String email;
    private String studentName;
    private Boolean paid; // null: khong loc theo thanh toan
    private Integer workshopId;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate registerDate;
}
