package com.bankapp.springbank.validation;

import com.bankapp.springbank.exception.InvalidBankNameException;
import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

@Component
public class BankValidator {

    private static final Pattern BANK_NAME_PATTERN = Pattern.compile("^[A-Za-z0-9&.\\- ]{2,100}$");

    public void validateName(String name) {
        if (name == null || !BANK_NAME_PATTERN.matcher(name.trim()).matches()) {
            throw new InvalidBankNameException(
                    "Invalid bank name: must be 2-100 characters, letters/numbers/spaces/&/./- only.");
        }
    }
}