package org.example.atm.util;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.HexFormat;

/**
 * Generates short-lived numeric OTP codes and tokens for email delivery.
 */
public final class OtpGenerator {
    private static final SecureRandom RANDOM = new SecureRandom();

    private OtpGenerator() {
    }

    public static String numericCode(int digits) {
        int bound = (int) Math.pow(10, digits) - 1;
        int min = (int) Math.pow(10, digits - 1);
        int value = RANDOM.nextInt(bound - min) + min;
        return Integer.toString(value);
    }

    public static String reference() {
        return HexFormat.of().formatHex((Instant.now().toString() + RANDOM.nextLong()).getBytes());
    }
}
