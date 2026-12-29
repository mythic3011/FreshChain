package com.freshchain.shared.web.docs;

import com.freshchain.admin.api.AdminApiServlet;
import com.freshchain.auth.api.AuthApiServlet;
import com.freshchain.delivery.api.DeliveryApiServlet;
import com.freshchain.inventory.api.InventoryApiServlet;
import com.freshchain.requests.api.RequestsApiServlet;
import jakarta.servlet.annotation.WebServlet;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ApiEndpointAnnotationTest {

    @Test
    void noInlineJsonExamplesInAnnotations() {
        List<Class<?>> classes = List.of(
                AuthApiServlet.class,
                InventoryApiServlet.class,
                DeliveryApiServlet.class,
                RequestsApiServlet.class,
                AdminApiServlet.class
        );

        for (Class<?> type : classes) {
            for (Method method : type.getDeclaredMethods()) {
                for (ApiEndpoint endpoint : method.getAnnotationsByType(ApiEndpoint.class)) {
                    assertFalse(endpoint.requestExample().trim().startsWith("{"), type.getSimpleName() + " has inline request example JSON");
                    assertFalse(endpoint.responseExample().trim().startsWith("{"), type.getSimpleName() + " has inline response example JSON");
                }
            }
        }
    }

    @Test
    void mutatingEndpointsDeclareRequestType() {
        List<Class<?>> classes = List.of(AuthApiServlet.class, InventoryApiServlet.class, DeliveryApiServlet.class, RequestsApiServlet.class);
        for (Class<?> type : classes) {
            for (Method method : type.getDeclaredMethods()) {
                for (ApiEndpoint endpoint : method.getAnnotationsByType(ApiEndpoint.class)) {
                    if ("POST".equalsIgnoreCase(endpoint.method()) || "PUT".equalsIgnoreCase(endpoint.method()) || "PATCH".equalsIgnoreCase(endpoint.method()) || "DELETE".equalsIgnoreCase(endpoint.method())) {
                        assertNotEquals(Void.class, endpoint.requestType(), type.getSimpleName() + " mutating endpoint missing requestType");
                    }
                }
            }
        }
    }

    @Test
    void apiDocsServletRouteExists() {
        WebServlet webServlet = com.freshchain.shared.web.ApiDocsServlet.class.getAnnotation(WebServlet.class);
        assertNotNull(webServlet);
        assertTrue(List.of(webServlet.urlPatterns()).contains("/api/docs/*"));
    }

    @Test
    void mutatingApiServletsUseJsonBodyInsteadOfRequestParams() throws IOException {
        Path root = Path.of(System.getProperty("user.dir"));
        List<String> servletFiles = List.of(
                "src/main/java/com/freshchain/auth/api/AuthApiServlet.java",
                "src/main/java/com/freshchain/inventory/api/InventoryApiServlet.java",
                "src/main/java/com/freshchain/delivery/api/DeliveryApiServlet.java",
                "src/main/java/com/freshchain/requests/api/RequestsApiServlet.java"
        );

        for (String relativePath : servletFiles) {
            String source = Files.readString(root.resolve(relativePath));
            assertFalse(source.contains("req.getParameter("), relativePath + " should not parse mutating input from request parameters");
            assertTrue(
                    source.contains("readJsonBody(req,")
                            || source.contains("OBJECT_MAPPER.readValue(req.getInputStream()"),
                    relativePath + " should parse mutating input from JSON body"
            );
        }
    }
}
