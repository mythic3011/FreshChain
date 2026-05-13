package com.freshchain.security;

import com.freshchain.shared.web.DomainKeys;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.security.SecureRandom;
import java.util.Base64;

@WebFilter("/*")
public class CsrfTokenFilter implements Filter {
    private static final String CSRF_TOKEN_KEY = "csrfToken";
    private static final String METHOD_POST = "POST";
    private static final String METHOD_PUT = "PUT";
    private static final String METHOD_PATCH = "PATCH";
    private static final String METHOD_DELETE = "DELETE";
    private static final String MSG_INVALID_CSRF_TOKEN = "Invalid CSRF token.";
    private static final String CSRF_HEADER = "X-CSRF-Token";

    public static final String CSRF_SESSION_KEY = CSRF_TOKEN_KEY;
    private static final SecureRandom RNG = new SecureRandom();

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        HttpSession session = req.getSession(true);
        String token = (String) session.getAttribute(CSRF_SESSION_KEY);
        if (token == null || token.isBlank()) {
            token = generateToken();
            session.setAttribute(CSRF_SESSION_KEY, token);
        }
        req.setAttribute(CSRF_SESSION_KEY, token);

        if (isStateChangingMethod(req.getMethod()) && !isCsrfExempt(req)) {
            String requestToken = req.getHeader(CSRF_HEADER);
            if (requestToken == null || requestToken.isBlank()) {
                requestToken = req.getParameter(CSRF_TOKEN_KEY);
            }
            if (requestToken == null || !requestToken.equals(token)) {
                res.sendError(HttpServletResponse.SC_FORBIDDEN, MSG_INVALID_CSRF_TOKEN);
                return;
            }
        }

        chain.doFilter(request, response);
    }

    private static boolean isStateChangingMethod(String method) {
        return METHOD_POST.equalsIgnoreCase(method) || METHOD_PUT.equalsIgnoreCase(method)
                || METHOD_PATCH.equalsIgnoreCase(method) || METHOD_DELETE.equalsIgnoreCase(method);
    }

    private static boolean isCsrfExempt(HttpServletRequest req) {
        return DomainKeys.Action.AUTHENTICATE.equals(req.getParameter(DomainKeys.Param.ACTION))
                || req.getRequestURI().endsWith("/api/v1/auth/login");
    }

    private static String generateToken() {
        byte[] bytes = new byte[32];
        RNG.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
