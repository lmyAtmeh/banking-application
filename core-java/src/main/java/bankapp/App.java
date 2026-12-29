package bankapp;

import bankapp.exception.BankNotFoundException;
import bankapp.model.Account;
import bankapp.model.AccountType;
import bankapp.model.Bank;
import bankapp.io.IO;
import bankapp.service.AccountService;
import bankapp.service.BankService;
import bankapp.exception.DuplicateBankException;
import bankapp.exception.DatabaseConnectionException;
import bankapp.exception.BankHasAccountsException;
import bankapp.exception.AccountNotFoundException;
import bankapp.exception.InvalidBankNameException;
import bankapp.exception.InsufficientFundsException;

import java.util.List;
import java.util.Optional;
import java.util.Arrays;

public class App {

    private final BankService bankService;
    private final AccountService accountService;
    private final IO io;

    public App(BankService bankService, AccountService accountService, IO io) {
        this.bankService = bankService;
        this.accountService = accountService;
        this.io = io;
    }

    public void start() {
        io.printLine("=== Bank & Account Management ===");

        boolean running = true;
        while (running) {
            printMenu();
            String input = io.readLine("Choose an option: ").trim();
            Optional<MenuOption> choice = MenuOption.fromCode(input);

            if (choice.isEmpty()) {
                io.printLine("Invalid option, try again.");
                continue;
            }

            switch (choice.get()) {
                case CREATE_BANK -> createBank();
                case LIST_BANKS -> listBanks();
                case CREATE_ACCOUNT -> createAccount();
                case LIST_ACCOUNTS -> listAccounts();
                case UPDATE_BANK -> updateBank();
                case DELETE_BANK -> deleteBank();
                case UPDATE_ACCOUNT -> updateAccount();
                case DELETE_ACCOUNT -> deleteAccount();
                case TRANSFER_MONEY -> transferMoney();
                case EXIT -> {
                    running = false;
                    io.printLine("Goodbye.");
                }
            }
        }
        io.close();
    }

    private void printMenu() {
        io.printLine();
        Arrays.stream(MenuOption.values())
                .map(option -> option.getCode() + ") " + option.getLabel())
                .forEach(io::printLine);
    }

    private void createBank() {
        String name = io.readLine("Bank name: ");
        String bankCode = io.readLine("Bank code (unique): ");
        try {
            Bank bank = bankService.createBank(name, bankCode);
            io.printLine("Created bank: " + bank);
        } catch (InvalidBankNameException | DuplicateBankException | DatabaseConnectionException e) {
            io.printLine("Error: " + e.getMessage());
        }
    }

    private void listBanks() {
        try {
            List<Bank> banks = bankService.listBanks();
            if (banks.isEmpty()) {
                io.printLine("No banks yet.");
                return;
            }
            banks.stream()
                    .map(Bank::toString)
                    .forEach(io::printLine);
        } catch (DatabaseConnectionException e) {
            io.printLine("Error: " + e.getMessage());
        }
    }

    private void createAccount() {
        try {
            List<Bank> banks = bankService.listBanks();
            if (banks.isEmpty()) {
                io.printLine("Create a bank first.");
                return;
            }

            listBanks();
            int bankId = io.readInt("Bank id: ");
            String holder = io.readLine("Account holder name: ");
            String typeInput = io.readLine("Account type (SAVINGS/CHECKING): ").trim().toUpperCase();
            double balance = io.readDouble("Initial balance: ");

            AccountType type = AccountType.valueOf(typeInput);
            Account account = accountService.createAccount(bankId, holder, type, balance);
            io.printLine("Created account: " + account);
        } catch (IllegalArgumentException e) {
            io.printLine("Error: invalid input - " + e.getMessage());
        } catch (BankNotFoundException e) {
            io.printLine("Error: " + e.getMessage());
        } catch (DatabaseConnectionException e) {
            io.printLine("Error: " + e.getMessage());
        }
    }

    private static final int PAGE_SIZE = 5;

    private void listAccounts() {
        try {
            List<Bank> banks = bankService.listBanks();
            if (banks.isEmpty()) {
                io.printLine("No banks yet.");
                return;
            }

            String input = io.readLine("Bank id (leave empty to list all accounts): ").trim();

            if (input.isEmpty()) {
                listAllAccountsPaged();
            } else {
                int bankId = Integer.parseInt(input);
                List<Account> accounts = accountService.listAccounts(bankId);
                printAccounts(accounts);
            }
        } catch (BankNotFoundException e) {
            io.printLine("Error: " + e.getMessage());
        } catch (DatabaseConnectionException e) {
            io.printLine("Error: " + e.getMessage());
        }
    }

    private void listAllAccountsPaged() {
        int page = 1;
        while (true) {
            List<Account> accounts = accountService.listAllAccounts(page, PAGE_SIZE);

            if (accounts.isEmpty()) {
                if (page == 1) {
                    io.printLine("No accounts found.");
                } else {
                    io.printLine("No more accounts.");
                }
                return;
            }

            io.printLine("-- Page " + page + " --");
            printAccounts(accounts);

            if (accounts.size() < PAGE_SIZE) {
                return; // last page reached
            }

            String more = io.readLine("Show next page? (y/n): ").trim().toLowerCase();
            if (!more.equals("y")) {
                return;
            }
            page++;
        }
    }

    private void printAccounts(List<Account> accounts) {
        if (accounts.isEmpty()) {
            io.printLine("No accounts found.");
        } else {
            accounts.stream()
                    .map(Account::toString)
                    .forEach(io::printLine);
        }
    }

    private void updateBank() {
        listBanks();
        int bankId = io.readInt("Bank id to update: ");
        String newName = io.readLine("New bank name: ");
        String newBankCode = io.readLine("New bank code: ");
        try {
            Bank bank = bankService.updateBank(bankId, newName, newBankCode);
            io.printLine("Updated bank: " + bank);
        } catch (BankNotFoundException | InvalidBankNameException e) {
            io.printLine("Error: " + e.getMessage());
        }
    }

    private void deleteBank() {
        listBanks();
        int bankId = io.readInt("Bank id to delete: ");
        try {
            bankService.deleteBank(bankId);
            io.printLine("Deleted bank " + bankId + ".");
        } catch (BankNotFoundException | BankHasAccountsException e) {
            io.printLine("Error: " + e.getMessage());
        }
    }

    private void updateAccount() {
        int accountId = io.readInt("Account id to update: ");
        String holder = io.readLine("New holder name: ");
        String typeInput = io.readLine("New account type (SAVINGS/CHECKING): ").trim().toUpperCase();
        double balance = io.readDouble("New balance: ");
        try {
            AccountType type = AccountType.valueOf(typeInput);
            Account account = accountService.updateAccount(accountId, holder, type, balance);
            io.printLine("Updated account: " + account);
        } catch (IllegalArgumentException e) {
            io.printLine("Error: invalid input - " + e.getMessage());
        } catch (AccountNotFoundException e) {
            io.printLine("Error: " + e.getMessage());
        }
    }

    private void deleteAccount() {
        int accountId = io.readInt("Account id to delete: ");
        try {
            accountService.deleteAccount(accountId);
            io.printLine("Deleted account " + accountId + ".");
        } catch (AccountNotFoundException e) {
            io.printLine("Error: " + e.getMessage());
        }
    }

    private void transferMoney() {
        int fromAccountId = io.readInt("From account id: ");
        int toAccountId = io.readInt("To account id: ");
        double amount = io.readDouble("Amount to transfer: ");
        try {
            accountService.transfer(fromAccountId, toAccountId, amount);
            io.printLine("Transferred " + amount + " from account " + fromAccountId + " to account " + toAccountId + ".");
        } catch (IllegalArgumentException e) {
            io.printLine("Error: invalid input - " + e.getMessage());
        } catch (AccountNotFoundException | InsufficientFundsException e) {
            io.printLine("Error: " + e.getMessage());
        }
    }
}