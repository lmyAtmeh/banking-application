package com.bankapp.springbank.exception;

public class DuplicateBankException extends RuntimeException {
    public DuplicateBankException(String message) {
        super(message);
    }
}