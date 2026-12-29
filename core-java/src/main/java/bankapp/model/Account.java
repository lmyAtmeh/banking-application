package bankapp.model;

import java.util.UUID;

public class Account {
    private static int nextId = 1;
    private final int bankId;
    private final int id;
    private final String accountNumber;
    private final String holderName;
    private final AccountType type;
    private double balance;

    private Account(Builder builder) {
        boolean isNewAccount = builder.id == null;
        this.id = isNewAccount ? nextId++ : builder.id;
        this.accountNumber = isNewAccount ? generateAccountNumber() : builder.accountNumber;
        this.holderName = builder.holderName;
        this.type = builder.type;
        this.balance = builder.balance;
        this.bankId = builder.bankId;
    }

    private static String generateAccountNumber() {
        return "ACC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    public static Builder builder() {
        return new Builder();
    }

    public int getBankId() {
        return bankId;
    }

    public int getId() {
        return id;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getHolderName() {
        return holderName;
    }

    public AccountType getType() {
        return type;
    }

    public double getBalance() {
        return balance;
    }

    @Override
    public String toString() {
        return "Account #" + id + " - " + accountNumber + " - " + holderName + " - " + type + " - balance: " + balance;
    }

    public static class Builder {
        private Integer id;
        private String accountNumber;
        private String holderName;
        private AccountType type;
        private double balance;
        private int bankId;

        private Builder() {
        }

        public Builder id(int id) {
            this.id = id;
            return this;
        }

        public Builder accountNumber(String accountNumber) {
            this.accountNumber = accountNumber;
            return this;
        }

        public Builder holderName(String holderName) {
            this.holderName = holderName;
            return this;
        }

        public Builder type(AccountType type) {
            this.type = type;
            return this;
        }

        public Builder balance(double balance) {
            this.balance = balance;
            return this;
        }

        public Builder bankId(int bankId) {
            this.bankId = bankId;
            return this;
        }

        public Account build() {
            if (holderName == null) {
                throw new IllegalStateException("holderName is required");
            }
            if (type == null) {
                throw new IllegalStateException("type is required");
            }
            if ((id == null) != (accountNumber == null)) {
                throw new IllegalStateException("id and accountNumber must both be set or both left unset");
            }
            return new Account(this);
        }
    }
}