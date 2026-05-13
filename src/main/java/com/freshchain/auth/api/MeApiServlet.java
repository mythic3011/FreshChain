package com.freshchain.auth.api;

import com.freshchain.bean.UserBean;
import com.freshchain.shared.web.ApiServletSupport;
import com.freshchain.shared.web.ProblemResponseWriter;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(name = "MeApiServlet", urlPatterns = "/api/v1/me")
public class MeApiServlet extends ApiServletSupport {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        UserBean user = authenticatedUser(req);
        if (user == null) {
            ProblemResponseWriter.writeUnauthorized(resp, req.getRequestURI());
            return;
        }
        writeJson(resp, "{\"username\":\"" + escape(user.getUsername())
                + "\",\"role\":\"" + escape(user.getRole())
                + "\",\"locationId\":\"" + escape(nullToEmpty(user.getLocationId()))
                + "\",\"locationType\":\"" + escape(nullToEmpty(user.getLocationType())) + "\"}");
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private static String escape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
