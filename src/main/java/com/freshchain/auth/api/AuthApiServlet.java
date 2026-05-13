package com.freshchain.auth.api;

import com.freshchain.shared.web.ApiServletSupport;
import com.freshchain.shared.web.ServletGuards;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(name = "AuthApiServlet", urlPatterns = "/api/v1/auth/*")
public class AuthApiServlet extends ApiServletSupport {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        boolean authenticated = ServletGuards.isAuthenticated(req);
        writeJson(resp, "{\"module\":\"auth\",\"authenticated\":" + authenticated + "}");
    }
}
