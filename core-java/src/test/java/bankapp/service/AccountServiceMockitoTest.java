package bankapp.service;

import bankapp.exception.BankNotFoundException;
import bankapp.model.AccountType;
import bankapp.repository.AccountRepository;
import bankapp.repository.BankRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import bankapp.model.Account;
import bankapp.model.Bank;
import bankapp.exception.InsufficientFundsException;
import org.mockito.ArgumentCaptor;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.never;

import bankapp.exception.AccountNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AccountServiceMockitoTest {
    @Mock
    private BankRepository bankRepository;
    @Mock
    private AccountRepository accountRepository;

    @Test
    void createAccount_throwsWhenBankNotFound() {
        BankService bankService =
                new BankService(bankRepository, accountRepository);

        AccountService accountService =
                new AccountService(bankService, accountRepository);
        when(bankRepository.findById(99))
                .thenReturn(Optional.empty());
        assertThrows(
                BankNotFoundException.class,
                () -> accountService.createAccount(
                        99,
                        "Ahmad",
                        AccountType.SAVINGS,
                        100.0
                )
        );
    }

    @Test
    void createAccount_savesAccountWhenBankExists() {
        BankService bankService = new BankService(bankRepository, accountRepository);
        AccountService accountService = new AccountService(bankService, accountRepository);

        Bank existingBank = Bank.builder()
                .id(1)
                .name("Test Bank")
                .bankCode("TB01")
                .build();

        when(bankRepository.findById(1)).thenReturn(Optional.of(existingBank));
        when(accountRepository.save(any(Account.class), eq(1)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Account result = accountService.createAccount(1, "Ahmad", AccountType.SAVINGS, 500.0);

        assertEquals("Ahmad", result.getHolderName());
        assertEquals(AccountType.SAVINGS, result.getType());
        assertEquals(500.0, result.getBalance());
        verify(accountRepository).save(any(Account.class), eq(1));
    }


    @Test
    void updateAccount_updatesAndReturnsAccountWhenFound() {
        BankService bankService = new BankService(bankRepository, accountRepository);
        AccountService accountService = new AccountService(bankService, accountRepository);

        Account existingAccount = Account.builder()
                .id(5)
                .accountNumber("ACC-12345678")
                .holderName("Old Name")
                .type(AccountType.CHECKING)
                .balance(100.0)
                .bankId(1)
                .build();

        when(accountRepository.findById(5)).thenReturn(Optional.of(existingAccount));
        when(accountRepository.update(any(Account.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Account result = accountService.updateAccount(5, "New Name", AccountType.SAVINGS, 999.0);

        assertEquals("New Name", result.getHolderName());
        assertEquals(AccountType.SAVINGS, result.getType());
        assertEquals(999.0, result.getBalance());
        assertEquals("ACC-12345678", result.getAccountNumber());
        assertEquals(1, result.getBankId());
    }

    @Test
    void updateAccount_throwsWhenAccountNotFound() {
        BankService bankService = new BankService(bankRepository, accountRepository);
        AccountService accountService = new AccountService(bankService, accountRepository);

        when(accountRepository.findById(5)).thenReturn(Optional.empty());

        assertThrows(AccountNotFoundException.class, () ->
                accountService.updateAccount(5, "New Name", AccountType.SAVINGS, 999.0));
    }


    @Test
    void listAccounts_returnsAccountsWhenBankExists() {
        BankService bankService = new BankService(bankRepository, accountRepository);
        AccountService accountService = new AccountService(bankService, accountRepository);

        Bank existingBank = Bank.builder().id(1).name("Test Bank").bankCode("TB01").build();
        Account account1 = Account.builder()
                .id(1).accountNumber("ACC-11111111").holderName("Ahmad")
                .type(AccountType.SAVINGS).balance(100.0).bankId(1).build();
        Account account2 = Account.builder()
                .id(2).accountNumber("ACC-22222222").holderName("Layla")
                .type(AccountType.CHECKING).balance(200.0).bankId(1).build();

        when(bankRepository.findById(1)).thenReturn(Optional.of(existingBank));
        when(accountRepository.findByBankId(1)).thenReturn(List.of(account1, account2));

        List<Account> result = accountService.listAccounts(1);

        assertEquals(2, result.size());
        assertEquals("Ahmad", result.get(0).getHolderName());
        assertEquals("Layla", result.get(1).getHolderName());
    }

    @Test
    void listAccounts_throwsWhenBankNotFound() {
        BankService bankService = new BankService(bankRepository, accountRepository);
        AccountService accountService = new AccountService(bankService, accountRepository);

        when(bankRepository.findById(1)).thenReturn(Optional.empty());

        assertThrows(BankNotFoundException.class, () -> accountService.listAccounts(1));
    }

    @Test
    void deleteAccount_throwsWhenAccountNotFound() {
        BankService bankService = new BankService(bankRepository, accountRepository);
        AccountService accountService = new AccountService(bankService, accountRepository);

        when(accountRepository.findById(5)).thenReturn(Optional.empty());

        assertThrows(AccountNotFoundException.class, () -> accountService.deleteAccount(5));
    }

    @Test
    void deleteAccount_deletesWhenFound() {
        BankService bankService = new BankService(bankRepository, accountRepository);
        AccountService accountService = new AccountService(bankService, accountRepository);

        Account existingAccount = Account.builder()
                .id(5).accountNumber("ACC-12345678").holderName("Ahmad")
                .type(AccountType.SAVINGS).balance(100.0).bankId(1).build();

        when(accountRepository.findById(5)).thenReturn(Optional.of(existingAccount));

        accountService.deleteAccount(5);

        verify(accountRepository).deleteById(5);
    }

    @Test
    void transfer_movesBalanceFromSourceToDestination() {
        BankService bankService = new BankService(bankRepository, accountRepository);
        AccountService accountService = new AccountService(bankService, accountRepository);

        Account from = Account.builder().id(1).accountNumber("ACC-1").holderName("Ahmad")
                .type(AccountType.SAVINGS).balance(1000.0).bankId(1).build();
        Account to = Account.builder().id(2).accountNumber("ACC-2").holderName("Sara")
                .type(AccountType.SAVINGS).balance(200.0).bankId(1).build();

        when(accountRepository.findById(1)).thenReturn(Optional.of(from));
        when(accountRepository.findById(2)).thenReturn(Optional.of(to));

        accountService.transfer(1, 2, 300.0);

        ArgumentCaptor<Account> captor = ArgumentCaptor.forClass(Account.class);
        verify(accountRepository, times(2)).update(captor.capture());

        Account updatedFrom = captor.getAllValues().get(0);
        Account updatedTo = captor.getAllValues().get(1);

        assertEquals(700.0, updatedFrom.getBalance());
        assertEquals(500.0, updatedTo.getBalance());
    }

    @Test
    void transfer_throwsWhenInsufficientFunds() {
        BankService bankService = new BankService(bankRepository, accountRepository);
        AccountService accountService = new AccountService(bankService, accountRepository);

        Account from = Account.builder().id(1).accountNumber("ACC-1").holderName("Ahmad")
                .type(AccountType.SAVINGS).balance(100.0).bankId(1).build();
        Account to = Account.builder().id(2).accountNumber("ACC-2").holderName("Sara")
                .type(AccountType.SAVINGS).balance(200.0).bankId(1).build();

        when(accountRepository.findById(1)).thenReturn(Optional.of(from));
        when(accountRepository.findById(2)).thenReturn(Optional.of(to));

        assertThrows(InsufficientFundsException.class, () -> accountService.transfer(1, 2, 500.0));

        verify(accountRepository, never()).update(any());
    }

    @Test
    void transfer_throwsWhenSameAccount() {
        BankService bankService = new BankService(bankRepository, accountRepository);
        AccountService accountService = new AccountService(bankService, accountRepository);

        assertThrows(IllegalArgumentException.class, () -> accountService.transfer(1, 1, 100.0));

        verify(accountRepository, never()).findById(any());
    }

    @Test
    void transfer_throwsWhenAmountIsZeroOrNegative() {
        BankService bankService = new BankService(bankRepository, accountRepository);
        AccountService accountService = new AccountService(bankService, accountRepository);

        assertThrows(IllegalArgumentException.class, () -> accountService.transfer(1, 2, 0.0));
        assertThrows(IllegalArgumentException.class, () -> accountService.transfer(1, 2, -50.0));

        verify(accountRepository, never()).findById(any());
    }

    @Test
    void transfer_throwsWhenFromAccountNotFound() {
        BankService bankService = new BankService(bankRepository, accountRepository);
        AccountService accountService = new AccountService(bankService, accountRepository);

        when(accountRepository.findById(1)).thenReturn(Optional.empty());

        assertThrows(AccountNotFoundException.class, () -> accountService.transfer(1, 2, 100.0));

        verify(accountRepository, never()).update(any());
    }

    @Test
    void transfer_throwsWhenToAccountNotFound() {
        BankService bankService = new BankService(bankRepository, accountRepository);
        AccountService accountService = new AccountService(bankService, accountRepository);

        Account from = Account.builder().id(1).accountNumber("ACC-1").holderName("Ahmad")
                .type(AccountType.SAVINGS).balance(1000.0).bankId(1).build();

        when(accountRepository.findById(1)).thenReturn(Optional.of(from));
        when(accountRepository.findById(2)).thenReturn(Optional.empty());

        assertThrows(AccountNotFoundException.class, () -> accountService.transfer(1, 2, 100.0));

        verify(accountRepository, never()).update(any());
    }


}
