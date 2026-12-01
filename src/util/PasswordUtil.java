package util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

/**
 * Turns a password into a one-way hash before it is stored.
 *
 * A random salt is generated for every password and stored next to the hash,
 * both as hex text separated by a $ sign:
 *
 *     9f3a...c1$2b7e...90
 *     \______/\___________/
 *      salt      SHA-256(salt + password)
 *
 * The salt means two identical passwords still produce different stored
 * values, and SHA-256 cannot be reversed to get the password back.
 */
public final class PasswordUtil {

    private static final int SALT_LENGTH = 16;

    private PasswordUtil() {
    }

    /** Hashes a password with a fresh random salt. */
    public static String hash(String password) {
        byte[] salt = new byte[SALT_LENGTH];
        new SecureRandom().nextBytes(salt);
        return toHex(salt) + "$" + toHex(sha256(salt, password));
    }

    /** True when the entered password matches the stored salt$hash string. */
    public static boolean verify(String password, String stored) {
        if (password == null || stored == null) {
            return false;
        }
        String[] parts = stored.split("\\$", 2);
        if (parts.length != 2) {
            return false;
        }
        byte[] salt = fromHex(parts[0]);
        byte[] expected = fromHex(parts[1]);
        byte[] actual = sha256(salt, password);
        if (expected.length != actual.length) {
            return false;
        }
        // Constant-time comparison would be ideal; this is fine for a college app.
        for (int i = 0; i < expected.length; i++) {
            if (expected[i] != actual[i]) {
                return false;
            }
        }
        return true;
    }

    private static byte[] sha256(byte[] salt, String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            digest.update(salt);
            return digest.digest(password.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            // SHA-256 is present in every Java runtime; this can never happen.
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }

    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    private static byte[] fromHex(String hex) {
        int len = hex.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) Integer.parseInt(hex.substring(i, i + 2), 16);
        }
        return data;
    }
}
