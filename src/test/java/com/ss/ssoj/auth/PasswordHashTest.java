package com.ss.ssoj.auth;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordHashTest {
    // Independent PBKDF2-HMAC-SHA256 vector with salt bytes 00 through 0f.
    private static final String VECTOR = "$ssoj$pbkdf2-sha256$v1$600000$"
            + "AAECAwQFBgcICQoLDA0ODw$zkzzWeFegjHBrPyrLW3ocWBjzDqVOqkwJVJpwo1grLo";

    @Test
    void verifiesKnownFormatAndRejectsTheEncodedValueAsAPassword() {
        assertTrue(PasswordHash.matches("sample-test-only", VECTOR));
        assertFalse(PasswordHash.matches("different", VECTOR));
        assertFalse(PasswordHash.matches(VECTOR, VECTOR));
    }

    @Test
    void usesAFreshSaltAndFitsTheExistingColumn() {
        String password = " 测试口令🔒 ";
        String first = PasswordHash.encode(password);
        String second = PasswordHash.encode(password);
        assertNotEquals(first, second);
        assertTrue(first.length() <= 100);
        assertFalse(PasswordHash.isLegacy(first));
        assertTrue(PasswordHash.matches(password, first));
        assertTrue(PasswordHash.matches(password, second));
        assertFalse(PasswordHash.matches(password.trim(), first));
    }

    @Test
    void acceptsLegacyPasswordsExactlyAndRejectsInvalidHashRecords() {
        String legacy = "$ssoj$pbkdf2-sha256$";
        assertTrue(PasswordHash.isLegacy(legacy));
        assertTrue(PasswordHash.matches(legacy, legacy));
        assertFalse(PasswordHash.matches(legacy.toUpperCase(java.util.Locale.ROOT), legacy));
        for (String invalid : new String[]{VECTOR.replace("v1$", "v2$"), VECTOR.replace("600000", "1"),
                VECTOR.substring(0, VECTOR.length() - 4), VECTOR.replace("AAEC", "!!EC")}) {
            assertFalse(PasswordHash.matches(invalid, invalid));
        }
    }
}
