package com.bankapp.springbank.service;

import com.bankapp.springbank.entity.Bank;
import com.bankapp.springbank.exception.BankNotFoundException;
import com.bankapp.springbank.exception.DuplicateBankException;
import com.bankapp.springbank.repository.AccountRepository;
import com.bankapp.springbank.repository.BankRepository;
import com.bankapp.springbank.entity.Account;
import com.bankapp.springbank.validation.BankValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BankServiceTest {

    @Mock
    private BankRepository bankRepository;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private BankValidator bankValidator;

    @InjectMocks
    private BankService bankService;

    private Bank bank;

    @BeforeEach
    void setUp() {
        bank = new Bank("Test Bank", "TB01");
        bank.setId(1);
    }

    @Test
    void createBank_savesAndReturnsBank_whenCodeIsUnique() {
        when(bankRepository.findByBankCode("TB01")).thenReturn(Optional.empty());
        when(bankRepository.save(any(Bank.class))).thenReturn(bank);

        Bank result = bankService.createBank("Test Bank", "TB01");

        assertEquals("TB01", result.getBankCode());
        assertEquals("Test Bank", result.getName());
        verify(bankRepository).save(any(Bank.class));
    }

    @Test
    void createBank_throwsDuplicateBankException_whenCodeAlreadyExists() {
        when(bankRepository.findByBankCode("TB01")).thenReturn(Optional.of(bank));

        assertThrows(DuplicateBankException.class, () ->
                bankService.createBank("Another Bank", "TB01"));

        verify(bankRepository, never()).save(any());
    }

    @Test
    void deleteBank_throwsBankNotFoundException_whenBankDoesNotExist() {
        when(bankRepository.findById(999)).thenReturn(Optional.empty());

        assertThrows(BankNotFoundException.class, () ->
                bankService.deleteBank(999));

        verify(bankRepository, never()).deleteById(anyInt());
    }
    @Test
    void createBankWithAccount_savesBankAndAccountTogether() {
        when(bankRepository.save(any(Bank.class))).thenReturn(bank);

        Bank result = bankService.createBankWithAccount("Test Bank", "TB01", "ACC-001", "John Doe");

        assertEquals("TB01", result.getBankCode());
        verify(bankRepository).save(any(Bank.class));
        verify(accountRepository).save(any(Account.class));
    }
}