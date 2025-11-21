package org.example.atm.repository.impl;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.example.atm.config.DatabaseConfig;
import org.example.atm.model.Account;
import org.example.atm.model.enums.AccountStatus;
import org.example.atm.repository.AccountRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AccountRepositoryImpl implements AccountRepository {
    private static final Logger log = LoggerFactory.getLogger(AccountRepositoryImpl.class);
    private final DatabaseConfig databaseConfig;

    public AccountRepositoryImpl(DatabaseConfig databaseConfig) {
        this.databaseConfig = databaseConfig;
    }

    

    @Override
    public Optional<Account> findByUsername(String username) {
        String sql = "SELECT id, username, email, hashed_password, hashed_pin, balance, status, created_at, updated_at " +
                "FROM " + databaseConfig.getSchema() + ".accounts WHERE username = ?";
        return queryForAccount(sql, username);
    }

    @Override
    public Optional<Account> findByEmail(String email) {
        String sql = "SELECT id, username, email, hashed_password, hashed_pin, balance, status, created_at, updated_at " +
                "FROM " + databaseConfig.getSchema() + ".accounts WHERE email = ?";
        return queryForAccount(sql, email);
    }

    @Override
    public List<Account> findAll() {
        String sql = "SELECT id, username, email, hashed_password, hashed_pin, balance, status, created_at, updated_at " +
                "FROM " + databaseConfig.getSchema() + ".accounts";
        List<Account> results = new ArrayList<>();
        try (Connection connection = databaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                results.add(mapAccount(rs));
            }
        } catch (SQLException e) {
            log.error("Failed to list accounts", e);
        }
        return results;
    }

    @Override
    public Account save(Account account) {
        String sql = "INSERT INTO " + databaseConfig.getSchema() + ".accounts " +
                "(username, email, hashed_password, hashed_pin, balance, status, created_at, updated_at) " +
                "OUTPUT INSERTED.id VALUES (?, ?, ?, ?, ?, ?, SYSDATETIMEOFFSET(), SYSDATETIMEOFFSET())";
        try (Connection connection = databaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, account.getUsername());
            statement.setString(2, account.getEmail());
            statement.setString(3, account.getHashedPassword());
            statement.setString(4, account.getHashedPin());
            statement.setBigDecimal(5, account.getBalance());
            statement.setString(6, account.getStatus().name());
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    account.setId(rs.getLong(1));
                }
            }
        } catch (SQLException e) {
            log.error("Unable to save account {}", account.getUsername(), e);
            throw new IllegalStateException("Failed to save account", e);
        }
        return account;
    }

    @Override
    public void update(Account account) {
        String sql = "UPDATE " + databaseConfig.getSchema() + ".accounts SET email = ?, hashed_password = ?, hashed_pin = ?, " +
                "balance = ?, status = ?, updated_at = SYSDATETIMEOFFSET() WHERE id = ?";
        try (Connection connection = databaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, account.getEmail());
            statement.setString(2, account.getHashedPassword());
            statement.setString(3, account.getHashedPin());
            statement.setBigDecimal(4, account.getBalance());
            statement.setString(5, account.getStatus().name());
            statement.setLong(6, account.getId());
            statement.executeUpdate();
        } catch (SQLException e) {
            log.error("Unable to update account {}", account.getId(), e);
        }
    }

    @Override
    public void updateBalance(long accountId, BigDecimal newBalance) {
        String sql = "UPDATE " + databaseConfig.getSchema() + ".accounts SET balance = ?, updated_at = SYSDATETIMEOFFSET() WHERE id = ?";
        try (Connection connection = databaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBigDecimal(1, newBalance);
            statement.setLong(2, accountId);
            statement.executeUpdate();
        } catch (SQLException e) {
            log.error("Failed to update balance for account {}", accountId, e);
            throw new IllegalStateException("Balance update failed", e);
        }
    }

    private Optional<Account> queryForAccount(String sql, String value) {
        try (Connection connection = databaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, value);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapAccount(rs));
                }
            }
        } catch (SQLException e) {
            log.error("Query failed", e);
        }
        return Optional.empty();
    }

    private Account mapAccount(ResultSet rs) throws SQLException {
        Account account = new Account();
        account.setId(rs.getLong("id"));
        account.setUsername(rs.getString("username"));
        account.setEmail(rs.getString("email"));
        account.setHashedPassword(rs.getString("hashed_password"));
        account.setHashedPin(rs.getString("hashed_pin"));
        account.setBalance(rs.getBigDecimal("balance"));
        account.setStatus(AccountStatus.valueOf(rs.getString("status")));
        Timestamp created = rs.getTimestamp("created_at");
        Timestamp updated = rs.getTimestamp("updated_at");
        account.setCreatedAt(created == null ? null : created.toInstant());
        account.setUpdatedAt(updated == null ? null : updated.toInstant());
        return account;
    }
}
