package bankapp.data;

import bankapp.exception.BankNotFoundException;
import bankapp.exception.DuplicateBankException;
import bankapp.model.AccountType;
import bankapp.service.AccountService;
import bankapp.service.BankService;

import java.util.Optional;
import java.util.logging.Logger;
import java.util.List;


public class DataSeeder implements Seeder {
    private static final Logger logger = Logger.getLogger(DataSeeder.class.getName());

    private final BankService bankService;
    private final AccountService accountService;
    private final JsonSeedFileReader reader;

    public DataSeeder(BankService bankService, AccountService accountService, JsonSeedFileReader reader) {
        this.bankService = bankService;
        this.accountService = accountService;
        this.reader = reader;
    }

    @Override
    public void seed(String filePath) {
        List<BankSeedData> banks = reader.read(filePath);
        banks.forEach(this::seedOneBank);
    }

    private void seedOneBank(BankSeedData bankSeedData) {
        Optional<Integer> bankId = createBankIfNotExists(bankSeedData);

        bankId.ifPresentOrElse(
                id -> bankSeedData.accounts().forEach(accountSeedData -> seedOneAccount(accountSeedData, id)),
                () -> logger.info("Bank " + bankSeedData.bankCode() + " already exists, skipping.")
        );
    }

    private Optional<Integer> createBankIfNotExists(BankSeedData bankSeedData) {
        try {
            int bankId = bankService.createBank(bankSeedData.name(), bankSeedData.bankCode()).getId();
            return Optional.of(bankId);
        } catch (DuplicateBankException e) {
            return Optional.empty();
        }
    }

    private void seedOneAccount(AccountSeedData accountSeedData, int bankId) {
        AccountType type = AccountType.valueOf(accountSeedData.type());

        if (accountService.accountExists(bankId, accountSeedData.holderName(), type)) {
            logger.info("Account for " + accountSeedData.holderName() + " already exists under bank id " + bankId + ", skipping.");
            return;
        }

        try {
            accountService.createAccount(bankId, accountSeedData.holderName(), type, accountSeedData.balance());
            logger.info("Created account for " + accountSeedData.holderName() + " under bank id " + bankId);
        } catch (BankNotFoundException e) {
            logger.warning("Could not create account for bank id " + bankId + ": " + e.getMessage());
        }
    }
}