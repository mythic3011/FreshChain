package com.freshchain.shared.web;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Optional;
import com.freshchain.bean.UserBean;
import com.freshchain.shared.errors.AppException;
import com.freshchain.shared.errors.DomainValidationException;

public abstract class WebServletSupport extends HttpServlet {

    protected String paramOrNull(HttpServletRequest request, String name) {
        return WebInput.param(request, name).orElse(null);
    }

    protected String paramOrDefault(HttpServletRequest request, String name, String defaultValue) {
        return WebInput.paramOrDefault(request, name, defaultValue);
    }

    protected String requiredParam(HttpServletRequest request, String name) {
        return WebInput.requiredParam(request, name);
    }

    protected int requiredPositiveIntParam(HttpServletRequest request, String name) {
        return WebInput.requiredPositiveIntParam(request, name);
    }

    protected boolean hasParam(HttpServletRequest request, String name) {
        return WebInput.hasParam(request, name);
    }

    protected String sessionStringOrNull(HttpServletRequest request, String name) {
        return WebInput.sessionString(request, name).orElse(null);
    }

    protected String requiredSessionString(HttpServletRequest request, String name) {
        return WebInput.requiredSessionString(request, name);
    }

    protected void redirect(HttpServletRequest request, HttpServletResponse response, String relativePath) throws IOException {
        ResponseHelper.redirect(request, response, relativePath);
    }

    protected void forward(HttpServletRequest request, HttpServletResponse response, String viewPath)
            throws ServletException, IOException {
        RequestDispatcher dispatcher = request.getRequestDispatcher(viewPath);
        dispatcher.forward(request, response);
    }

    protected void writeJson(HttpServletResponse response, int statusCode, String json) throws IOException {
        ResponseHelper.json(response, statusCode, json);
    }

    protected void asAttachment(HttpServletResponse response, String fileName, String contentType) {
        ResponseHelper.asAttachment(response, fileName, contentType);
    }

    protected void badRequest(HttpServletResponse response, String message) throws IOException {
        ResponseHelper.error(response, HttpServletResponse.SC_BAD_REQUEST, message);
    }

    protected void serverError(HttpServletResponse response, String message) throws IOException {
        ResponseHelper.error(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, message);
    }

    protected PrintWriter writer(HttpServletResponse response) throws IOException {
        return response.getWriter();
    }

    protected void reqAttr(HttpServletRequest request, String name, Object value) {
        WebAttributes.reqSet(request, name, value);
    }

    protected <T> Optional<T> reqAttr(HttpServletRequest request, String name, Class<T> type) {
        return WebAttributes.reqGet(request, name, type);
    }

    protected void sessionAttr(HttpServletRequest request, String name, Object value) {
        WebAttributes.sessionSet(request, name, value);
    }

    protected <T> Optional<T> sessionAttr(HttpServletRequest request, String name, Class<T> type) {
        return WebAttributes.sessionGet(request, name, type);
    }

    protected void removeSessionAttr(HttpServletRequest request, String name) {
        WebAttributes.sessionRemove(request, name);
    }

    protected boolean hasSession(HttpServletRequest request) {
        return WebAttributes.hasSession(request);
    }

    protected void invalidateSession(HttpServletRequest request) {
        WebAttributes.invalidateSession(request);
    }

    protected boolean isAuthenticated(HttpServletRequest request) {
        return ServletGuards.isAuthenticated(request);
    }

    protected UserBean authenticatedUser(HttpServletRequest request) {
        return ServletGuards.authenticatedUser(request);
    }

    protected void handleException(HttpServletResponse response, Exception ex) throws IOException {
        if (ex instanceof DomainValidationException) {
            DomainValidationException domainValidationException = (DomainValidationException) ex;
            ResponseHelper.error(response, domainValidationException.getStatus(), domainValidationException.getMessage());
            return;
        }
        if (ex instanceof AppException) {
            AppException appException = (AppException) ex;
            ResponseHelper.error(response, appException.getStatus(), appException.getMessage());
            return;
        }
        ResponseHelper.error(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, AppMessages.UNEXPECTED_SERVER_ERROR);
    }
}
