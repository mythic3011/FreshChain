package com.freshchain.auth.web;

import com.freshchain.auth.repository.JdbcAuthUserRepository;
import com.freshchain.auth.service.AuthService;
import com.freshchain.db.UserDB;
import com.freshchain.shared.config.DbConnectionConfig;
import jakarta.servlet.ServletContext;

public final class AuthWebDependencies {
    private final DbConnectionConfig config;

    private AuthWebDependencies(DbConnectionConfig config) {
        this.config = config;
    }

    public static AuthWebDependencies from(ServletContext context) {
        return new AuthWebDependencies(DbConnectionConfig.from(context));
    }

    public AuthService authService() {
        return new AuthService(new JdbcAuthUserRepository(userDb()));
    }

    private UserDB userDb() {
        return new UserDB(config.dbUrl(), config.dbUser(), config.dbPassword());
    }
}
