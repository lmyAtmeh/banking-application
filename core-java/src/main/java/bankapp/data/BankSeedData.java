package bankapp.data;

import java.util.List;

public record BankSeedData(String name, String bankCode, List<AccountSeedData> accounts) {
}