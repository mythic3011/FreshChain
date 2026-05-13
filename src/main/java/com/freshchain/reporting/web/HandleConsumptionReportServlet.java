package com.freshchain.reporting.web;

import com.freshchain.shared.web.DomainKeys;
import com.freshchain.shared.web.RolePolicy;
import com.freshchain.bean.DeliveryBean;
import com.freshchain.reporting.service.ConsumptionReportService;
import com.freshchain.shared.web.ServletGuards;
import com.freshchain.shared.web.WebRoutes;
import com.freshchain.reporting.web.ReportingWebDependencies;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import com.freshchain.shared.web.WebServletSupport;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

@WebServlet(name = "HandleConsumptionReportServlet", urlPatterns = {WebRoutes.Endpoint.CONSUMPTION_REPORT})
public class HandleConsumptionReportServlet extends WebServletSupport {
    @FunctionalInterface
    private interface ReportActionHandler {
        boolean handle(HttpServletRequest request, HttpServletResponse response) throws IOException;
    }

    private ConsumptionReportService consumptionReportService;
    private Map<String, ReportActionHandler> actions;

    @Override
    public void init() {
        ReportingWebDependencies deps = ReportingWebDependencies.from(getServletContext());
        consumptionReportService = deps.consumptionReportService();
        actions = Map.of(DomainKeys.Action.DOWNLOAD_CSV, this::handleDownloadCsv);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (ServletGuards.requireRoles(request, response, RolePolicy.REPORT_VIEWERS) == null) {
            return;
        }

        String action = paramOrNull(request, DomainKeys.Param.ACTION);
        ReportActionHandler actionHandler = action == null ? null : actions.get(action);
        if (actionHandler != null && actionHandler.handle(request, response)) {
            return;
        }
        
        String filterType = paramOrNull(request, DomainKeys.Param.FILTER_TYPE);
        String filterValue = paramOrNull(request, DomainKeys.Param.FILTER_VALUE);
        String season = paramOrNull(request, DomainKeys.Param.SEASON);
        
        ArrayList<DeliveryBean> consumptionRecords = consumptionReportService.queryConsumptionRecords(filterType, filterValue, season);
        HashMap<String, Integer> seasonalConsumption = consumptionReportService.calculateSeasonalConsumption(consumptionRecords);
        HashMap<String, Double> skuForecast = consumptionReportService.calculateSkuForecast(consumptionRecords);
        
        reqAttr(request, DomainKeys.Attr.CONSUMPTION_RECORDS, consumptionRecords);
        reqAttr(request, DomainKeys.Attr.SEASONAL_CONSUMPTION, seasonalConsumption);
        reqAttr(request, DomainKeys.Attr.SKU_FORECAST, skuForecast);
        
        forward(request, response, WebRoutes.Jsp.CONSUMPTION_REPORT);
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        doGet(request, response);
    }

    private boolean handleDownloadCsv(HttpServletRequest request, HttpServletResponse response) throws IOException {
        downloadCsvReport(request, response);
        return true;
    }
    
    private void downloadCsvReport(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String filterType = paramOrNull(request, DomainKeys.Param.FILTER_TYPE);
        String filterValue = paramOrNull(request, DomainKeys.Param.FILTER_VALUE);
        String season = paramOrNull(request, DomainKeys.Param.SEASON);
        
        ArrayList<DeliveryBean> consumptionRecords = consumptionReportService.queryConsumptionRecords(filterType, filterValue, season);
        
        asAttachment(response, "consumption_report.csv", "text/csv");
        
        PrintWriter writer = writer(response);
        
        writer.println("Delivery ID,Fruit ID,From Location,To Location,Delivered At,Status");
        
        for (DeliveryBean delivery : consumptionRecords) {
            StringBuilder line = new StringBuilder();
            line.append(delivery.getDeliveryId()).append(",");
            line.append(delivery.getFruitId()).append(",");
            line.append(delivery.getFromLocation()).append(",");
            line.append(delivery.getToLocation()).append(",");
            line.append(delivery.getDeliveredAt()).append(",");
            line.append(delivery.getDeliveredTime() != null ? "Delivered" : "Delivering");
            
            writer.println(line);
        }
        
        writer.flush();
        writer.close();
    }
}
