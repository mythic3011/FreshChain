package com.freshchain.inventory.api;

import com.freshchain.shared.web.ApiServletSupport;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(name = "InventoryApiServlet", urlPatterns = "/api/v1/inventory/*")
public class InventoryApiServlet extends ApiServletSupport {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!requireAuthenticatedSession(req, resp)) {
            return;
        }
        writeJson(resp, "{\"module\":\"inventory\",\"status\":\"ready\"}");
    }
}
