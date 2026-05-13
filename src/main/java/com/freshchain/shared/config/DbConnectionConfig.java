package com.freshchain.shared.config;

public record DbConnectionConfig(String dbUrl, String dbUser, String dbPassword, int poolSize) {
    public static final String ENV_DB_URL = "FRESHCHAIN_DB_URL";
    public static final String ENV_DB_USER = "FRESHCHAIN_DB_USER";
    public static final String ENV_DB_PASSWORD = "FRESHCHAIN_DB_PASSWORD";
    public static final String ENV_DB_POOL_SIZE = "FRESHCHAIN_DB_POOL_SIZE";

    public static DbConnectionConfig fromEnvironment() {
        String dbUrl = requireEnv(ENV_DB_URL);
        String dbUser = requireEnv(ENV_DB_USER);
        String dbPassword = requireEnv(ENV_DB_PASSWORD);
        int poolSize = parsePoolSize(requireEnv(ENV_DB_POOL_SIZE));
        return new DbConnectionConfig(dbUrl, dbUser, dbPassword, poolSize);
    }

    private static String requireEnv(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing required environment variable: " + name);
        }
        return value.trim();
    }

    private static int parsePoolSize(String value) {
        try {
            int parsed = Integer.parseInt(value);
            if (parsed <= 0) {
                throw new IllegalStateException(ENV_DB_POOL_SIZE + " must be a positive integer.");
            }
            return parsed;
        } catch (NumberFormatException ex) {
            throw new IllegalStateException(ENV_DB_POOL_SIZE + " must be a positive integer.", ex);
        }
    }
}
