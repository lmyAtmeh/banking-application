package bankapp.service;

import bankapp.exception.BankHasAccountsException;
import bankapp.exception.BankNotFoundException;
import bankapp.exception.DuplicateBankException;
import bankapp.exception.InvalidBankNameException;
import bankapp.model.Account;
import bankapp.model.Bank;
import bankapp.repository.AccountRepository;
import bankapp.repository.BankRepository;

import java.util.regex.Pattern;
import java.util.List;
import java.util.Optional;

public class BankService {

    private final BankRepository bankRepository;
    private final AccountRepository accountRepository;

    public BankService(BankRepository bankRepository, AccountRepository accountRepository) {
        this.bankRepository = bankRepository;
        this.accountRepository = accountRepository;
    }

    public Bank createBank(String name, String bankCode) {
        validateBankName(name);
        bankRepository.findByBankCode(bankCode).ifPresent(existing -> {
            throw new DuplicateBankException("A bank with code '" + bankCode + "' already exists.");
        });

        Bank bank = Bank.builder()
                .name(name)
                .bankCode(bankCode)
                .build();
        return bankRepository.save(bank);
    }

    public List<Bank> listBanks() {
        return bankRepository.findAll();
    }

    public Optional<Bank> findBankById(int bankId) {
        return bankRepository.findById(bankId);
    }

    public Bank updateBank(int bankId, String newName, String newBankCode) {
        validateBankName(newName);
        return bankRepository.findById(bankId)
                .map(existing -> Bank.builder()
                        .id(existing.getId())
                        .name(newName)
                        .bankCode(newBankCode)
                        .build())
                .map(bankRepository::update)
                .orElseThrow(() -> new BankNotFoundException("No bank found with id: " + bankId));
    }

    public void deleteBank(int bankId) {
        bankRepository.findById(bankId)
                .orElseThrow(() -> new BankNotFoundException("No bank found with id: " + bankId));

        int accountCount = accountRepository.countByBankId(bankId);
        if (accountCount > 0) {
            throw new BankHasAccountsException(
                    "Cannot delete bank with id " + bankId + ": it still has " + accountCount + " account(s).");
        }

        bankRepository.deleteById(bankId);
    }

    public Optional<Bank> findByBankCode(String bankCode) {
        return bankRepository.findByBankCode(bankCode);
    }

    private static final Pattern BANK_NAME_PATTERN = Pattern.compile("^[A-Za-z0-9&.\\- ]{2,100}$");

    private void validateBankName(String name) {

        if (name == null ||
                !BANK_NAME_PATTERN.matcher(name.trim()).matches()) {

            throw new InvalidBankNameException(
                    "Invalid bank name: must be 2-100 characters, letters/numbers/spaces/&/./- only.");

        }
    }
}