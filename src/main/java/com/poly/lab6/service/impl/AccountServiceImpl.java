package com.poly.lab6.service.impl;

import com.poly.lab6.dto.SessionUser;
import com.poly.lab6.entity.Account;
import com.poly.lab6.repository.AccountRepository;
import com.poly.lab6.service.AccountService;
import com.poly.lab6.service.ServiceException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;

@Service
public class AccountServiceImpl implements AccountService {

    @Autowired
    AccountRepository accountRepository;

    @Override
    public SessionUser login(String username, String password) {
        String name = username == null ? "" : username.trim();
        Account account = accountRepository.findById(name).orElse(null);

        // Sai ten hay sai mat khau deu bao chung mot cau de khong lo tai khoan nao ton tai
        boolean correct = account != null && password != null
                && MessageDigest.isEqual(account.getPassword().getBytes(StandardCharsets.UTF_8),
                password.getBytes(StandardCharsets.UTF_8));
        if (!correct) {
            throw new ServiceException("Sai tên đăng nhập hoặc mật khẩu");
        }
        if (!account.isActive()) {
            throw new ServiceException("Tài khoản đã bị khóa");
        }
        return new SessionUser(account.getUsername(), account.getFullname(),
                account.getRole().trim().toUpperCase());
    }

    @Override
    public List<Account> findAll() {
        return accountRepository.findAll(Sort.by("username"));
    }
}
