package org.example.atm.util;

/**
 * Very small helper for building OTP emails.
 */
public final class MailTemplateBuilder {
    private MailTemplateBuilder() {
    }

    public static String otpBody(String username, String code) {
        String greeting = username == null || username.isBlank() ? "Xin chào" : "Xin chào " + username;
        return greeting + ",\n\n" +
                "Mã OTP của bạn là: " + code + "\n" +
                "Mã chỉ có hiệu lực trong 5 phút. Đừng chia sẻ cho bất kỳ ai.\n\n" +
                "Trân trọng,\nATM Simulator";
    }
}
