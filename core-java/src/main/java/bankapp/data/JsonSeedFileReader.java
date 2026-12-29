package bankapp.data;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class JsonSeedFileReader {

    public List<BankSeedData> read(String resourcePath) {
        String content;
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(resourcePath)) {
            if (is == null) {
                System.out.println("Could not find seed data resource: " + resourcePath + " - skipping initial data load.");
                return List.of();
            }
            content = new String(is.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.out.println("Could not read seed data resource: " + resourcePath + " - skipping initial data load.");
            return List.of();
        }


        JSONArray banksJson = new JSONArray(content);
        List<BankSeedData> banks = new ArrayList<>();
        for (int i = 0; i < banksJson.length(); i++) {
            banks.add(toBankSeedData(banksJson.getJSONObject(i)));
        }
        return banks;
    }

    private BankSeedData toBankSeedData(JSONObject bankJson) {
        String name = bankJson.getString("name");
        String bankCode = bankJson.getString("bankCode");

        JSONArray accountsJson = bankJson.getJSONArray("accounts");
        List<AccountSeedData> accounts = new ArrayList<>();
        for (int i = 0; i < accountsJson.length(); i++) {
            accounts.add(toAccountSeedData(accountsJson.getJSONObject(i)));
        }

        return new BankSeedData(name, bankCode, accounts);
    }

    private AccountSeedData toAccountSeedData(JSONObject accountJson) {
        return new AccountSeedData(
                accountJson.getString("holderName"),
                accountJson.getString("type"),
                accountJson.getDouble("balance"));
    }
}