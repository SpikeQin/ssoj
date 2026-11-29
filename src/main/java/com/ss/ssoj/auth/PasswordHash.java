package com.ss.ssoj.auth;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

/** Encoded credentials fit the existing VARCHAR(100) column. */
public final class PasswordHash {
    private static final int ITERATIONS = 600_000;
    private static final int SALT_BYTES = 16;
    private static final int KEY_BYTES = 32;
    // Longer than the application's 20-character limit for legacy passwords.
    private static final String SCHEME = "$ssoj$pbkdf2-sha256$v";
    private static final String PREFIX = SCHEME + "1$" + ITERATIONS + "$";
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final Base64.Encoder ENCODER = Base64.getEncoder().withoutPadding();

    private PasswordHash() {}

    public static String encode(String password) {
        byte[] salt = new byte[SALT_BYTES];
        RANDOM.nextBytes(salt);
        return PREFIX + ENCODER.encodeToString(salt) + "$" + ENCODER.encodeToString(derive(password, salt));
    }

    public static boolean isLegacy(String stored) {
        return stored != null && !stored.startsWith(SCHEME);
    }

    public static boolean matches(String password, String stored) {
        if (password == null || stored == null) return false;
        if (isLegacy(stored)) return password.equals(stored);
        if (!stored.startsWith(PREFIX)) return false;
        String[] fields = stored.substring(PREFIX.length()).split("\\$", -1);
        if (fields.length != 2) return false;
        try {
            byte[] salt = Base64.getDecoder().decode(fields[0]);
            byte[] expected = Base64.getDecoder().decode(fields[1]);
            return salt.length == SALT_BYTES && expected.length == KEY_BYTES
                    && MessageDigest.isEqual(expected, derive(password, salt));
        } catch (IllegalArgumentException invalidEncoding) {
            return false;
        }
    }

    private static byte[] derive(String password, byte[] salt) {
        char[] chars = password.toCharArray();
        PBEKeySpec key = new PBEKeySpec(chars, salt, ITERATIONS, KEY_BYTES * Byte.SIZE);
        Arrays.fill(chars, '\0');
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(key).getEncoded();
        } catch (GeneralSecurityException unavailable) {
            throw new IllegalStateException("PBKDF2WithHmacSHA256 unavailable", unavailable);
        } finally {
            key.clearPassword();
        }
    }
}
