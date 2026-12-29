package com.bankapp.springbank.repository;

import com.bankapp.springbank.entity.Bank;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BankRepository extends JpaRepository<Bank, Integer> {

    Optional<Bank> findByBankCode(String bankCode);
}