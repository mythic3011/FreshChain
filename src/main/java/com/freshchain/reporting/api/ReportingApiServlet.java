package com.freshchain.reporting.api;

import com.freshchain.shared.web.ApiServletSupport;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(name = "ReportingApiServlet", urlPatterns = "/api/v1/reporting/*")
public class ReportingApiServlet extends ApiServletSupport {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!requireAuthenticatedSession(req, resp)) {
            return;
        }
        writeJson(resp, "{\"module\":\"reporting\",\"status\":\"ready\"}");
    }
}
