package com.bankapp.springbank.controller;

import com.bankapp.springbank.entity.Bank;
import com.bankapp.springbank.service.BankService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/banks")
@RequiredArgsConstructor
public class BankController {

    private final BankService bankService;



    /*
    TODO: test the APIs using postman
        read HTTP method
        AOP Spring (Proxy, reflection)
        IOC (DI)
        test for the BankController and BankService


     */
    @PostMapping
    public ResponseEntity<Bank> createBank(@RequestBody CreateBankRequest request) {
        Bank bank = bankService.createBank(request.name(), request.bankCode());
        return ResponseEntity.status(HttpStatus.CREATED).body(bank);
    }

    @GetMapping
    public List<Bank> listBanks() {
        return bankService.listBanks();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Bank> getBankById(@PathVariable int id) {
        return bankService.findBankById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/page")
    public Page<Bank> listBanksPaged(Pageable pageable) {
        return bankService.listBanks(pageable);
    }

    @PutMapping("/{id}")
    public Bank updateBank(@PathVariable int id, @RequestBody CreateBankRequest request) {
        return bankService.updateBank(id, request.name(), request.bankCode());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBank(@PathVariable int id) {
        bankService.deleteBank(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/with-account")
    public ResponseEntity<Bank> createBankWithAccount(@RequestBody CreateBankWithAccountRequest request) {
        Bank bank = bankService.createBankWithAccount(
                request.bankName(), request.bankCode(),
                request.accountNumber(), request.holderName());
        return ResponseEntity.status(HttpStatus.CREATED).body(bank);
    }

    public record CreateBankRequest(String name, String bankCode) {
    }
    public record CreateBankWithAccountRequest(String bankName, String bankCode,
                                               String accountNumber, String holderName) {
    }
}