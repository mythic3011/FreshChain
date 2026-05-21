package com.freshchain.reporting.web;

import com.freshchain.reporting.repository.JpaConsumptionReportRepository;
import com.freshchain.reporting.repository.JpaReserveNeedsReportRepository;
import com.freshchain.reporting.service.ConsumptionReportService;
import com.freshchain.reporting.service.ReportingInsightService;
import com.freshchain.reporting.service.ReserveNeedsReportService;
import jakarta.servlet.ServletContext;

public final class ReportingWebDependencies {
    private ReportingWebDependencies() {
    }

    public static ReportingWebDependencies from(ServletContext context) {
        return new ReportingWebDependencies();
    }

    public ConsumptionReportService consumptionReportService() {
        return new ConsumptionReportService(new JpaConsumptionReportRepository());
    }

    public ReserveNeedsReportService reserveNeedsReportService() {
        return new ReserveNeedsReportService(new JpaReserveNeedsReportRepository());
    }

    public ReportingInsightService reportingInsightService() {
        return new ReportingInsightService();
    }
}
