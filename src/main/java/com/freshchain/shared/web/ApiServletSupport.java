package com.freshchain.shared.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.freshchain.bean.UserBean;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Set;

public abstract class ApiServletSupport extends WebServletSupport {
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    protected boolean requireAuthenticatedSession(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (!ServletGuards.isAuthenticated(request)) {
            ProblemResponseWriter.writeUnauthorized(response, request.getRequestURI(), requestId(request));
            return false;
        }
        return true;
    }

    protected UserBean requireApiRole(HttpServletRequest request, HttpServletResponse response, Set<String> roles) throws IOException {
        if (!requireAuthenticatedSession(request, response)) {
            return null;
        }
        UserBean user = authenticatedUser(request);
        if (user == null || !roles.contains(user.getRole())) {
            ProblemResponseWriter.writeForbidden(response, request.getRequestURI(), requestId(request));
            return null;
        }
        return user;
    }

    protected void writeJson(HttpServletResponse response, String json) throws IOException {
        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType(ResponseHelper.CONTENT_TYPE_JSON);
        response.setCharacterEncoding(ResponseHelper.UTF_8);
        response.getWriter().write(json);
    }

    protected void writeJson(HttpServletResponse response, Object payload) throws IOException {
        writeJson(response, toJson(payload));
    }

    protected void writeJson(HttpServletRequest request, HttpServletResponse response, Object payload) throws IOException {
        writeJson(response, toJson(payload, requestId(request)));
    }

    protected void writeNotFound(HttpServletRequest request, HttpServletResponse response, String detail) throws IOException {
        ProblemResponseWriter.write(
                response,
                HttpServletResponse.SC_NOT_FOUND,
                ApiWeb.Error.NOT_FOUND_TITLE,
                detail,
                request.getRequestURI(),
                requestId(request)
        );
    }

    protected void writeBadRequestProblem(HttpServletRequest request, HttpServletResponse response, String detail) throws IOException {
        ProblemResponseWriter.write(
                response,
                HttpServletResponse.SC_BAD_REQUEST,
                "Bad Request",
                detail,
                request.getRequestURI(),
                requestId(request)
        );
    }

    protected void writeServerErrorProblem(HttpServletRequest request, HttpServletResponse response, String detail) throws IOException {
        ProblemResponseWriter.write(
                response,
                HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                "Internal Server Error",
                detail,
                request.getRequestURI(),
                requestId(request)
        );
    }

    protected String requestId(HttpServletRequest request) {
        Object value = request.getAttribute(DomainKeys.Attr.API_REQUEST_ID);
        if (value instanceof String id && !id.isBlank()) {
            return id;
        }
        return null;
    }

    protected <T> T readJsonBody(HttpServletRequest request, Class<T> type) throws IOException {
        return OBJECT_MAPPER.readValue(request.getInputStream(), type);
    }

    private static String toJson(Object payload) {
        return toJson(payload, null);
    }

    private static String toJson(Object payload, String requestId) {
        try {
            if (requestId == null || requestId.isBlank()) {
                return OBJECT_MAPPER.writeValueAsString(payload);
            }
            JsonNode payloadNode = OBJECT_MAPPER.valueToTree(payload);
            if (payloadNode instanceof ObjectNode objectPayload) {
                objectPayload.put("requestId", requestId);
                return OBJECT_MAPPER.writeValueAsString(objectPayload);
            }
            return OBJECT_MAPPER.writeValueAsString(payload);
        } catch (IOException ex) {
            throw new UncheckedIOException("Failed to serialize API payload.", ex);
        }
    }

    protected ApiResponseBuilder responseBuilder() {
        return new ApiResponseBuilder();
    }

    protected final class ApiResponseBuilder {
        private int statusCode = HttpServletResponse.SC_OK;
        private Object payload;

        public ApiResponseBuilder status(int status) {
            statusCode = status;
            return this;
        }

        public ApiResponseBuilder payload(Object value) {
            payload = value;
            return this;
        }

        public void send(HttpServletResponse response) throws IOException {
            response.setStatus(statusCode);
            response.setContentType(ResponseHelper.CONTENT_TYPE_JSON);
            response.setCharacterEncoding(ResponseHelper.UTF_8);
            response.getWriter().write(toJson(payload));
        }
    }
}
