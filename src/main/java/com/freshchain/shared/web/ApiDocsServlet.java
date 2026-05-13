package com.freshchain.shared.web;

import com.freshchain.shared.web.docs.OpenApiDocumentBuilder;
import io.swagger.v3.core.util.Json;
import io.swagger.v3.oas.models.OpenAPI;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(name = "ApiDocsServlet", urlPatterns = ApiWeb.Route.API_DOCS)
public class ApiDocsServlet extends ApiServletSupport {
    private static final String APP_ENV = "APP_ENV";
    private static final String OPENAPI_PATH = "/openapi.json";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (isProductionEnv()) {
            writeNotFound(req, resp, "API docs are disabled in production.");
            return;
        }

        String path = req.getPathInfo();
        if (OPENAPI_PATH.equals(path)) {
            writeOpenApiJson(resp);
            return;
        }

        writeNotFound(req, resp, "Use /api/docs/openapi.json");
    }

    private static boolean isProductionEnv() {
        String env = System.getenv(APP_ENV);
        if (env == null) {
            return false;
        }
        String normalized = env.trim().toLowerCase();
        return "production".equals(normalized) || "prod".equals(normalized);
    }

    private void writeOpenApiJson(HttpServletResponse resp) throws IOException {
        OpenApiDocumentBuilder builder = new OpenApiDocumentBuilder();
        OpenAPI openAPI = builder.build(getServletContext().getServletRegistrations());

        resp.setStatus(HttpServletResponse.SC_OK);
        resp.setContentType("application/json");
        resp.setCharacterEncoding(ResponseHelper.UTF_8);
        resp.getWriter().write(Json.mapper().writeValueAsString(openAPI));
    }
}
