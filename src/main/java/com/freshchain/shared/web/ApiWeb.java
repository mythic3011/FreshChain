package com.freshchain.shared.web;

import java.util.List;

public final class ApiWeb {
    private ApiWeb() {
    }

    public static final class Route {
        public static final String API_DOCS = "/api/docs/*";
        public static final String ADMIN = "/api/v1/admin/*";
        public static final String DELIVERY = "/api/v1/delivery/*";
        public static final String AUTH = "/api/v1/auth/*";
        public static final String ME = "/api/v1/me";
        public static final String INVENTORY = "/api/v1/inventory/*";
        public static final String REQUESTS = "/api/v1/requests/*";
        public static final String REPORTING = "/api/v1/reporting/*";

        private Route() {
        }
    }

    public static final class AuthPath {
        public static final String ROOT = "/";
        public static final String SESSION = "/session";
        public static final String LOGOUT = "/logout";
        public static final String PROVIDERS = "/providers";
        public static final String LOGIN = "/login";

        private AuthPath() {
        }
    }

    public static final class Error {
        public static final String NOT_FOUND_TITLE = "Not Found";
        public static final String UNSUPPORTED_AUTH_ENDPOINT = "Unsupported auth endpoint.";

        private Error() {
        }
    }

    public static final class Module {
        public static final String AUTH = "auth";
        public static final String ME = "me";
        public static final String ADMIN = "admin";
        public static final String DELIVERY = "delivery";
        public static final String INVENTORY = "inventory";
        public static final String REQUESTS = "requests";
        public static final String REPORTING = "reporting";

        private Module() {
        }
    }

    public static final class Status {
        public static final String READY = "ready";
        public static final String UNAVAILABLE = "unavailable";

        private Status() {
        }
    }

    public record ModulePayload<T>(String module, String status, T data) {
        public static <T> ModulePayload<T> of(String module, String status, T data) {
            return new ModulePayload<>(module, status, data);
        }
    }

    public record NoData() {
    }

    public record ListData<T>(List<T> items) {
    }

    public record ActionResult(boolean success, String action) {
    }

    public record ActionDetail(boolean success, String action, String type, String referenceId) {
    }

    public static <T> ModulePayload<T> ready(String module, T data) {
        return ModulePayload.of(module, Status.READY, data);
    }

    public static <T> ModulePayload<T> unavailable(String module, T data) {
        return ModulePayload.of(module, Status.UNAVAILABLE, data);
    }

    public static <T> List<T> emptyList() {
        return List.of();
    }

    public static NoData noData() {
        return new NoData();
    }

    public static <T> ListData<T> listData(List<T> items) {
        return new ListData<>(items);
    }

    public static <T> ListData<T> emptyListData() {
        return listData(emptyList());
    }

    public static ActionResult actionResult(boolean success, String action) {
        return new ActionResult(success, action);
    }

    public static ActionDetail actionDetail(boolean success, String action, String type, String referenceId) {
        return new ActionDetail(success, action, type, referenceId);
    }
}
