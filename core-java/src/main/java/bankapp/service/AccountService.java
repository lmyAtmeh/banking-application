package bankapp.service;

import bankapp.exception.BankNotFoundException;
import bankapp.model.Account;
import bankapp.model.AccountType;
import bankapp.repository.AccountRepository;
import bankapp.exception.AccountNotFoundException;
import bankapp.exception.InsufficientFundsException;

import java.util.List;

public class AccountService {

    private final BankService bankService;
    private final AccountRepository accountRepository;

    public AccountService(BankService bankService, AccountRepository accountRepository) {
        this.bankService = bankService;
        this.accountRepository = accountRepository;
    }

    public Account createAccount(int bankId, String holderName, AccountType type, double initialBalance) {
        return bankService.findBankById(bankId)
                .map(bank -> Account.builder()
                        .holderName(holderName)
                        .type(type)
                        .balance(initialBalance)
                        .bankId(bankId)
                        .build())
                .map(account -> accountRepository.save(account, bankId))
                .orElseThrow(() -> new BankNotFoundException("No bank found with id: " + bankId));
    }

    public List<Account> listAccounts(int bankId) {
        return bankService.findBankById(bankId)
                .map(bank -> accountRepository.findByBankId(bankId))
                .orElseThrow(() -> new BankNotFoundException("No bank found with id: " + bankId));
    }

    public List<Account> listAllAccounts(int page, int pageSize) {
        int offset = (page - 1) * pageSize;
        return accountRepository.findAll(pageSize, offset);
    }

    public Account updateAccount(int accountId, String holderName, AccountType type, double balance) {
        return accountRepository.findById(accountId)
                .map(existing -> Account.builder()
                        .id(existing.getId())
                        .accountNumber(existing.getAccountNumber())
                        .holderName(holderName)
                        .type(type)
                        .balance(balance)
                        .bankId(existing.getBankId())
                        .build())
                .map(accountRepository::update)
                .orElseThrow(() -> new AccountNotFoundException("No account found with id: " + accountId));
    }

    public void deleteAccount(int accountId) {
        accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException("No account found with id: " + accountId));

        accountRepository.deleteById(accountId);
    }

    public boolean accountExists(int bankId, String holderName, AccountType type) {
        return accountRepository.findByBankId(bankId).stream()
                .anyMatch(account -> account.getHolderName().equalsIgnoreCase(holderName) && account.getType() == type);
    }

    public void transfer(int fromAccountId, int toAccountId, double amount) {
        if (fromAccountId == toAccountId) {
            throw new IllegalArgumentException("Cannot transfer to the same account");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Transfer amount must be positive");
        }

        Account fromAccount = accountRepository.findById(fromAccountId)
                .orElseThrow(() -> new AccountNotFoundException("No account found with id: " + fromAccountId));
        Account toAccount = accountRepository.findById(toAccountId)
                .orElseThrow(() -> new AccountNotFoundException("No account found with id: " + toAccountId));

        if (fromAccount.getBalance() < amount) {
            throw new InsufficientFundsException(
                    "Account " + fromAccountId + " has insufficient funds for transfer of " + amount);
        }

        Account updatedFrom = Account.builder()
                .id(fromAccount.getId())
                .accountNumber(fromAccount.getAccountNumber())
                .holderName(fromAccount.getHolderName())
                .type(fromAccount.getType())
                .balance(fromAccount.getBalance() - amount)
                .bankId(fromAccount.getBankId())
                .build();

        Account updatedTo = Account.builder()
                .id(toAccount.getId())
                .accountNumber(toAccount.getAccountNumber())
                .holderName(toAccount.getHolderName())
                .type(toAccount.getType())
                .balance(toAccount.getBalance() + amount)
                .bankId(toAccount.getBankId())
                .build();

        accountRepository.update(updatedFrom);
        accountRepository.update(updatedTo);
    }
}