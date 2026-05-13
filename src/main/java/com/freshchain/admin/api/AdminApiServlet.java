package com.freshchain.admin.api;

import com.freshchain.shared.web.ApiServletSupport;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(name = "AdminApiServlet", urlPatterns = "/api/v1/admin/*")
public class AdminApiServlet extends ApiServletSupport {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!requireAuthenticatedSession(req, resp)) {
            return;
        }
        writeJson(resp, "{\"module\":\"admin\",\"status\":\"ready\"}");
    }
}
