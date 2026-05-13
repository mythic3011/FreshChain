package com.freshchain.requests.api;

import com.freshchain.shared.web.ApiServletSupport;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(name = "RequestsApiServlet", urlPatterns = "/api/v1/requests/*")
public class RequestsApiServlet extends ApiServletSupport {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!requireAuthenticatedSession(req, resp)) {
            return;
        }
        writeJson(resp, "{\"module\":\"requests\",\"status\":\"ready\"}");
    }
}
