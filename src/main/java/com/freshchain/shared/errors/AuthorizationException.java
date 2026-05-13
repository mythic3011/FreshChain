package com.freshchain.shared.errors;

import jakarta.servlet.http.HttpServletResponse;

public class AuthorizationException extends AppException {
    public AuthorizationException(String message) {
        super(HttpServletResponse.SC_FORBIDDEN, "auth.forbidden", message);
    }
}
