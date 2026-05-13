package com.freshchain.shared.web;

import com.freshchain.shared.errors.DomainValidationException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.util.Optional;

public final class WebInput {
    private WebInput() {
    }

    public static Optional<String> param(HttpServletRequest request, String name) {
        return normalize(request.getParameter(name));
    }

    public static String paramOrDefault(HttpServletRequest request, String name, String defaultValue) {
        return param(request, name).orElse(defaultValue);
    }

    public static String requiredParam(HttpServletRequest request, String name) {
        return param(request, name).orElseThrow(() ->
                new DomainValidationException(AppMessages.missingRequiredParameter(name)));
    }

    public static Optional<Integer> intParam(HttpServletRequest request, String name) {
        Optional<String> value = param(request, name);
        if (value.isEmpty()) {
            return Optional.empty();
        }
        try {
            return Optional.of(Integer.parseInt(value.get()));
        } catch (NumberFormatException ex) {
            throw new DomainValidationException(AppMessages.invalidIntegerParameter(name));
        }
    }

    public static int requiredPositiveIntParam(HttpServletRequest request, String name) {
        int value = intParam(request, name)
                .orElseThrow(() -> new DomainValidationException(AppMessages.missingRequiredIntegerParameter(name)));
        if (value <= 0) {
            throw new DomainValidationException(AppMessages.mustBePositive(name));
        }
        return value;
    }

    public static boolean hasParam(HttpServletRequest request, String name) {
        return param(request, name).isPresent();
    }

    public static Optional<String> sessionString(HttpServletRequest request, String name) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return Optional.empty();
        }
        Object value = session.getAttribute(name);
        if (!(value instanceof String)) {
            return Optional.empty();
        }
        return normalize((String) value);
    }

    public static String requiredSessionString(HttpServletRequest request, String name) {
        return sessionString(request, name).orElseThrow(() ->
                new DomainValidationException(AppMessages.missingRequiredSessionValue(name)));
    }

    private static Optional<String> normalize(String value) {
        if (value == null) {
            return Optional.empty();
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? Optional.empty() : Optional.of(trimmed);
    }
}
