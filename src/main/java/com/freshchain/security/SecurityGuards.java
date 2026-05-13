package com.freshchain.security;

import com.freshchain.shared.web.DomainKeys;
import com.freshchain.bean.UserBean;
import com.freshchain.shared.web.WebRoutes;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Set;

public final class SecurityGuards {
    private SecurityGuards() {
    }

    public static UserBean requireAuthenticatedUser(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null) {
            response.sendRedirect(request.getContextPath() + WebRoutes.Jsp.LOGIN);
            return null;
        }

        UserBean user = (UserBean) session.getAttribute(DomainKeys.Attr.USER);
        if (user == null) {
            response.sendRedirect(request.getContextPath() + WebRoutes.Jsp.LOGIN);
            return null;
        }

        return user;
    }

    public static boolean isAuthenticated(HttpServletRequest request) {
        return authenticatedUser(request) != null;
    }

    public static UserBean authenticatedUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        Object user = session.getAttribute(DomainKeys.Attr.USER);
        if (!(user instanceof UserBean)) {
            return null;
        }
        return (UserBean) user;
    }

    public static UserBean requireRole(HttpServletRequest request, HttpServletResponse response, Set<String> roles) throws IOException {
        UserBean user = requireAuthenticatedUser(request, response);
        if (user == null) {
            return null;
        }
        if (!roles.contains(user.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Insufficient privileges");
            return null;
        }
        return user;
    }
}
