package com.freshchain.auth.api;

import com.freshchain.bean.UserBean;
import com.freshchain.shared.web.ApiServletSupport;
import com.freshchain.shared.web.ProblemResponseWriter;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(name = "AuthApiServlet", urlPatterns = "/api/v1/auth/*")
public class AuthApiServlet extends ApiServletSupport {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String path = req.getPathInfo();
        if (path == null || "/".equals(path) || "/session".equals(path)) {
            writeSessionResponse(req, resp);
            return;
        }
        ProblemResponseWriter.write(resp, HttpServletResponse.SC_NOT_FOUND, "Not Found", "Unsupported auth endpoint.", req.getRequestURI());
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String path = req.getPathInfo();
        if ("/logout".equals(path)) {
            invalidateSession(req);
            writeJson(resp, "{\"ok\":true}");
            return;
        }
        ProblemResponseWriter.write(resp, HttpServletResponse.SC_NOT_FOUND, "Not Found", "Unsupported auth endpoint.", req.getRequestURI());
    }

    private void writeSessionResponse(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        UserBean user = authenticatedUser(req);
        if (user == null) {
            writeJson(resp, "{\"authenticated\":false}");
            return;
        }
        writeJson(resp, "{\"authenticated\":true,\"user\":{\"username\":\"" + escape(user.getUsername())
                + "\",\"role\":\"" + escape(user.getRole())
                + "\",\"locationId\":\"" + escape(nullToEmpty(user.getLocationId()))
                + "\",\"locationType\":\"" + escape(nullToEmpty(user.getLocationType()))
                + "\"},\"csrfToken\":\"" + escape(csrfToken(req)) + "\"}");
    }

    private static String csrfToken(HttpServletRequest req) {
        Object token = req.getAttribute("csrfToken");
        return token == null ? "" : token.toString();
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private static String escape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
