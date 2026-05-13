package com.freshchain.shared.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.UncheckedIOException;

public final class ProblemResponseWriter {
    private static final String CONTENT_TYPE_PROBLEM_JSON = "application/problem+json";
    private static final String TYPE_ABOUT_BLANK = "about:blank";
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private ProblemResponseWriter() {
    }

    public static void write(
            HttpServletResponse response,
            int status,
            String title,
            String detail,
            String instance) throws IOException {
        write(response, status, title, detail, instance, null);
    }

    public static void write(
            HttpServletResponse response,
            int status,
            String title,
            String detail,
            String instance,
            String requestId) throws IOException {
        response.setStatus(status);
        response.setContentType(CONTENT_TYPE_PROBLEM_JSON);
        response.setCharacterEncoding(ResponseHelper.UTF_8);
        response.getWriter().write(toJson(new ProblemPayload(
                TYPE_ABOUT_BLANK,
                title,
                status,
                detail,
                instance,
                requestId
        )));
    }

    public static void writeUnauthorized(HttpServletResponse response, String instance) throws IOException {
        writeUnauthorized(response, instance, null);
    }

    public static void writeUnauthorized(HttpServletResponse response, String instance, String requestId) throws IOException {
        write(
                response,
                HttpServletResponse.SC_UNAUTHORIZED,
                AppMessages.API_UNAUTHORIZED_TITLE,
                AppMessages.API_AUTH_REQUIRED_DETAIL,
                instance,
                requestId
        );
    }

    public static void writeForbidden(HttpServletResponse response, String instance) throws IOException {
        writeForbidden(response, instance, null);
    }

    public static void writeForbidden(HttpServletResponse response, String instance, String requestId) throws IOException {
        write(
                response,
                HttpServletResponse.SC_FORBIDDEN,
                AppMessages.API_FORBIDDEN_TITLE,
                AppMessages.API_FORBIDDEN_DETAIL,
                instance,
                requestId
        );
    }

    private static String toJson(Object payload) {
        try {
            return OBJECT_MAPPER.writeValueAsString(payload);
        } catch (IOException ex) {
            throw new UncheckedIOException("Failed to serialize problem payload.", ex);
        }
    }

    private record ProblemPayload(String type, String title, int status, String detail, String instance, String requestId) {
    }
}
