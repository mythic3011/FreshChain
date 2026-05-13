/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.freshchain.auth.web;

import com.freshchain.shared.web.DomainKeys;
import com.freshchain.shared.web.AppMessages;
/**
 * @author denys
 */

import com.freshchain.bean.UserBean;
import com.freshchain.auth.service.AuthService;
import com.freshchain.auth.service.RoleRouteResolver;
import com.freshchain.shared.web.ServletGuards;
import com.freshchain.shared.web.WebRoutes;
import com.freshchain.shared.web.ActionDispatcher;
import com.freshchain.auth.web.AuthWebDependencies;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import com.freshchain.shared.web.WebServletSupport;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Map;


@WebServlet(name = "LoginController", urlPatterns = {WebRoutes.Endpoint.LOGIN})
public class LoginController extends WebServletSupport {

    private AuthService authService;
    private RoleRouteResolver roleRouteResolver;

    @Override
    public void init() {
        AuthWebDependencies deps = AuthWebDependencies.from(getServletContext());
        authService = deps.authService();
        roleRouteResolver = RoleRouteResolver.defaultResolver();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!isAuthenticated(request)) {
            doLogin(request, response);
        } else {
            redirectToRolePage(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = paramOrNull(request, DomainKeys.Param.ACTION);

        if (!ServletGuards.isAuthenticated(request) && !DomainKeys.Action.AUTHENTICATE.equals(action)) {
            doLogin(request, response);
            return;
        }

        Map<String, ActionDispatcher.Handler> postActions = Map.of(
                DomainKeys.Action.AUTHENTICATE, () -> doAuthenticate(request, response),
                DomainKeys.Action.LOGOUT, () -> doLogout(request, response)
        );
        ActionDispatcher.dispatchOrBadRequest(action, postActions, null, response);
    }

    private void doAuthenticate(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = paramOrNull(request, DomainKeys.Param.USERNAME);
        String password = paramOrNull(request, DomainKeys.Param.PASSWORD);

        UserBean user = authService.authenticate(username, password).orElse(null);
        if (user != null) {
            request.getSession(true);
            invalidateSession(request);
            HttpSession session = request.getSession(true);
            sessionAttr(request, DomainKeys.Session.USER, user);
            session.setMaxInactiveInterval(15 * 60);
            redirectToRolePage(request, response);
        } else {
            redirect(request, response, WebRoutes.Jsp.LOGIN + "?failed=true");
        }
    }

    private void doLogin(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        forward(request, response, WebRoutes.Jsp.LOGIN);
    }

    private void doLogout(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        invalidateSession(request);
        doLogin(request, response);
    }

    private void redirectToRolePage(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        UserBean user = authenticatedUser(request);
        if (user != null) {
            String role = user.getRole();
            String path = roleRouteResolver.resolve(role).orElse(WebRoutes.Jsp.LOGIN + "?failed=true");
            response.sendRedirect(request.getContextPath() + path);
            return;
        }
        badRequest(response, AppMessages.UNSUPPORTED_ACTION);
    }
}
