package com.freshchain.reporting.web;

import com.freshchain.shared.web.DomainKeys;
import com.freshchain.shared.web.RolePolicy;
import com.freshchain.bean.ReserveBean;
import com.freshchain.reporting.service.ReserveNeedsReportService;
import com.freshchain.reporting.web.ReportingWebDependencies;
import com.freshchain.shared.web.ServletGuards;
import com.freshchain.shared.web.WebRoutes;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import com.freshchain.shared.web.WebServletSupport;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;

@WebServlet(name = "ReserveReportServlet", urlPatterns = {WebRoutes.Endpoint.RESERVE_NEEDS})
public class ReserveReportServlet extends WebServletSupport {
    private ReserveNeedsReportService reserveNeedsReportService;

    public void init() {
        ReportingWebDependencies deps = ReportingWebDependencies.from(getServletContext());
        reserveNeedsReportService = deps.reserveNeedsReportService();
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (ServletGuards.requireRoles(request, response, RolePolicy.REPORT_VIEWERS) == null) {
            return;
        }
        handleReport(request, response);
    }
    
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (ServletGuards.requireRoles(request, response, RolePolicy.REPORT_VIEWERS) == null) {
            return;
        }
        handleReport(request, response);
    }

    private void handleReport(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String filterType = paramOrNull(request, DomainKeys.Param.FILTER_TYPE);
        String filterValue = paramOrNull(request, DomainKeys.Param.FILTER_VALUE);
        ArrayList<ReserveBean> reserveNeeds = reserveNeedsReportService.asArrayList(
                reserveNeedsReportService.resolveReserveNeeds(filterType, filterValue));
        HashMap<String, Integer> aggregatedNeeds = reserveNeedsReportService.aggregateNeeds(reserveNeeds);

        reqAttr(request, DomainKeys.Attr.RESERVE_NEEDS, reserveNeeds);
        reqAttr(request, DomainKeys.Attr.AGGREGATED_NEEDS, aggregatedNeeds);

        forward(request, response, WebRoutes.Jsp.RESERVE_NEEDS);
    }

}
