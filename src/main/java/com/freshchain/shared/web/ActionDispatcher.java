package com.freshchain.shared.web;

import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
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
        Handler handler = action == null ? fallback : handlers.get(action);
        if (handler != null) {
            handler.handle();
            return;
        }
        throw new IllegalArgumentException(AppMessages.UNSUPPORTED_ACTION_DOT);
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
}
