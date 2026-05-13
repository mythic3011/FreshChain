package com.freshchain.shared.errors;

import jakarta.servlet.http.HttpServletResponse;

public class DomainValidationException extends IllegalArgumentException {
    private final int status;
    private final String errorCode;

    public DomainValidationException(String message) {
        this(HttpServletResponse.SC_BAD_REQUEST, "domain.validation", message);
    }

    public DomainValidationException(int status, String errorCode, String message) {
        super(message);
        this.status = status;
        this.errorCode = errorCode;
    }

    public int getStatus() {
        return status;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
