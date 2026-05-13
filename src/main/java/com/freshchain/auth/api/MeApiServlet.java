package com.freshchain.auth.api;

import com.freshchain.bean.UserBean;
import com.freshchain.shared.web.ApiWeb;
import com.freshchain.shared.web.ApiServletSupport;
import com.freshchain.shared.web.ProblemResponseWriter;
import com.freshchain.shared.web.docs.ApiEndpoint;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(name = "MeApiServlet", urlPatterns = ApiWeb.Route.ME)
public class MeApiServlet extends ApiServletSupport {

    @Override
    @ApiEndpoint(method = "GET", summary = "Current user profile",
            responseType = MeResponse.class,
            responseExample = "api-docs/examples/me-get-response.json",
            tags = {"auth"})
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        UserBean user = authenticatedUser(req);
        if (user == null) {
            ProblemResponseWriter.writeUnauthorized(resp, req.getRequestURI(), requestId(req));
            return;
        }
        writeJson(req, resp, new MeResponse(
                nullToEmpty(user.getUsername()),
                nullToEmpty(user.getRole()),
                nullToEmpty(user.getLocationId()),
                nullToEmpty(user.getLocationType())
        ));
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private record MeResponse(String username, String role, String locationId, String locationType) {
    }
}
