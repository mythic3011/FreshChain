package com.freshchain.shared.web;

import com.freshchain.bean.UserBean;
import com.freshchain.security.SecurityGuards;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Set;

public final class ServletGuards {
    private ServletGuards() {
    }

    public static UserBean requireRoles(HttpServletRequest request, HttpServletResponse response, String... roles)
            throws IOException {
        return SecurityGuards.requireRole(request, response, Set.of(roles));
    }

    public static UserBean requireRoles(HttpServletRequest request, HttpServletResponse response, Set<String> roles)
            throws IOException {
        return SecurityGuards.requireRole(request, response, roles);
    }

    public static UserBean requireAuthenticated(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        return SecurityGuards.requireAuthenticatedUser(request, response);
    }

    public static boolean isAuthenticated(HttpServletRequest request) {
        return SecurityGuards.isAuthenticated(request);
    }

    public static UserBean authenticatedUser(HttpServletRequest request) {
        return SecurityGuards.authenticatedUser(request);
    }
}
