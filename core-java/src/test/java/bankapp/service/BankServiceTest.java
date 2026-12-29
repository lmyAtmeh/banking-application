package bankapp.service;

import bankapp.exception.DuplicateBankException;
import bankapp.model.Bank;
import bankapp.repository.AccountRepository;
import bankapp.repository.BankRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import bankapp.exception.BankNotFoundException;
import bankapp.exception.BankHasAccountsException;
import bankapp.exception.InvalidBankNameException;
import bankapp.model.Account;
import bankapp.model.AccountType;

import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.ArgumentMatchers.any;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class BankServiceTest {

    @Mock
    private BankRepository bankRepository;
    @Mock
    private AccountRepository accountRepository;

    @Test
    void createBank_savesAndReturnsNewBank() {
        BankService bankService = new BankService(bankRepository, accountRepository);

        when(bankRepository.findByBankCode("TB01")).thenReturn(Optional.empty());
        when(bankRepository.save(any(Bank.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Bank result = bankService.createBank("Test Bank", "TB01");

        assertEquals("Test Bank", result.getName());
        assertEquals("TB01", result.getBankCode());
    }

    @Test
    void createBank_throwsWhenBankCodeAlreadyExists() {
        BankService bankService = new BankService(bankRepository, accountRepository);

        Bank existingBank = Bank.builder().id(1).name("Existing Bank").bankCode("TB01").build();
        when(bankRepository.findByBankCode("TB01")).thenReturn(Optional.of(existingBank));

        assertThrows(DuplicateBankException.class, () ->
                bankService.createBank("New Bank", "TB01"));
    }

    @Test
    void updateBank_updatesAndReturnsBankWhenFound() {
        BankService bankService = new BankService(bankRepository, accountRepository);

        Bank existingBank = Bank.builder().id(1).name("Old Name").bankCode("OLD1").build();

        when(bankRepository.findById(1)).thenReturn(Optional.of(existingBank));
        when(bankRepository.update(any(Bank.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Bank result = bankService.updateBank(1, "New Name", "NEW1");

        assertEquals("New Name", result.getName());
        assertEquals("NEW1", result.getBankCode());
        assertEquals(1, result.getId());
    }

    @Test
    void updateBank_throwsWhenBankNotFound() {
        BankService bankService = new BankService(bankRepository, accountRepository);

        when(bankRepository.findById(1)).thenReturn(Optional.empty());

        assertThrows(BankNotFoundException.class, () ->
                bankService.updateBank(1, "New Name", "NEW1"));
    }

    @Test
    void deleteBank_throwsWhenBankNotFound() {
        BankService bankService = new BankService(bankRepository, accountRepository);

        when(bankRepository.findById(1)).thenReturn(Optional.empty());

        assertThrows(BankNotFoundException.class, () -> bankService.deleteBank(1));
    }

    @Test
    void deleteBank_throwsWhenBankHasAccounts() {
        BankService bankService = new BankService(bankRepository, accountRepository);

        Bank existingBank = Bank.builder().id(1).name("Test Bank").bankCode("TB01").build();

        when(bankRepository.findById(1)).thenReturn(Optional.of(existingBank));
        when(accountRepository.countByBankId(1)).thenReturn(3);

        assertThrows(BankHasAccountsException.class, () -> bankService.deleteBank(1));
    }

    @Test
    void deleteBank_deletesWhenFoundAndEmpty() {
        BankService bankService = new BankService(bankRepository, accountRepository);

        Bank existingBank = Bank.builder().id(1).name("Test Bank").bankCode("TB01").build();

        when(bankRepository.findById(1)).thenReturn(Optional.of(existingBank));
        when(accountRepository.countByBankId(1)).thenReturn(0);

        bankService.deleteBank(1);

        verify(bankRepository).deleteById(1);
    }

    @Test
    void listBanks_returnsAllBanks() {
        BankService bankService = new BankService(bankRepository, accountRepository);

        Bank bank1 = Bank.builder().id(1).name("Bank One").bankCode("B001").build();
        Bank bank2 = Bank.builder().id(2).name("Bank Two").bankCode("B002").build();

        when(bankRepository.findAll()).thenReturn(List.of(bank1, bank2));

        List<Bank> result = bankService.listBanks();

        assertEquals(2, result.size());
        assertEquals("Bank One", result.get(0).getName());
        assertEquals("Bank Two", result.get(1).getName());
    }

    @Test
    void findBankById_returnsBankWhenPresent() {
        BankService bankService = new BankService(bankRepository, accountRepository);

        Bank existingBank = Bank.builder().id(1).name("Test Bank").bankCode("TB01").build();
        when(bankRepository.findById(1)).thenReturn(Optional.of(existingBank));

        Optional<Bank> result = bankService.findBankById(1);

        assertEquals(true, result.isPresent());
        assertEquals("Test Bank", result.get().getName());
    }

    @Test
    void findByBankCode_returnsEmptyWhenNotFound() {
        BankService bankService = new BankService(bankRepository, accountRepository);

        when(bankRepository.findByBankCode("MISSING")).thenReturn(Optional.empty());

        Optional<Bank> result = bankService.findByBankCode("MISSING");

        assertEquals(true, result.isEmpty());
    }

    @Test
    void createBank_throwsWhenNameInvalid() {
        BankService bankService = new BankService(bankRepository, accountRepository);

        assertThrows(InvalidBankNameException.class, () ->
                bankService.createBank("A", "TB01"));
    }

}