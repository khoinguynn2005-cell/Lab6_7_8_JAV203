package com.poly.lab6.dto;

// Projection cho bao cao theo trang thai thanh toan
public interface PaymentReport {

    Boolean getPaid();

    Long getTotalRegistrations();

    Double getAmount();
}
