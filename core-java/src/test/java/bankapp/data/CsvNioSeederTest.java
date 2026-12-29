package bankapp.data;

import bankapp.exception.DuplicateBankException;
import bankapp.model.AccountType;
import bankapp.model.Bank;
import bankapp.service.AccountService;
import bankapp.service.BankService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CsvNioSeederTest {

    @Mock
    private BankService bankService;
    @Mock
    private AccountService accountService;

    @Test
    void seed_createsAccountFromValidCsvRow() {
        CsvNioSeeder seeder = new CsvNioSeeder(bankService, accountService);
        Bank createdBank = Bank.builder().id(1).name("Test Bank").bankCode("TB01").build();

        when(bankService.createBank("Test Bank", "TB01")).thenReturn(createdBank);
        when(accountService.accountExists(1, "Ahmad", AccountType.SAVINGS)).thenReturn(false);

        seeder.seed("test-seed-accounts.csv");

        verify(accountService).createAccount(1, "Ahmad", AccountType.SAVINGS, 500.0);
    }

    @Test
    void seed_skipsWhenAccountAlreadyExists() {
        CsvNioSeeder seeder = new CsvNioSeeder(bankService, accountService);
        Bank createdBank = Bank.builder().id(1).name("Test Bank").bankCode("TB01").build();

        when(bankService.createBank("Test Bank", "TB01")).thenReturn(createdBank);
        when(accountService.accountExists(1, "Ahmad", AccountType.SAVINGS)).thenReturn(true);

        seeder.seed("test-seed-accounts.csv");

        verify(accountService, never()).createAccount(any(Integer.class), any(), any(), any(Double.class));
    }

    @Test
    void seed_fallsBackToFindByBankCodeWhenCreateBankThrowsDuplicate() {
        CsvNioSeeder seeder = new CsvNioSeeder(bankService, accountService);
        Bank existingBank = Bank.builder().id(9).name("Test Bank").bankCode("TB01").build();

        when(bankService.createBank("Test Bank", "TB01"))
                .thenThrow(new DuplicateBankException("Bank code already exists: TB01"));
        when(bankService.findByBankCode("TB01")).thenReturn(Optional.of(existingBank));
        when(accountService.accountExists(9, "Ahmad", AccountType.SAVINGS)).thenReturn(false);

        seeder.seed("test-seed-accounts.csv");

        verify(accountService).createAccount(9, "Ahmad", AccountType.SAVINGS, 500.0);
    }

    @Test
    void seed_doesNothingWhenFileMissing() {
        CsvNioSeeder seeder = new CsvNioSeeder(bankService, accountService);

        seeder.seed("does-not-exist.csv");

        verify(accountService, never()).createAccount(any(Integer.class), any(), any(), any(Double.class));
        verifyNoInteractions(bankService);
    }

    @Test
    void seed_reusesCachedBankIdForSecondRowWithSameBankCode() {
        CsvNioSeeder seeder = new CsvNioSeeder(bankService, accountService);
        Bank createdBank = Bank.builder().id(1).name("Test Bank").bankCode("TB01").build();

        when(bankService.createBank("Test Bank", "TB01")).thenReturn(createdBank);
        when(accountService.accountExists(eq(1), any(), any())).thenReturn(false);

        seeder.seed("test-seed-duplicate-bank.csv");

        verify(bankService, times(1)).createBank("Test Bank", "TB01");
        verify(accountService).createAccount(1, "Ahmad", AccountType.SAVINGS, 500.0);
        verify(accountService).createAccount(1, "Sara", AccountType.CHECKING, 300.0);
    }

    @Test
    void seed_skipsAllInvalidRowsWithoutCreatingAnyAccount() {
        CsvNioSeeder seeder = new CsvNioSeeder(bankService, accountService);

        seeder.seed("test-seed-invalid-rows.csv");

        verify(accountService, never()).createAccount(any(Integer.class), any(), any(), any(Double.class));
        verifyNoInteractions(bankService);
    }

}