package bankapp.model;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class Bank {
    /*
    //synchronized
    private static int nextId = 1;

    private static synchronized int generateNextId() {
        return nextId++;
    }
    */

    private static final AtomicInteger nextId = new AtomicInteger(1);

    private final int id;
    private final String name;
    private final String bankCode;
    private final List<Account> accounts;

    private Bank(Builder builder) {
        boolean isNewBank = builder.id == null;
        //this.id = isNewBank ? generateNextId() : builder.id;
        this.id = isNewBank ? nextId.getAndIncrement() : builder.id;
        this.name = builder.name;
        this.bankCode = builder.bankCode;
        this.accounts = new ArrayList<>();
    }

    public static Builder builder() {
        return new Builder();
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getBankCode() {
        return bankCode;
    }

    public void addAccount(Account account) {
        accounts.add(account);
    }

    public List<Account> getAccounts() {
        return accounts;
    }

    @Override
    public String toString() {
        return "Bank #" + id + " - " + bankCode + " - " + name;
    }

    public static class Builder {
        private Integer id;
        private String name;
        private String bankCode;

        private Builder() {
        }

        public Builder id(int id) {
            this.id = id;
            return this;
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder bankCode(String bankCode) {
            this.bankCode = bankCode;
            return this;
        }

        public Bank build() {
            if (name == null) {
                throw new IllegalStateException("name is required");
            }
            if (bankCode == null) {
                throw new IllegalStateException("bankCode is required");
            }
            return new Bank(this);
        }
    }
}