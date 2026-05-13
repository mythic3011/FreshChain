package com.freshchain.shared.errors;

import jakarta.servlet.http.HttpServletResponse;

public class NotFoundException extends AppException {
    public NotFoundException(String message) {
        super(HttpServletResponse.SC_NOT_FOUND, "resource.not_found", message);
    }
}
