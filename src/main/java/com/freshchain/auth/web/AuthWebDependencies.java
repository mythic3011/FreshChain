package com.freshchain.auth.web;

import com.freshchain.auth.repository.JpaAuthUserRepository;
import com.freshchain.auth.service.AuthService;
import jakarta.servlet.ServletContext;

public final class AuthWebDependencies {
    private AuthWebDependencies() {
    }

    public static AuthWebDependencies from(ServletContext context) {
        return new AuthWebDependencies();
    }

    public AuthService authService() {
        return new AuthService(new JpaAuthUserRepository());
    }
}
