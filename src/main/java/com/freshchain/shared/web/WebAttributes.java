package com.freshchain.shared.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.util.Optional;

public final class WebAttributes {
    private WebAttributes() {
    }

    public static void reqSet(HttpServletRequest request, String name, Object value) {
        request.setAttribute(name, value);
    }

    public static <T> Optional<T> reqGet(HttpServletRequest request, String name, Class<T> type) {
        Object value = request.getAttribute(name);
        if (value == null || !type.isInstance(value)) {
            return Optional.empty();
        }
        return Optional.of(type.cast(value));
    }

    public static void sessionSet(HttpServletRequest request, String name, Object value) {
        request.getSession(true).setAttribute(name, value);
    }

    public static <T> Optional<T> sessionGet(HttpServletRequest request, String name, Class<T> type) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return Optional.empty();
        }
        Object value = session.getAttribute(name);
        if (value == null || !type.isInstance(value)) {
            return Optional.empty();
        }
        return Optional.of(type.cast(value));
    }

    public static void sessionRemove(HttpServletRequest request, String name) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.removeAttribute(name);
        }
    }

    public static boolean hasSession(HttpServletRequest request) {
        return request.getSession(false) != null;
    }

    public static void invalidateSession(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }
}
