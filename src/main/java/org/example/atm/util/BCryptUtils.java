package org.example.atm.util;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Convenience helpers around BCrypt to keep hashing parameters centralized.
 */
public final class BCryptUtils {
    private static final int DEFAULT_COST = 12;

    private BCryptUtils() {
    }

    public static String hash(String rawSecret) {
        return BCrypt.hashpw(rawSecret, BCrypt.gensalt(DEFAULT_COST));
    }

    public static boolean matches(String rawSecret, String hashedSecret) {
        if (rawSecret == null || hashedSecret == null) {
            return false;
        }
        return BCrypt.checkpw(rawSecret, hashedSecret);
    }
}
