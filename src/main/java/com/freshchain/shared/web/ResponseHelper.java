package com.freshchain.shared.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public final class ResponseHelper {
    private ResponseHelper() {
    }

    public static void redirect(HttpServletRequest request, HttpServletResponse response, String relativePath) throws IOException {
        response.sendRedirect(request.getContextPath() + relativePath);
    }

    public static void json(HttpServletResponse response, int statusCode, String json) throws IOException {
        response.setStatus(statusCode);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(json);
    }

    public static void asAttachment(HttpServletResponse response, String fileName, String contentType) {
        response.setContentType(contentType);
        response.setHeader("Content-Disposition", "attachment; filename=\"" + fileName + "\"");
    }

    public static void error(HttpServletResponse response, int statusCode, String message) throws IOException {
        response.sendError(statusCode, message);
    }
}
