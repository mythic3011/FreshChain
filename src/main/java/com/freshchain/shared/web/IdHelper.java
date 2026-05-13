package com.freshchain.shared.web;

import com.freshchain.shared.errors.DomainValidationException;

public final class IdHelper {
    private static final String ID_PATTERN = "[A-Za-z0-9_-]{1,64}";

    private IdHelper() {
    }

    public static String require(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new DomainValidationException(AppMessages.missingRequiredField(fieldName));
        }
        String normalized = value.trim();
        if (!normalized.matches(ID_PATTERN)) {
            throw new DomainValidationException(AppMessages.invalidFieldFormat(fieldName));
        }
        return normalized;
    }

    public static String normalizeOrNull(String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.trim();
        if (normalized.isEmpty()) {
            return null;
        }
        if (!normalized.matches(ID_PATTERN)) {
            return null;
        }
        return normalized;
    }
}
