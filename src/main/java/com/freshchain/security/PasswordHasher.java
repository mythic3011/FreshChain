package com.freshchain.security;

import org.mindrot.jbcrypt.BCrypt;

public final class PasswordHasher {
    private static final int COST = 12;

    private PasswordHasher() {
    }

    public static String hash(String plainTextPassword) {
        return BCrypt.hashpw(plainTextPassword, BCrypt.gensalt(COST));
    }

    public static boolean verify(String plainTextPassword, String hash) {
        if (plainTextPassword == null || hash == null || hash.isBlank()) {
            return false;
        }

        if (looksLikeBcryptHash(hash)) {
            return BCrypt.checkpw(plainTextPassword, hash);
        }

        // Backward compatibility for legacy plaintext rows pending migration.
        return plainTextPassword.equals(hash);
    }

    public static boolean needsUpgrade(String hash) {
        return !looksLikeBcryptHash(hash);
    }

    private static boolean looksLikeBcryptHash(String value) {
        return value.startsWith("$2a$") || value.startsWith("$2b$") || value.startsWith("$2y$");
    }
}
