package com.poly.lab6.service;

import com.poly.lab6.dto.SessionUser;
import com.poly.lab6.entity.Account;

import java.util.List;

public interface AccountService {

    // Kiem tra dang nhap, sai thi nem ServiceException
    SessionUser login(String username, String password);

    List<Account> findAll();
}
