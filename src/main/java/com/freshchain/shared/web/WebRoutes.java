package com.freshchain.shared.web;

public final class WebRoutes {
    private WebRoutes() {
    }

    public static final class App {
        public static final String ROOT = "/app/";
        public static final String ADMIN_HOME = "/app/admin";
        public static final String STORE_HOME = "/app/store";
        public static final String WAREHOUSE_HOME = "/app/warehouse";
        public static final String AUTH_FAILED = "/app/?failed=true";

        private App() {
        }
    }

    public static final class Action {
        public static final String ADD = DomainKeys.Action.ADD;
        public static final String CREATE = DomainKeys.Action.CREATE;
        public static final String EDIT = DomainKeys.Action.EDIT;
        public static final String UPDATE = DomainKeys.Action.UPDATE;
        public static final String DELETE = DomainKeys.Action.DELETE;

        private Action() {
        }
    }

}
