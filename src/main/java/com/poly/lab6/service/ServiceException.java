package com.poly.lab6.service;

// Loi nghiep vu, noi dung thong bao duoc hien thi cho nguoi dung
public class ServiceException extends RuntimeException {

    public ServiceException(String message) {
        super(message);
    }
}
