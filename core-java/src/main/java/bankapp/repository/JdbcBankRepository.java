package bankapp.repository;

import bankapp.model.Bank;

import java.util.List;
import java.util.Optional;

public class JdbcBankRepository implements BankRepository {

    private static final JdbcRepository.RowMapper<Bank> BANK_MAPPER =
            rs -> Bank.builder()
                    .id(rs.getInt("id"))
                    .name(rs.getString("name"))
                    .bankCode(rs.getString("bank_code"))
                    .build();
    private final JdbcRepository jdbcRepository;

    public JdbcBankRepository(DatabaseConnection databaseConnection) {
        this.jdbcRepository = new JdbcRepository(databaseConnection);
    }

    @Override
    public Bank save(Bank bank) {
        String sql = "INSERT INTO banks (name, bank_code) VALUES (?, ?) RETURNING id, name, bank_code";
        return jdbcRepository.insert(sql,
                stmt -> {
                    stmt.setString(1, bank.getName());
                    stmt.setString(2, bank.getBankCode());
                },
                BANK_MAPPER,
                "Error saving bank");
    }

    @Override
    public Optional<Bank> findById(Integer id) {
        String sql = "SELECT id, name, bank_code FROM banks WHERE id = ?";
        return jdbcRepository.queryOne(sql, stmt -> stmt.setInt(1, id), BANK_MAPPER, "Error finding bank");
    }

    @Override
    public Optional<Bank> findByBankCode(String bankCode) {
        String sql = "SELECT id, name, bank_code FROM banks WHERE bank_code = ?";
        return jdbcRepository.queryOne(sql, stmt -> stmt.setString(1, bankCode), BANK_MAPPER, "Error finding bank by code");
    }

    @Override
    public List<Bank> findAll() {
        String sql = "SELECT id, name, bank_code FROM banks";
        return jdbcRepository.queryList(sql, stmt -> {
        }, BANK_MAPPER, "Error listing banks");
    }

    @Override
    public Bank update(Bank bank) {
        String sql = "UPDATE banks SET name = ?, bank_code = ? WHERE id = ? RETURNING id, name, bank_code";
        return jdbcRepository.insert(sql,
                stmt -> {
                    stmt.setString(1, bank.getName());
                    stmt.setString(2, bank.getBankCode());
                    stmt.setInt(3, bank.getId());
                },
                BANK_MAPPER,
                "Error updating bank");
    }

    @Override
    public void deleteById(Integer id) {
        String sql = "DELETE FROM banks WHERE id = ?";
        jdbcRepository.executeUpdate(sql, stmt -> stmt.setInt(1, id), "Error deleting bank");
    }

}