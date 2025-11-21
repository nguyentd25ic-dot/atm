package org.example.atm.repository.impl;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.example.atm.config.DatabaseConfig;
import org.example.atm.dto.TransactionFilter;
import org.example.atm.model.Transaction;
import org.example.atm.model.enums.TransactionStatus;
import org.example.atm.model.enums.TransactionType;
import org.example.atm.repository.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TransactionRepositoryImpl implements TransactionRepository {
    private static final Logger log = LoggerFactory.getLogger(TransactionRepositoryImpl.class);
    private final DatabaseConfig databaseConfig;

    public TransactionRepositoryImpl(DatabaseConfig databaseConfig) {
        this.databaseConfig = databaseConfig;
    }

    @Override
    public Transaction save(Transaction tx) {
        String sql = "INSERT INTO " + databaseConfig.getSchema() + ".transactions " +
                "(account_id, type, amount, balance_snapshot, status, message, created_at) " +
                "OUTPUT INSERTED.id VALUES (?, ?, ?, ?, ?, ?, SYSDATETIMEOFFSET())";
        try (Connection connection = databaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, tx.getAccountId());
            statement.setString(2, tx.getType().name());
            statement.setBigDecimal(3, tx.getAmount());
            statement.setBigDecimal(4, tx.getBalanceSnapshot());
            statement.setString(5, tx.getStatus().name());
            statement.setString(6, tx.getMessage());
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    tx.setId(rs.getLong(1));
                }
            }
        } catch (SQLException e) {
            log.error("Failed to store transaction", e);
            throw new IllegalStateException("Transaction persistence failed", e);
        }
        return tx;
    }

    @Override
    public List<Transaction> search(long accountId, TransactionFilter filter) {
        StringBuilder sql = new StringBuilder("SELECT id, account_id, type, amount, balance_snapshot, status, message, created_at " +
                "FROM " + databaseConfig.getSchema() + ".transactions WHERE account_id = ?");
        List<Object> params = new ArrayList<>();
        params.add(accountId);
        if (filter.getFrom() != null) {
            sql.append(" AND created_at >= ?");
            params.add(Timestamp.from(filter.getFrom()));
        }
        if (filter.getTo() != null) {
            sql.append(" AND created_at <= ?");
            params.add(Timestamp.from(filter.getTo()));
        }
        if (filter.getType() != null) {
            sql.append(" AND type = ?");
            params.add(filter.getType().name());
        }
        sql.append(" ORDER BY created_at DESC");

        List<Transaction> transactions = new ArrayList<>();
        try (Connection connection = databaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                Object value = params.get(i);
                if (value instanceof Timestamp timestamp) {
                    statement.setTimestamp(i + 1, timestamp);
                } else if (value instanceof BigDecimal bigDecimal) {
                    statement.setBigDecimal(i + 1, bigDecimal);
                } else if (value instanceof Instant instant) {
                    statement.setTimestamp(i + 1, Timestamp.from(instant));
                } else {
                    statement.setObject(i + 1, value);
                }
            }
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    transactions.add(mapTransaction(rs));
                }
            }
        } catch (SQLException e) {
            log.error("Failed to query transactions", e);
        }
        return transactions;
    }

    private Transaction mapTransaction(ResultSet rs) throws SQLException {
        Transaction tx = new Transaction();
        tx.setId(rs.getLong("id"));
        tx.setAccountId(rs.getLong("account_id"));
        tx.setType(TransactionType.valueOf(rs.getString("type")));
        tx.setAmount(rs.getBigDecimal("amount"));
        tx.setBalanceSnapshot(rs.getBigDecimal("balance_snapshot"));
        tx.setStatus(TransactionStatus.valueOf(rs.getString("status")));
        tx.setMessage(rs.getString("message"));
        Timestamp created = rs.getTimestamp("created_at");
        tx.setCreatedAt(created == null ? null : created.toInstant());
        return tx;
    }
}
