package org.example.atm.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Objects;
import java.util.Properties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Loads JDBC settings from {@code application.properties} and provides convenience helpers to open connections.
 */
public class DatabaseConfig {
    private static final Logger log = LoggerFactory.getLogger(DatabaseConfig.class);
    private final Properties properties = new Properties();

    public DatabaseConfig() {
        load("application.properties");
    }

    private void load(String fileName) {
        try (InputStream in = Thread.currentThread().getContextClassLoader().getResourceAsStream(fileName)) {
            if (in == null) {
                throw new IllegalStateException("Missing config file: " + fileName);
            }
            properties.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Unable to read " + fileName, e);
        }
    }

    public Connection getConnection() throws SQLException {
        String url = require("db.url");
        String user = require("db.username");
        String password = require("db.password");
        log.debug("Opening SQL Server connection to {}", url);
        return DriverManager.getConnection(url, user, password);
    }

    public String getSchema() {
        return properties.getProperty("db.schema", "dbo");
    }

    private String require(String key) {
        String value = properties.getProperty(key);
        if (Objects.isNull(value) || value.isBlank()) {
            throw new IllegalStateException("Missing property: " + key);
        }
        return value;
    }
}
