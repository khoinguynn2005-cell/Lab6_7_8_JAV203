package com.poly.lab6.repository;

import com.poly.lab6.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;

// Khoa chinh cua Account la Username (String)
public interface AccountRepository extends JpaRepository<Account, String> {
}
