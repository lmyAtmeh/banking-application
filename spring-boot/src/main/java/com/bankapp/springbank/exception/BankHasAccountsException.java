package com.bankapp.springbank.exception;

public class BankHasAccountsException extends RuntimeException {
    public BankHasAccountsException(String message) {
        super(message);
    }
}