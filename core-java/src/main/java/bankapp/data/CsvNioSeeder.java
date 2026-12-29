package bankapp.data;

import bankapp.exception.BankNotFoundException;
import bankapp.exception.DuplicateBankException;
import bankapp.model.AccountType;
import bankapp.model.Bank;
import bankapp.service.AccountService;
import bankapp.service.BankService;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.BufferedReader;
import java.nio.charset.StandardCharsets;

public class CsvNioSeeder implements Seeder {
    private static final Logger logger = Logger.getLogger(DataSeeder.class.getName());

    private final BankService bankService;
    private final AccountService accountService;

    public CsvNioSeeder(BankService bankService, AccountService accountService) {
        this.bankService = bankService;
        this.accountService = accountService;
    }

    @Override
    public void seed(String filePath) {
        Map<String, Integer> bankCodeToId = new HashMap<>();

        List<String> lines;
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(filePath)) {
            if (is == null) {
                logger.severe("Could not find CSV resource (java.nio): " + filePath + " - skipping.");
                return;
            }
            lines = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8)).lines().toList();
        } catch (IOException e) {
            logger.severe("Could not read CSV resource (java.nio): " + filePath + " - skipping.");
            return;
        }

        lines.stream()
                .skip(1)
                .filter(line -> !line.isBlank())
                .forEach(line -> processLine(line, bankCodeToId));
    }

    private void processLine(String line, Map<String, Integer> bankCodeToId) {
        String[] fields = line.split(",");
        if (fields.length != 5) {
            logger.warning("Skipping malformed CSV row (expected 5 fields): " + line);
            return;
        }

        String bankName = fields[0].trim();
        String bankCode = fields[1].trim();
        String holderName = fields[2].trim();
        String rawType = fields[3].trim().toUpperCase();
        String rawBalance = fields[4].trim();

        if (bankName.isBlank() || bankCode.isBlank() || holderName.isBlank()) {
            logger.warning("Skipping row with blank required field: " + line);
            return;
        }

        AccountType type;
        try {
            type = AccountType.valueOf(rawType);
        } catch (IllegalArgumentException e) {
            logger.warning("Skipping row with invalid account type '" + rawType + "': " + line);
            return;
        }

        double balance;
        try {
            balance = Double.parseDouble(rawBalance);
        } catch (NumberFormatException e) {
            logger.warning("Skipping row with invalid balance '" + rawBalance + "': " + line);
            return;
        }

        if (balance < 0) {
            logger.warning("Skipping row with negative balance: " + line);
            return;
        }

        int bankId = getOrCreateBankId(bankName, bankCode, bankCodeToId);

        if (accountService.accountExists(bankId, holderName, type)) {
            logger.info("Account for " + holderName + " (" + type + ") already exists under bank " + bankCode + ", skipping.");
            return;
        }
        try {
            accountService.createAccount(bankId, holderName, type, balance);
            logger.info("Created account for " + holderName + " under bank " + bankCode);
        } catch (BankNotFoundException e) {
            logger.warning("Could not create account for bank " + bankCode + ": " + e.getMessage());
        }
    }

    private int getOrCreateBankId(String bankName, String bankCode, Map<String, Integer> bankCodeToId) {
        if (bankCodeToId.containsKey(bankCode)) {
            return bankCodeToId.get(bankCode);
        }

        try {
            Bank bank = bankService.createBank(bankName, bankCode);
            bankCodeToId.put(bankCode, bank.getId());
            return bank.getId();
        } catch (DuplicateBankException e) {
            Bank existing = bankService.findByBankCode(bankCode)
                    .orElseThrow(() -> new IllegalStateException("Bank reported as duplicate but not found: " + bankCode));
            bankCodeToId.put(bankCode, existing.getId());
            return existing.getId();
        }
    }
}