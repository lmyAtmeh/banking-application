package bankapp.config;

import bankapp.repository.AccountRepository;
import bankapp.repository.BankRepository;
import bankapp.repository.DatabaseConnection;
import bankapp.repository.JdbcAccountRepository;
import bankapp.repository.JdbcBankRepository;
import bankapp.service.AccountService;
import bankapp.service.BankService;

public final class AppContext {

    private static AppContext instance;

    private final DatabaseConnection databaseConnection;
    private final BankRepository bankRepository;
    private final AccountRepository accountRepository;
    private final BankService bankService;
    private final AccountService accountService;

    private AppContext(AppConfig config) {
        this.databaseConnection = new DatabaseConnection(config.dbUrl(), config.dbUser(), config.dbPassword());
        this.bankRepository = new JdbcBankRepository(databaseConnection);
        this.accountRepository = new JdbcAccountRepository(databaseConnection);
        this.bankService = new BankService(bankRepository, accountRepository);
        this.accountService = new AccountService(bankService, accountRepository);
    }

    public static synchronized AppContext getInstance(AppConfig config) {
        if (instance == null) {
            instance = new AppContext(config);
        }
        return instance;
    }

    public BankService bankService() {
        return bankService;
    }

    public AccountService accountService() {
        return accountService;
    }
    public DatabaseConnection databaseConnection() {
        return databaseConnection;
    }
}