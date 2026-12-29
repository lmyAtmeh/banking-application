package bankapp.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcRepository {

    public final DatabaseConnection databaseConnection;

    public JdbcRepository(DatabaseConnection databaseConnection) {
        this.databaseConnection = databaseConnection;
    }

    //to fill in the ?'s
    public interface StatementBinder {
        void bind(PreparedStatement stmt) throws SQLException;
    }

    //turns one row into  Java object
    public interface RowMapper<T> {
        T map(ResultSet rs) throws SQLException;
    }

    //for queries that return a LIST of results EX:SELECT *
    public <T> List<T> queryList(String sql, StatementBinder binder, RowMapper<T> mapper, String errorMessage) {
        List<T> results = new ArrayList<>();
        try (Connection conn = databaseConnection.get();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            binder.bind(stmt);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                results.add(mapper.map(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(errorMessage, e);
        }
        return results;
    }

    //for queries that return only one  result
    public <T> Optional<T> queryOne(String sql, StatementBinder binder, RowMapper<T> mapper, String errorMessage) {
        try (Connection conn = databaseConnection.get();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            binder.bind(stmt);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return Optional.of(mapper.map(rs));
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new RuntimeException(errorMessage, e);
        }
    }


    public <T> T insert(String sql, StatementBinder binder, RowMapper<T> mapper, String errorMessage) {
        try (Connection conn = databaseConnection.get();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            binder.bind(stmt);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return mapper.map(rs);
            }
            throw new RuntimeException("Insert failed, no result returned");
        } catch (SQLException e) {
            throw new RuntimeException(errorMessage, e);
        }
    }

    public void executeUpdate(String sql, StatementBinder binder, String errorMessage) {
        try (Connection conn = databaseConnection.get();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            binder.bind(stmt);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(errorMessage, e);
        }
    }
}