package com.freshchain.reporting.api;

import com.freshchain.bean.ReserveBean;
import com.freshchain.reporting.service.ReserveNeedsReportService;
import com.freshchain.reporting.web.ReportingWebDependencies;
import com.freshchain.shared.web.ApiWeb;
import com.freshchain.shared.web.ApiServletSupport;
import com.freshchain.shared.web.DomainKeys;
import com.freshchain.shared.web.RolePolicy;
import com.freshchain.shared.web.docs.ApiEndpoint;
import com.freshchain.shared.web.api.ReportingApiDtos.AggregatedNeedItem;
import com.freshchain.shared.web.api.ReportingApiDtos.ReportFilters;
import com.freshchain.shared.web.api.ReportingApiDtos.ReportingData;
import com.freshchain.shared.web.api.ReportingApiDtos.ReserveNeedItem;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet(name = "ReportingApiServlet", urlPatterns = ApiWeb.Route.REPORTING)
public class ReportingApiServlet extends ApiServletSupport {
    private ReserveNeedsReportService reserveNeedsReportService;

    @Override
    public void init() {
        reserveNeedsReportService = ReportingWebDependencies.from(getServletContext()).reserveNeedsReportService();
    }

    @Override
    @ApiEndpoint(method = "GET", summary = "Reporting module payload",
            responseType = ReportingData.class,
            responseExample = "api-docs/examples/reporting-get-response.json",
            tags = {"reporting"})
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (requireApiRole(req, resp, RolePolicy.REPORT_VIEWERS) == null) {
            return;
        }

        String filterType = paramOrNull(req, DomainKeys.Param.FILTER_TYPE);
        String filterValue = paramOrNull(req, DomainKeys.Param.FILTER_VALUE);
        List<ReserveBean> reserveNeeds = reserveNeedsReportService.resolveReserveNeeds(filterType, filterValue);
        HashMap<String, Integer> aggregatedNeeds = reserveNeedsReportService.aggregateNeeds(reserveNeeds);

        writeJson(req, resp, ApiWeb.ready(
                ApiWeb.Module.REPORTING,
                new ReportingData(
                        new ReportFilters(nullToEmpty(filterType), nullToEmpty(filterValue)),
                        toReserveNeeds(reserveNeeds),
                        toAggregatedNeeds(aggregatedNeeds)
                )
        ));
    }

    private static List<ReserveNeedItem> toReserveNeeds(List<ReserveBean> reserveNeeds) {
        List<ReserveNeedItem> items = new ArrayList<>(reserveNeeds.size());
        for (ReserveBean reserve : reserveNeeds) {
            items.add(new ReserveNeedItem(
                    nullToEmpty(reserve.getReservationId()),
                    nullToEmpty(reserve.getFruitId()),
                    nullToEmpty(reserve.getShopId()),
                    nullToEmpty(reserve.getQuantity()),
                    nullToEmpty(reserve.getStatus()),
                    toIso(reserve.getReserveDate())
            ));
        }
        return items;
    }

    private static List<AggregatedNeedItem> toAggregatedNeeds(Map<String, Integer> aggregatedNeeds) {
        List<Map.Entry<String, Integer>> entries = new ArrayList<>(aggregatedNeeds.entrySet());
        entries.sort(Comparator.comparing(Map.Entry::getKey));

        List<AggregatedNeedItem> items = new ArrayList<>(entries.size());
        for (Map.Entry<String, Integer> entry : entries) {
            items.add(new AggregatedNeedItem(nullToEmpty(entry.getKey()), entry.getValue()));
        }
        return items;
    }

    private static String toIso(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof java.sql.Date date) {
            return date.toLocalDate().toString();
        }
        if (value instanceof Timestamp timestamp) {
            return timestamp.toInstant().toString();
        }
        if (value instanceof LocalDate date) {
            return date.toString();
        }
        if (value instanceof LocalDateTime dateTime) {
            return dateTime.toString();
        }
        if (value instanceof Date date) {
            return date.toInstant().toString();
        }
        return value.toString();
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

}
