package com.freshchain.shared.web;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

public final class ProblemResponseWriter {

    private ProblemResponseWriter() {
    }

    public static void write(
            HttpServletResponse response,
            int status,
            String title,
            String detail,
            String instance) throws IOException {
        response.setStatus(status);
        response.setContentType("application/problem+json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(
                "{\"type\":\"about:blank\",\"title\":\"" + escape(title)
                        + "\",\"status\":" + status
                        + ",\"detail\":\"" + escape(detail)
                        + "\",\"instance\":\"" + escape(instance) + "\"}");
    }

    public static void writeUnauthorized(HttpServletResponse response, String instance) throws IOException {
        write(response, HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized", "Authentication required.", instance);
    }

    private static String escape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
