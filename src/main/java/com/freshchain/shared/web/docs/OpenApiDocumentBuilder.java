package com.freshchain.shared.web.docs;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.Paths;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.parameters.RequestBody;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import jakarta.servlet.ServletRegistration;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class OpenApiDocumentBuilder {
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    public OpenAPI build(Map<String, ? extends ServletRegistration> registrations) {
        OpenAPI openAPI = new OpenAPI()
                .info(new Info().title("FreshChain API").version("1.0.0"))
                .components(new Components().addSecuritySchemes(
                        "cookieAuth",
                        new SecurityScheme().type(SecurityScheme.Type.APIKEY).in(SecurityScheme.In.COOKIE).name("JSESSIONID")
                ))
                .paths(new Paths());

        for (ServletRegistration registration : registrations.values()) {
            String className = registration.getClassName();
            if (className == null || className.isBlank()) {
                continue;
            }

            Class<?> servletClass;
            try {
                servletClass = Class.forName(className);
            } catch (ClassNotFoundException ex) {
                continue;
            }

            List<ApiEndpoint> endpoints = extractApiEndpoints(servletClass);
            if (endpoints.isEmpty()) {
                continue;
            }

            for (String mapping : registration.getMappings()) {
                String basePath = trimWildcard(mapping);
                for (ApiEndpoint endpoint : endpoints) {
                    String fullPath = normalizePath(basePath, endpoint.subPath());
                    addOperation(openAPI, fullPath, endpoint);
                }
            }
        }

        return openAPI;
    }

    private static List<ApiEndpoint> extractApiEndpoints(Class<?> servletClass) {
        List<ApiEndpoint> endpoints = new ArrayList<>();
        for (Method method : servletClass.getDeclaredMethods()) {
            ApiEndpoint[] annotations = method.getAnnotationsByType(ApiEndpoint.class);
            for (ApiEndpoint annotation : annotations) {
                endpoints.add(annotation);
            }
        }
        return endpoints;
    }

    private void addOperation(OpenAPI openAPI, String fullPath, ApiEndpoint endpoint) {
        PathItem pathItem = openAPI.getPaths().containsKey(fullPath) ? openAPI.getPaths().get(fullPath) : new PathItem();

        Operation operation = new Operation();
        operation.setSummary(endpoint.summary());

        if (endpoint.tags().length > 0) {
            operation.setTags(List.of(endpoint.tags()));
        }

        if (endpoint.requiresCsrf()) {
            operation.setDescription("Requires CSRF token via X-CSRF-Token header.");
        }

        operation.setSecurity(List.of(new SecurityRequirement().addList("cookieAuth")));

        if (endpoint.requestType() != Void.class) {
            ensureSchema(openAPI, endpoint.requestType());
            MediaType mediaType = new MediaType().schema(new Schema<>().$ref("#/components/schemas/" + endpoint.requestType().getSimpleName()));
            Object requestExample = readJsonResource(endpoint.requestExample());
            if (requestExample != null) {
                mediaType.setExample(requestExample);
            }
            operation.setRequestBody(new RequestBody()
                    .required(true)
                    .content(new Content().addMediaType("application/json", mediaType)));
        }

        ensureResponseSchema(openAPI, endpoint.responseType());
        operation.setResponses(buildResponses(endpoint));

        switch (endpoint.method().trim().toUpperCase()) {
            case "GET" -> pathItem.setGet(operation);
            case "POST" -> pathItem.setPost(operation);
            case "PUT" -> pathItem.setPut(operation);
            case "PATCH" -> pathItem.setPatch(operation);
            case "DELETE" -> pathItem.setDelete(operation);
            default -> throw new IllegalArgumentException("Unsupported HTTP method: " + endpoint.method());
        }

        openAPI.getPaths().addPathItem(fullPath, pathItem);
    }

    private ApiResponses buildResponses(ApiEndpoint endpoint) {
        ApiResponses responses = new ApiResponses();

        MediaType successMedia = new MediaType();
        if (endpoint.responseType() != Void.class) {
            successMedia.setSchema(new Schema<>().$ref("#/components/schemas/" + endpoint.responseType().getSimpleName()));
        }
        Object responseExample = readJsonResource(endpoint.responseExample());
        if (responseExample != null) {
            successMedia.setExample(responseExample);
        }

        responses.addApiResponse("200", new ApiResponse()
                .description("Success")
                .content(new Content().addMediaType("application/json", successMedia)));

        responses.addApiResponse("400", problemResponse("Bad Request", 400));
        responses.addApiResponse("401", problemResponse("Unauthorized", 401));
        responses.addApiResponse("403", problemResponse("Forbidden", 403));
        responses.addApiResponse("404", problemResponse("Not Found", 404));
        responses.addApiResponse("500", problemResponse("Internal Server Error", 500));
        return responses;
    }

    private ApiResponse problemResponse(String title, int status) {
        Map<String, Object> example = new LinkedHashMap<>();
        example.put("type", "about:blank");
        example.put("title", title);
        example.put("status", status);
        example.put("detail", "See server response for details.");
        example.put("instance", "/api/v1/example");

        MediaType mediaType = new MediaType().schema(new Schema<>().type("object")).example(example);
        return new ApiResponse()
                .description(title)
                .content(new Content().addMediaType("application/problem+json", mediaType));
    }

    private static String trimWildcard(String routePattern) {
        if (routePattern.endsWith("/*")) {
            return routePattern.substring(0, routePattern.length() - 2);
        }
        return routePattern;
    }

    private static String normalizePath(String basePath, String subPath) {
        String base = basePath == null || basePath.isBlank() ? "/" : basePath;
        String sub = subPath == null ? "" : subPath.trim();
        if (sub.isEmpty() || "/".equals(sub)) {
            return base;
        }
        if (!sub.startsWith("/")) {
            sub = "/" + sub;
        }
        if (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }
        return base + sub;
    }

    private Object readJsonResource(String resourcePath) {
        if (resourcePath == null || resourcePath.isBlank()) {
            return null;
        }
        try (InputStream stream = getClass().getClassLoader().getResourceAsStream(resourcePath)) {
            if (stream == null) {
                return Map.of("note", "Example resource not found", "resource", resourcePath);
            }
            return OBJECT_MAPPER.readValue(stream, new TypeReference<Object>() {
            });
        } catch (IOException ex) {
            return Map.of("note", "Failed to parse example resource", "resource", resourcePath, "error", ex.getMessage());
        }
    }

    private static void ensureSchema(OpenAPI openAPI, Class<?> type) {
        if (openAPI.getComponents().getSchemas() == null) {
            openAPI.getComponents().setSchemas(new LinkedHashMap<>());
        }
        openAPI.getComponents().getSchemas().putIfAbsent(type.getSimpleName(), new Schema<>().type("object"));
    }

    private static void ensureResponseSchema(OpenAPI openAPI, Class<?> type) {
        if (type == Void.class) {
            return;
        }
        ensureSchema(openAPI, type);
    }
}
