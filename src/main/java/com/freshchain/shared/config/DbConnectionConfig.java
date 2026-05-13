package com.freshchain.shared.config;

import jakarta.servlet.ServletContext;

public record DbConnectionConfig(String dbUrl, String dbUser, String dbPassword) {
    public static DbConnectionConfig from(ServletContext context) {
        return new DbConnectionConfig(
                context.getInitParameter("dbUrl"),
                context.getInitParameter("dbUser"),
                context.getInitParameter("dbPassword")
        );
    }
}
