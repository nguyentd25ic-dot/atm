package org.example.atm.repository.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Set;
import org.example.atm.config.DatabaseConfig;
import org.example.atm.model.Role;
import org.example.atm.model.enums.RoleCode;
import org.example.atm.repository.RoleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RoleRepositoryImpl implements RoleRepository {
    private static final Logger log = LoggerFactory.getLogger(RoleRepositoryImpl.class);
    private final DatabaseConfig databaseConfig;

    public RoleRepositoryImpl(DatabaseConfig databaseConfig) {
        this.databaseConfig = databaseConfig;
    }

    @Override
    public Set<Role> findRolesForAccount(long accountId) {
        String sql = "SELECT r.id, r.code, r.name FROM " + databaseConfig.getSchema() + ".roles r " +
                "JOIN " + databaseConfig.getSchema() + ".account_roles ar ON ar.role_id = r.id WHERE ar.account_id = ?";
        Set<Role> roles = new HashSet<>();
        try (Connection connection = databaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, accountId);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    Role role = new Role();
                    role.setId(rs.getLong("id"));
                    role.setCode(RoleCode.valueOf(rs.getString("code")));
                    role.setName(rs.getString("name"));
                    roles.add(role);
                }
            }
        } catch (SQLException e) {
            log.error("Failed to fetch roles for account {}", accountId, e);
        }
        return roles;
    }
}
