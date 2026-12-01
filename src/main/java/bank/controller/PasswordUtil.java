package bank.controller;

import bank.model.BankException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/** SHA-256 hashing so plain-text passwords are never stored (security requirement). */
final class PasswordUtil {
    private PasswordUtil() {}

    static String hash(String password) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(password.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new BankException("Hashing unavailable", e);
        }
    }
}
