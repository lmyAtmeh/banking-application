package bankapp.repository;

import bankapp.exception.DatabaseConnectionException;

import java.sql.Connection;
import java.sql.SQLException;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

public class DatabaseConnection {
    private final HikariDataSource dataSource;

    public DatabaseConnection(String url, String user, String password) {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(url);
        config.setUsername(user);
        config.setPassword(password);
        config.setMaximumPoolSize(10);
        this.dataSource = new HikariDataSource(config);
    }

    public Connection get() {
        try {
            return dataSource.getConnection();
        } catch (SQLException e) {
            throw new DatabaseConnectionException(
                    "Unable to connect to the database. Please check your connection and try again.", e);
        }
    }

    public void close() {
        dataSource.close();
    }
}