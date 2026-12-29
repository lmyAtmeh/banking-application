package com.bankapp.springbank.repository;

import com.bankapp.springbank.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AccountRepository extends JpaRepository<Account, Integer> {

    List<Account> findByBankId(int bankId);
}