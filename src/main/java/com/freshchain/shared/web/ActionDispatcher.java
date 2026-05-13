package com.freshchain.shared.web;

import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

public final class ActionDispatcher {
    private ActionDispatcher() {
    }

    @FunctionalInterface
    public interface Handler {
        void handle() throws Exception;
    }

    public static void dispatch(String action, Map<String, Handler> handlers, Handler fallback)
            throws Exception {
        builder().handlers(handlers).fallback(fallback).build().dispatch(action);
    }

    public static void dispatchOrBadRequest(String action, Map<String, Handler> handlers, Handler fallback,
                                            HttpServletResponse response) throws IOException {
        try {
            dispatch(action, handlers, fallback);
        } catch (IllegalArgumentException ex) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, ex.getMessage());
        } catch (Exception ex) {
            if (ex instanceof IOException ioException) {
                throw ioException;
            }
            throw new IOException(AppMessages.ACTION_EXECUTION_FAILED, ex);
        }
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private final Map<String, Handler> handlers = new LinkedHashMap<>();
        private Handler fallback;

        private Builder() {
        }

        public Builder on(String action, Handler handler) {
            handlers.put(action, handler);
            return this;
        }

        public Builder handlers(Map<String, Handler> source) {
            handlers.putAll(source);
            return this;
        }

        public Builder fallback(Handler handler) {
            fallback = handler;
            return this;
        }

        public Dispatcher build() {
            return new Dispatcher(Map.copyOf(handlers), fallback);
        }
    }

    public static final class Dispatcher {
        private final Map<String, Handler> handlers;
        private final Handler fallback;

        private Dispatcher(Map<String, Handler> handlers, Handler fallback) {
            this.handlers = handlers;
            this.fallback = fallback;
        }

        public void dispatch(String action) throws Exception {
            Handler handler = action == null ? fallback : handlers.get(action);
            if (handler != null) {
                handler.handle();
                return;
            }
            throw new IllegalArgumentException(AppMessages.UNSUPPORTED_ACTION_DOT);
        }
    }
}
