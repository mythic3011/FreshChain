package com.freshchain.shared.web;

import com.freshchain.shared.errors.DomainValidationException;

import java.util.Set;

public final class DomainValidation {
    private DomainValidation() {
    }

    public static String requireId(String value, String fieldName) {
        return IdHelper.require(value, fieldName);
    }

    public static String requireValueInSet(String value, String fieldName, Set<String> allowed) {
        requireNonBlank(value, fieldName);
        String normalized = value.trim();
        if (!allowed.contains(normalized)) {
            throw invalidField(fieldName);
        }
        return normalized;
    }

    private static void requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw missingField(fieldName);
        }
    }

    private static DomainValidationException missingField(String fieldName) {
        return new DomainValidationException(AppMessages.missingRequiredField(fieldName));
    }

    private static DomainValidationException invalidField(String fieldName) {
        return new DomainValidationException(AppMessages.invalidFieldValue(fieldName));
    }
}
