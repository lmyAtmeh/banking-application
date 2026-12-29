package bankapp.repository;

import bankapp.model.Account;
import bankapp.model.AccountType;

import java.util.List;
import java.util.Optional;

public class JdbcAccountRepository  implements AccountRepository {

    private static final JdbcRepository.RowMapper<Account> ACCOUNT_MAPPER = rs ->Account.builder()
            .id(rs.getInt("id"))
            .accountNumber(rs.getString("account_number"))
            .holderName(rs.getString("holder_name"))
            .type(AccountType.valueOf(rs.getString("type")))
            .balance(rs.getDouble("balance"))
            .bankId(rs.getInt("bank_id"))
            .build();

    private final JdbcRepository jdbcRepository;

    public JdbcAccountRepository(DatabaseConnection databaseConnection) {
        this.jdbcRepository = new JdbcRepository(databaseConnection);
    }
    @Override
    public Account save(Account account, int bankId) {
        String sql = "INSERT INTO accounts (bank_id, holder_name, type, balance, account_number) " +
                "VALUES (?, ?, ?, ?, ?) RETURNING id, account_number, holder_name, type, balance, bank_id";
        return jdbcRepository.insert(sql,
                stmt -> {
                    stmt.setInt(1, bankId);
                    stmt.setString(2, account.getHolderName());
                    stmt.setString(3, account.getType().name());
                    stmt.setDouble(4, account.getBalance());
                    stmt.setString(5, account.getAccountNumber());
                },
                ACCOUNT_MAPPER,
                "Error saving account");
    }

    @Override
    public List<Account> findByBankId(int bankId) {
        String sql = "SELECT id, account_number, holder_name, type, balance, bank_id FROM accounts WHERE bank_id = ?";
        return jdbcRepository.queryList(sql, stmt -> stmt.setInt(1, bankId), ACCOUNT_MAPPER, "Error listing accounts by bank");
    }

    @Override
    public List<Account> findAll(int limit, int offset) {
        String sql = "SELECT id, account_number, holder_name, type, balance, bank_id FROM accounts ORDER BY id LIMIT ? OFFSET ?";
        return jdbcRepository.queryList(sql,
                stmt -> {
                    stmt.setInt(1, limit);
                    stmt.setInt(2, offset);
                },
                ACCOUNT_MAPPER,
                "Error listing accounts");
    }

    @Override
    public Optional<Account> findById(Integer id) {
        String sql = "SELECT id, account_number, holder_name, type, balance, bank_id FROM accounts WHERE id = ?";
        return jdbcRepository.queryOne(sql, stmt -> stmt.setInt(1, id), ACCOUNT_MAPPER, "Error finding account");
    }

    @Override
    public Account update(Account account) {
        String sql = "UPDATE accounts SET holder_name = ?, type = ?, balance = ?, bank_id=? WHERE id = ? " +
                "RETURNING id, account_number, holder_name, type, balance, bank_id";
        return jdbcRepository.insert(sql,
                stmt -> {
                    stmt.setString(1, account.getHolderName());
                    stmt.setString(2, account.getType().name());
                    stmt.setDouble(3, account.getBalance());
                    stmt.setInt(4, account.getBankId());
                    stmt.setInt(5, account.getId());
                },
                ACCOUNT_MAPPER,
                "Error updating account");
    }

    @Override
    public void deleteById(Integer id) {
        String sql = "DELETE FROM accounts WHERE id = ?";
        jdbcRepository.executeUpdate(sql, stmt -> stmt.setInt(1, id), "Error deleting account");
    }
    @Override
    public int countByBankId(int bankId) {
        String sql = "SELECT COUNT(*) AS total FROM accounts WHERE bank_id = ?";
        return jdbcRepository.queryOne(sql,
                stmt -> stmt.setInt(1, bankId),
                rs -> rs.getInt("total"),
                "Error counting accounts for bank"
        ).orElse(0);
    }

}