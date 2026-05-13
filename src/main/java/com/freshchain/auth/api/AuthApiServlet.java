package com.freshchain.auth.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.freshchain.bean.UserBean;
import com.freshchain.auth.service.AuthService;
import com.freshchain.auth.web.AuthWebDependencies;
import com.freshchain.shared.web.ApiWeb;
import com.freshchain.shared.web.ApiServletSupport;
import com.freshchain.shared.web.AppMessages;
import com.freshchain.shared.web.DomainKeys;
import com.freshchain.shared.web.ProblemResponseWriter;
import com.freshchain.shared.web.docs.ApiEndpoint;
import com.freshchain.shared.web.api.AuthLoginRequest;
import com.freshchain.shared.web.api.AuthLogoutRequest;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@WebServlet(name = "AuthApiServlet", urlPatterns = ApiWeb.Route.AUTH)
public class AuthApiServlet extends ApiServletSupport {
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final String AUTH_LOGIN_API_PATH = "/api/v1/auth/login";

    private transient AuthService authService;

    @Override
    public void init() {
        authService = AuthWebDependencies.from(getServletContext()).authService();
    }

    @Override
    @ApiEndpoint(method = "GET", subPath = "/providers", summary = "Get enabled auth providers",
            responseType = ProviderRegistry.class,
            responseExample = "api-docs/examples/auth-providers-response.json",
            tags = {"auth"})
    @ApiEndpoint(method = "GET", subPath = "/session", summary = "Get current session",
            responseType = SessionResponse.class,
            responseExample = "api-docs/examples/auth-session-response.json",
            tags = {"auth"})
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String path = req.getPathInfo();
        if (ApiWeb.AuthPath.PROVIDERS.equals(path)) {
            writeProviderRegistry(req, resp);
            return;
        }
        if (path == null || ApiWeb.AuthPath.ROOT.equals(path) || ApiWeb.AuthPath.SESSION.equals(path)) {
            writeSessionResponse(req, resp);
            return;
        }
        writeNotFound(req, resp, AppMessages.unsupportedEndpoint("auth"));
    }

    @Override
    @ApiEndpoint(method = "POST", subPath = "/login", summary = "Sign in with credentials provider",
            requestType = AuthLoginRequest.class,
            responseType = SessionResponse.class,
            requestExample = "api-docs/examples/auth-login-request.json",
            responseExample = "api-docs/examples/auth-login-response.json",
            tags = {"auth"})
    @ApiEndpoint(method = "POST", subPath = "/logout", summary = "Sign out current session",
            requestType = AuthLogoutRequest.class,
            responseType = LogoutResponse.class,
            requestExample = "api-docs/examples/auth-logout-request.json",
            responseExample = "api-docs/examples/auth-logout-response.json",
            tags = {"auth"},
            requiresCsrf = true)
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String path = req.getPathInfo();
        if (ApiWeb.AuthPath.LOGIN.equals(path)) {
            handleLogin(req, resp);
            return;
        }
        if (ApiWeb.AuthPath.LOGOUT.equals(path)) {
            try {
                readJsonBody(req, AuthLogoutRequest.class);
            } catch (IOException ex) {
                writeBadRequestProblem(req, resp, "Invalid JSON request body.");
                return;
            }
            invalidateSession(req);
            writeJson(req, resp, new LogoutResponse(true));
            return;
        }
        writeNotFound(req, resp, AppMessages.unsupportedEndpoint("auth"));
    }

    private void writeSessionResponse(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        UserBean user = authenticatedUser(req);
        if (user == null) {
            writeJson(req, resp, new SessionResponse(false, null, csrfToken(req)));
            return;
        }
        writeJson(req, resp, new SessionResponse(true, toUserSession(user), csrfToken(req)));
    }

    private void writeProviderRegistry(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        List<AuthProvider> providers = new ArrayList<>();
        String ssoStartUrl = normalize(System.getenv("FRESHCHAIN_SSO_START_URL"));
        if (!ssoStartUrl.isEmpty()) {
            providers.add(new AuthProvider("sso", "redirect", "Single Sign-On", true, 10, ssoStartUrl, null));
        }
        providers.add(new AuthProvider("credentials", "credentials", "Username & Password", true, 20, null, AUTH_LOGIN_API_PATH));

        providers.sort(Comparator.comparingInt(AuthProvider::priority));

        String defaultProvider = providers.stream()
                .filter(AuthProvider::enabled)
                .min(Comparator.comparingInt(AuthProvider::priority))
                .map(AuthProvider::id)
                .orElse("credentials");

        writeJson(req, resp, new ProviderRegistry(defaultProvider, providers));
    }

    private void handleLogin(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        AuthLoginRequest payload = OBJECT_MAPPER.readValue(req.getInputStream(), AuthLoginRequest.class);
        String providerId = normalize(payload.providerId());
        if (!providerId.isEmpty() && !"credentials".equals(providerId)) {
            ProblemResponseWriter.write(
                    resp,
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Bad Request",
                    "Unsupported login provider.",
                    req.getRequestURI(),
                    requestId(req)
            );
            return;
        }

        UserBean user = authService.authenticate(normalize(payload.username()), normalize(payload.password())).orElse(null);
        if (user == null) {
            ProblemResponseWriter.writeUnauthorized(resp, req.getRequestURI(), requestId(req));
            return;
        }

        HttpSession session = req.getSession(true);
        session.setAttribute(DomainKeys.Attr.USER, user);

        writeJson(req, resp, new SessionResponse(true, toUserSession(user), csrfToken(req)));
    }

    private static UserSession toUserSession(UserBean user) {
        return new UserSession(
                nullToEmpty(user.getUsername()),
                nullToEmpty(user.getRole()),
                nullToEmpty(user.getLocationId()),
                nullToEmpty(user.getLocationType())
        );
    }

    private static String csrfToken(HttpServletRequest req) {
        Object token = req.getAttribute("csrfToken");
        return token == null ? "" : token.toString();
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim();
    }

    private record LogoutResponse(boolean ok) {
    }

    private record SessionResponse(boolean authenticated, UserSession user, String csrfToken) {
    }

    private record ProviderRegistry(String defaultProvider, List<AuthProvider> providers) {
    }

    private record AuthProvider(
            String id,
            String type,
            String label,
            boolean enabled,
            int priority,
            String startUrl,
            String loginPath
    ) {
    }

    private record UserSession(String username, String role, String locationId, String locationType) {
    }
}
