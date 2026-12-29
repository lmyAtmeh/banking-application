package com.bankapp.springbank.service;

import com.bankapp.springbank.entity.Bank;
import com.bankapp.springbank.exception.BankHasAccountsException;
import com.bankapp.springbank.exception.BankNotFoundException;
import com.bankapp.springbank.exception.DuplicateBankException;
import com.bankapp.springbank.exception.InvalidBankNameException;
import com.bankapp.springbank.repository.AccountRepository;
import com.bankapp.springbank.repository.BankRepository;
import com.bankapp.springbank.validation.BankValidator;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import lombok.RequiredArgsConstructor;
import com.bankapp.springbank.entity.Account;
import com.bankapp.springbank.entity.AccountType;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class BankService {


    // TODO: : what is the ORM, Hibernate ,JPA
    //TODO: what is Spring Framework and Spring Boot
    // TODO: Pagination and Sorting
    private final BankRepository bankRepository;
    private final AccountRepository accountRepository;
    private final BankValidator bankValidator;

    public Bank createBank(String name, String bankCode) {
        // TODO: create a validator class
        bankValidator.validateName(name);
        bankRepository.findByBankCode(bankCode).ifPresent(existing -> {
            throw new DuplicateBankException("A bank with code '" + bankCode + "' already exists.");
        });
        Bank bank = new Bank(name, bankCode);
        return bankRepository.save(bank);
    }

    public List<Bank> listBanks() {
        return bankRepository.findAll();
    }

    public Page<Bank> listBanks(Pageable pageable) {
        return bankRepository.findAll(pageable);
    }

    public Optional<Bank> findBankById(int bankId) {
        return bankRepository.findById(bankId);
    }

    public Optional<Bank> findByBankCode(String bankCode) {
        return bankRepository.findByBankCode(bankCode);
    }

    public Bank updateBank(int bankId, String newName, String newBankCode) {
        bankValidator.validateName(newName);
        Bank existing = bankRepository.findById(bankId)
                .orElseThrow(() -> new BankNotFoundException("No bank found with id: " + bankId));

        existing.setName(newName);
        existing.setBankCode(newBankCode);
        return bankRepository.save(existing);
    }

    public void deleteBank(int bankId) {
        bankRepository.findById(bankId)
                .orElseThrow(() -> new BankNotFoundException("No bank found with id: " + bankId));

        long accountCount = accountRepository.findByBankId(bankId).size();
        if (accountCount > 0) {
            throw new BankHasAccountsException(
                    "Cannot delete bank with id " + bankId + ": it still has " + accountCount + " account(s).");
        }
        bankRepository.deleteById(bankId);
    }

    @Transactional
    public Bank createBankWithAccount(String bankName, String bankCode,
                                      String accountNumber, String holderName) {
        Bank bank = new Bank(bankName, bankCode);
        bank = bankRepository.save(bank);

        Account account = new Account(accountNumber, holderName, AccountType.CHECKING, 0.0, bank);
        accountRepository.save(account);

        return bank;
    }

}