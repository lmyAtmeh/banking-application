package bankapp.repository;

import bankapp.model.Account;
import bankapp.model.AccountType;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class FileAccountRepository implements AccountRepository {

    private final Path filePath;
    private final Map<Integer, Account> accounts = new ConcurrentHashMap<>();

    public FileAccountRepository(String filePath) {
        this.filePath = Path.of(filePath);
        loadFromFile();
    }

    private void loadFromFile() {
        if (!Files.exists(filePath)) {
            return;
        }

        try {
            String content = Files.readString(filePath);
            if (content.isBlank()) {
                return;
            }

            JSONArray jsonArray = new JSONArray(content);
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject obj = jsonArray.getJSONObject(i);
                Account account = Account.builder()
                        .id(obj.getInt("id"))
                        .accountNumber(obj.getString("accountNumber"))
                        .holderName(obj.getString("holderName"))
                        .type(AccountType.valueOf(obj.getString("type")))
                        .balance(obj.getDouble("balance"))
                        .bankId(obj.getInt("bankId"))
                        .build();
                accounts.put(account.getId(), account);
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to load accounts from file: " + filePath, e);
        }
    }

    private void saveToFile() {
        JSONArray jsonArray = new JSONArray();

        for (Account account : accounts.values()) {
            JSONObject obj = new JSONObject();
            obj.put("id", account.getId());
            obj.put("accountNumber", account.getAccountNumber());
            obj.put("holderName", account.getHolderName());
            obj.put("type", account.getType().name());
            obj.put("balance", account.getBalance());
            obj.put("bankId", account.getBankId());
            jsonArray.put(obj);
        }

        try {
            Files.writeString(filePath, jsonArray.toString(2));
        } catch (IOException e) {
            throw new RuntimeException("Failed to save accounts to file: " + filePath, e);
        }
    }

    @Override
    public Account save(Account account, int bankId) {
        accounts.put(account.getId(), account);
        saveToFile();
        return account;
    }
    @Override
    public Optional<Account> findById(Integer id) {
        return Optional.ofNullable(accounts.get(id));
    }
    @Override
    public List<Account> findByBankId(int bankId) {
        return accounts.values().stream()
                .filter(account -> account.getBankId() == bankId)
                .collect(Collectors.toList());
    }
    @Override
    public List<Account> findAll(int limit, int offset) {
        return accounts.values().stream()
                .sorted((a, b) -> Integer.compare(a.getId(), b.getId()))
                .skip(offset)
                .limit(limit)
                .collect(Collectors.toList());
    }
    @Override
    public Account update(Account account) {
        accounts.put(account.getId(), account);
        saveToFile();
        return account;
    }
    @Override
    public void deleteById(Integer id) {
        accounts.remove(id);
        saveToFile();
    }
    @Override
    public int countByBankId(int bankId) {
        return (int) accounts.values().stream()
                .filter(account -> account.getBankId() == bankId)
                .count();
    }

}