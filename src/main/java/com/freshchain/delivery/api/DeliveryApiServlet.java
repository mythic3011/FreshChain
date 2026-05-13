package com.freshchain.delivery.api;

import com.freshchain.shared.web.ApiServletSupport;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(name = "DeliveryApiServlet", urlPatterns = "/api/v1/delivery/*")
public class DeliveryApiServlet extends ApiServletSupport {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!requireAuthenticatedSession(req, resp)) {
            return;
        }
        writeJson(resp, "{\"module\":\"delivery\",\"status\":\"ready\"}");
    }
}
