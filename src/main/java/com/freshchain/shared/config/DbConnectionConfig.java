package com.freshchain.shared.config;

public record DbConnectionConfig(String dbUrl, String dbUser, String dbPassword, int poolSize) {
    public static final String ENV_DB_URL = "FRESHCHAIN_DB_URL";
    public static final String ENV_DB_USER = "FRESHCHAIN_DB_USER";
    public static final String ENV_DB_PASSWORD = "FRESHCHAIN_DB_PASSWORD";
    public static final String ENV_DB_POOL_SIZE = "FRESHCHAIN_DB_POOL_SIZE";

    public static DbConnectionConfig fromEnvironment() {
        String dbUrl = withUtf8Defaults(requireEnv(ENV_DB_URL));
        String dbUser = requireEnv(ENV_DB_USER);
        String dbPassword = requireEnv(ENV_DB_PASSWORD);
        int poolSize = parsePoolSize(requireEnv(ENV_DB_POOL_SIZE));
        return new DbConnectionConfig(dbUrl, dbUser, dbPassword, poolSize);
    }

    private static String withUtf8Defaults(String jdbcUrl) {
        String normalized = jdbcUrl.trim();
        if (!normalized.startsWith("jdbc:mysql:")) {
            return normalized;
        }
        String withUnicode = ensureQueryParam(normalized, "useUnicode", "true");
        String withEncoding = ensureQueryParam(withUnicode, "characterEncoding", "UTF-8");
        return ensureQueryParam(withEncoding, "connectionCollation", "utf8mb4_unicode_ci");
    }

    private static String ensureQueryParam(String url, String key, String value) {
        String keyLower = key.toLowerCase();
        String urlLower = url.toLowerCase();
        if (urlLower.contains("?" + keyLower + "=") || urlLower.contains("&" + keyLower + "=")) {
            return url;
        }
        String separator = url.contains("?") ? "&" : "?";
        return url + separator + key + "=" + value;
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
