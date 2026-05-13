package com.freshchain.shared.web;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebFilter("/api/v1/*")
public class ApiRequestLoggingFilter implements Filter {
    private static final Logger LOGGER = Logger.getLogger(ApiRequestLoggingFilter.class.getName());
    private static final String REQUEST_ID_HEADER = "X-Request-Id";

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        String requestId = resolveRequestId(req);
        req.setAttribute(DomainKeys.Attr.API_REQUEST_ID, requestId);
        res.setHeader(REQUEST_ID_HEADER, requestId);

        long startedAt = System.currentTimeMillis();
        String method = req.getMethod();
        String uri = req.getRequestURI();
        String query = req.getQueryString();
        String remote = req.getRemoteAddr();
        String target = query == null || query.isBlank() ? uri : uri + "?" + query;

        LOGGER.info(() -> String.format("api.request.start requestId=%s method=%s target=%s remote=%s",
                requestId, method, target, remote));

        try {
            chain.doFilter(request, response);
            int status = res.getStatus();
            long elapsedMs = System.currentTimeMillis() - startedAt;
            LOGGER.info(() -> String.format("api.request.end requestId=%s status=%d elapsedMs=%d method=%s target=%s",
                    requestId, status, elapsedMs, method, target));
        } catch (IOException | ServletException ex) {
            long elapsedMs = System.currentTimeMillis() - startedAt;
            LOGGER.log(Level.SEVERE, String.format(
                    "api.request.error requestId=%s elapsedMs=%d method=%s target=%s",
                    requestId, elapsedMs, method, target), ex);
            throw ex;
        } catch (RuntimeException ex) {
            long elapsedMs = System.currentTimeMillis() - startedAt;
            LOGGER.log(Level.SEVERE, String.format(
                    "api.request.error requestId=%s elapsedMs=%d method=%s target=%s",
                    requestId, elapsedMs, method, target), ex);
            throw ex;
        }
    }

    private static String resolveRequestId(HttpServletRequest req) {
        String headerValue = req.getHeader(REQUEST_ID_HEADER);
        if (headerValue == null || headerValue.isBlank()) {
            return UUID.randomUUID().toString();
        }
        return headerValue.trim();
    }
}
