package org.example.atm.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Simple wrapper that exposes Jakarta Mail properties sourced from {@code application.properties}.
 */
public class MailConfig {
    private final Properties properties = new Properties();

    public MailConfig() {
        try (InputStream in = Thread.currentThread().getContextClassLoader().getResourceAsStream("application.properties")) {
            if (in == null) {
                throw new IllegalStateException("Missing application.properties for mail configuration");
            }
            properties.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Unable to load mail settings", e);
        }
    }

    public Properties smtpProperties() {
        Properties copy = new Properties();
        copy.put("mail.smtp.auth", "true");
        copy.put("mail.smtp.starttls.enable", "true");
        copy.put("mail.smtp.host", properties.getProperty("mail.smtp.host", "smtp.gmail.com"));
        copy.put("mail.smtp.port", properties.getProperty("mail.smtp.port", "587"));
        return copy;
    }

    public String username() {
        return properties.getProperty("mail.username");
    }

    public String password() {
        return properties.getProperty("mail.password");
    }

    public String from() {
        return properties.getProperty("mail.from", username());
    }
}
