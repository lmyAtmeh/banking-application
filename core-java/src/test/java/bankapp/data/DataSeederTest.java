package bankapp.data;

import bankapp.exception.BankNotFoundException;
import bankapp.exception.DuplicateBankException;
import bankapp.model.AccountType;
import bankapp.model.Bank;
import bankapp.service.AccountService;
import bankapp.service.BankService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyInt;

import java.util.List;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DataSeederTest {

    @Mock
    private BankService bankService;
    @Mock
    private AccountService accountService;
    @Mock
    private JsonSeedFileReader reader;

    @Test
    void seed_createsBankAndAccountsWhenBankIsNew() {
        DataSeeder dataSeeder = new DataSeeder(bankService, accountService, reader);

        AccountSeedData accountSeed = new AccountSeedData("Ahmad", "SAVINGS", 500.0);
        BankSeedData bankSeed = new BankSeedData("Test Bank", "TB01", List.of(accountSeed));

        Bank createdBank = Bank.builder().id(1).name("Test Bank").bankCode("TB01").build();

        when(reader.read("seed.json")).thenReturn(List.of(bankSeed));
        when(bankService.createBank("Test Bank", "TB01")).thenReturn(createdBank);
        when(accountService.accountExists(1, "Ahmad", AccountType.SAVINGS)).thenReturn(false);

        dataSeeder.seed("seed.json");

        verify(accountService).createAccount(1, "Ahmad", AccountType.SAVINGS, 500.0);
    }

    @Test
    void seed_skipsBankAndItsAccountsWhenBankAlreadyExists() {
        DataSeeder dataSeeder = new DataSeeder(bankService, accountService, reader);

        AccountSeedData accountSeed = new AccountSeedData("Ahmad", "SAVINGS", 500.0);
        BankSeedData bankSeed = new BankSeedData("Test Bank", "TB01", List.of(accountSeed));

        when(reader.read("seed.json")).thenReturn(List.of(bankSeed));
        when(bankService.createBank("Test Bank", "TB01"))
                .thenThrow(new DuplicateBankException("A bank with code 'TB01' already exists."));

        dataSeeder.seed("seed.json");

        verify(accountService, never()).createAccount(anyInt(), any(), any(), anyDouble());
    }

    @Test
    void seed_skipsAccountWhenAccountAlreadyExists() {
        DataSeeder dataSeeder = new DataSeeder(bankService, accountService, reader);

        AccountSeedData accountSeed = new AccountSeedData("Ahmad", "SAVINGS", 500.0);
        BankSeedData bankSeed = new BankSeedData("Test Bank", "TB01", List.of(accountSeed));

        Bank createdBank = Bank.builder().id(1).name("Test Bank").bankCode("TB01").build();

        when(reader.read("seed.json")).thenReturn(List.of(bankSeed));
        when(bankService.createBank("Test Bank", "TB01")).thenReturn(createdBank);
        when(accountService.accountExists(1, "Ahmad", AccountType.SAVINGS)).thenReturn(true);

        dataSeeder.seed("seed.json");

        verify(accountService, never()).createAccount(anyInt(), any(), any(), anyDouble());
    }

    @Test
    void seed_logsAndContinuesWhenAccountCreationThrowsBankNotFound() {
        DataSeeder dataSeeder = new DataSeeder(bankService, accountService, reader);

        AccountSeedData accountSeed = new AccountSeedData("Ahmad", "SAVINGS", 500.0);
        BankSeedData bankSeed = new BankSeedData("Test Bank", "TB01", List.of(accountSeed));

        Bank createdBank = Bank.builder().id(1).name("Test Bank").bankCode("TB01").build();

        when(reader.read("seed.json")).thenReturn(List.of(bankSeed));
        when(bankService.createBank("Test Bank", "TB01")).thenReturn(createdBank);
        when(accountService.accountExists(1, "Ahmad", AccountType.SAVINGS)).thenReturn(false);
        when(accountService.createAccount(1, "Ahmad", AccountType.SAVINGS, 500.0))
                .thenThrow(new BankNotFoundException("No bank found with id: 1"));

        dataSeeder.seed("seed.json");

        verify(accountService, times(1)).createAccount(1, "Ahmad", AccountType.SAVINGS, 500.0);
    }
}