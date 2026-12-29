package com.bankapp.springbank.validation;

import com.bankapp.springbank.exception.InvalidBankNameException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BankValidatorTest {

    private final BankValidator bankValidator = new BankValidator();

    @Test
    void validateName_doesNotThrow_forValidName() {
        assertDoesNotThrow(() -> bankValidator.validateName("Chase Bank"));
    }

    @Test
    void validateName_throwsInvalidBankNameException_whenNameIsNull() {
        assertThrows(InvalidBankNameException.class, () -> bankValidator.validateName(null));
    }

    @Test
    void validateName_throwsInvalidBankNameException_whenNameHasInvalidCharacters() {
        assertThrows(InvalidBankNameException.class, () -> bankValidator.validateName("!!!"));
    }

    @Test
    void validateName_throwsInvalidBankNameException_whenNameTooShort() {
        assertThrows(InvalidBankNameException.class, () -> bankValidator.validateName("A"));
    }
}