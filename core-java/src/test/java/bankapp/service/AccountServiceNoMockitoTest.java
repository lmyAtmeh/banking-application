package bankapp.service;

import bankapp.exception.BankNotFoundException;
import bankapp.model.AccountType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class AccountServiceNoMockitoTest {

    @Test
    void createAccount_throwsWhenBankNotFound() {
        FakeBankRepository fakeBankRepository = new FakeBankRepository();
        BankService bankService = new BankService(fakeBankRepository, null);
        AccountService accountService = new AccountService(bankService, null);

        assertThrows(BankNotFoundException.class, () ->
                accountService.createAccount(99, "Ahmad", AccountType.SAVINGS, 100.0));
    }
}