package com.poly.lab6.dto;

import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

// Du lieu nguoi dung nhap tren form tim kiem workshop
@Getter
@Setter
public class WorkshopFilter {

    private String keyword;
    private String topic;
    private Double minFee;
    private Double maxFee;
    private Boolean active; // null: khong loc theo trang thai

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startAfter; // chi dung cho tim kiem DSL
}
