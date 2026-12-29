package com.freshchain.shared.web.docs;

import com.freshchain.admin.api.AdminApiServlet;
import com.freshchain.auth.api.AuthApiServlet;
import com.freshchain.delivery.api.DeliveryApiServlet;
import com.freshchain.inventory.api.InventoryApiServlet;
import com.freshchain.reporting.api.ReportingApiServlet;
import com.freshchain.requests.api.RequestsApiServlet;
import io.swagger.v3.oas.models.OpenAPI;
import jakarta.servlet.ServletRegistration;
import org.junit.jupiter.api.Test;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class OpenApiDocumentBuilderTest {

    @Test
    void buildsOpenApiFromServletRegistrations() {
        OpenApiDocumentBuilder builder = new OpenApiDocumentBuilder();

        Map<String, ServletRegistration> registrations = new HashMap<>();
        registrations.put("auth", registration(AuthApiServlet.class, Set.of("/api/v1/auth/*")));
        registrations.put("inventory", registration(InventoryApiServlet.class, Set.of("/api/v1/inventory/*")));
        registrations.put("admin", registration(AdminApiServlet.class, Set.of("/api/v1/admin/*")));
        registrations.put("delivery", registration(DeliveryApiServlet.class, Set.of("/api/v1/delivery/*")));
        registrations.put("requests", registration(RequestsApiServlet.class, Set.of("/api/v1/requests/*")));
        registrations.put("reporting", registration(ReportingApiServlet.class, Set.of("/api/v1/reporting/*")));

        OpenAPI openAPI = builder.build(registrations);

        assertNotNull(openAPI.getPaths().get("/api/v1/auth/providers"));
        assertNotNull(openAPI.getPaths().get("/api/v1/auth/login").getPost());
        assertNotNull(openAPI.getPaths().get("/api/v1/inventory").getGet());
        assertNotNull(openAPI.getPaths().get("/api/v1/inventory").getPost());
        assertNotNull(openAPI.getPaths().get("/api/v1/admin").getGet());
        assertNotNull(openAPI.getPaths().get("/api/v1/delivery").getPost());
        assertNotNull(openAPI.getPaths().get("/api/v1/requests").getPost());
        assertNotNull(openAPI.getPaths().get("/api/v1/reporting").getGet());
    }

    @Test
    void documentsProblemResponsesAndSecurityScheme() {
        OpenApiDocumentBuilder builder = new OpenApiDocumentBuilder();
        Map<String, ServletRegistration> registrations = Map.of(
                "auth", registration(AuthApiServlet.class, Set.of("/api/v1/auth/*"))
        );

        OpenAPI openAPI = builder.build(registrations);

        assertNotNull(openAPI.getComponents().getSecuritySchemes().get("cookieAuth"));

        var loginOperation = openAPI.getPaths().get("/api/v1/auth/login").getPost();
        assertNotNull(loginOperation.getResponses().get("400"));
        assertNotNull(loginOperation.getResponses().get("401"));
        assertNotNull(loginOperation.getResponses().get("403"));
        assertNotNull(loginOperation.getResponses().get("404"));
        assertNotNull(loginOperation.getResponses().get("500"));
        assertNotNull(loginOperation.getResponses().get("400").getContent().get("application/problem+json"));
        assertFalse(loginOperation.getSecurity().isEmpty());
    }

    @Test
    void loadsExamplesFromResourceFiles() {
        OpenApiDocumentBuilder builder = new OpenApiDocumentBuilder();
        Map<String, ServletRegistration> registrations = Map.of(
                "auth", registration(AuthApiServlet.class, Set.of("/api/v1/auth/*"))
        );

        OpenAPI openAPI = builder.build(registrations);

        Object loginRequestExample = openAPI.getPaths()
                .get("/api/v1/auth/login")
                .getPost()
                .getRequestBody()
                .getContent()
                .get("application/json")
                .getExample();
        assertNotNull(loginRequestExample);
        assertFalse(String.valueOf(loginRequestExample).contains("Example resource not found"));

        Object providersResponseExample = openAPI.getPaths()
                .get("/api/v1/auth/providers")
                .getGet()
                .getResponses()
                .get("200")
                .getContent()
                .get("application/json")
                .getExample();
        assertNotNull(providersResponseExample);
        assertFalse(String.valueOf(providersResponseExample).contains("Example resource not found"));
    }

    private static ServletRegistration registration(Class<?> servletClass, Set<String> mappings) {
        return new ServletRegistration() {
            @Override
            public Set<String> addMapping(String... urlPatterns) {
                return Set.of();
            }

            @Override
            public Collection<String> getMappings() {
                return mappings;
            }

            @Override
            public String getRunAsRole() {
                return null;
            }

            @Override
            public String getName() {
                return servletClass.getSimpleName();
            }

            @Override
            public String getClassName() {
                return servletClass.getName();
            }

            @Override
            public boolean setInitParameter(String name, String value) {
                return false;
            }

            @Override
            public String getInitParameter(String name) {
                return null;
            }

            @Override
            public Set<String> setInitParameters(Map<String, String> initParameters) {
                return Set.of();
            }

            @Override
            public Map<String, String> getInitParameters() {
                return Collections.emptyMap();
            }
        };
    }
}
