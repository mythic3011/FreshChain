package com.freshchain.shared.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

public abstract class ApiServletSupport extends WebServletSupport {

    protected boolean requireAuthenticatedSession(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (!ServletGuards.isAuthenticated(request)) {
            ProblemResponseWriter.writeUnauthorized(response, request.getRequestURI());
            return false;
        }
        return true;
    }

    protected void writeJson(HttpServletResponse response, String json) throws IOException {
        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(json);
    }
}
