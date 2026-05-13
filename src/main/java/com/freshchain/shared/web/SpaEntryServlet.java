package com.freshchain.shared.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(name = "SpaEntryServlet", urlPatterns = {"/app", "/app/*"})
public class SpaEntryServlet extends WebServletSupport {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // Let container static handling serve real assets under /app/*.
        String path = req.getRequestURI().substring(req.getContextPath().length());
        if (path.startsWith("/app/") && path.contains(".")) {
            RequestDispatcher defaultDispatcher = req.getServletContext().getNamedDispatcher("default");
            if (defaultDispatcher != null) {
                defaultDispatcher.forward(req, resp);
                return;
            }
        }
        forward(req, resp, "/app/index.html");
    }
}
