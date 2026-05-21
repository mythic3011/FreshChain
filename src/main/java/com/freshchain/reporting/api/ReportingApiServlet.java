package com.freshchain.reporting.api;

import com.freshchain.admin.service.AdminCityService;
import com.freshchain.admin.service.AdminCountryService;
import com.freshchain.admin.service.AdminShopService;
import com.freshchain.admin.service.AdminWarehouseService;
import com.freshchain.admin.web.AdminWebDependencies;
import com.freshchain.bean.DeliveryBean;
import com.freshchain.bean.ReserveBean;
import com.freshchain.bean.UserBean;
import com.freshchain.inventory.service.InventoryFruitService;
import com.freshchain.reporting.service.ConsumptionReportService;
import com.freshchain.reporting.service.ReportingInsightService;
import com.freshchain.reporting.service.ReserveNeedsReportService;
import com.freshchain.reporting.web.ReportingWebDependencies;
import com.freshchain.shared.web.ApiServletSupport;
import com.freshchain.shared.web.ApiWeb;
import com.freshchain.shared.web.DomainTypes;
import com.freshchain.shared.web.ProblemResponseWriter;
import com.freshchain.shared.web.RoleNames;
import com.freshchain.shared.web.RolePolicy;
import com.freshchain.shared.web.api.ApiDateFormatter;
import com.freshchain.shared.web.api.ReportingApiDtos.ActiveFilters;
import com.freshchain.shared.web.api.ReportingApiDtos.AggregatedNeedItem;
import com.freshchain.shared.web.api.ReportingApiDtos.ConsumptionData;
import com.freshchain.shared.web.api.ReportingApiDtos.DeliveryItem;
import com.freshchain.shared.web.api.ReportingApiDtos.DemandData;
import com.freshchain.shared.web.api.ReportingApiDtos.ForecastData;
import com.freshchain.shared.web.api.ReportingApiDtos.InsightItem;
import com.freshchain.shared.web.api.ReportingApiDtos.LeadTimeSignalItem;
import com.freshchain.shared.web.api.ReportingApiDtos.LocationCountItem;
import com.freshchain.shared.web.api.ReportingApiDtos.RecommendationItem;
import com.freshchain.shared.web.api.ReportingApiDtos.ReportingData;
import com.freshchain.shared.web.api.ReportingApiDtos.ReportingExportRequest;
import com.freshchain.shared.web.api.ReportingApiDtos.ReportingExportResult;
import com.freshchain.shared.web.api.ReportingApiDtos.ReportingQueryData;
import com.freshchain.shared.web.api.ReportingApiDtos.ReportingQueryRequest;
import com.freshchain.shared.web.api.ReportingApiDtos.ReserveNeedItem;
import com.freshchain.shared.web.api.ReportingApiDtos.SeasonalityItem;
import com.freshchain.shared.web.api.ReportingApiDtos.SkuPressureItem;
import com.freshchain.shared.web.api.ReportingApiDtos.StatusCountItem;
import com.freshchain.shared.web.api.ReportingApiDtos.Summary;
import com.freshchain.shared.web.api.ReportingApiDtos.ThroughputItem;
import com.freshchain.shared.web.api.EntityIdentityDirectory;
import com.freshchain.shared.web.docs.ApiEndpoint;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@WebServlet(name = "ReportingApiServlet", urlPatterns = ApiWeb.Route.REPORTING)
public class ReportingApiServlet extends ApiServletSupport {
    private ReserveNeedsReportService reserveNeedsReportService;
    private ConsumptionReportService consumptionReportService;
    private ReportingInsightService reportingInsightService;
    private AdminCountryService adminCountryService;
    private AdminCityService adminCityService;
    private AdminShopService adminShopService;
    private AdminWarehouseService adminWarehouseService;
    private InventoryFruitService inventoryFruitService;

    @Override
    public void init() {
        ReportingWebDependencies dependencies = ReportingWebDependencies.from(getServletContext());
        reserveNeedsReportService = dependencies.reserveNeedsReportService();
        consumptionReportService = dependencies.consumptionReportService();
        reportingInsightService = dependencies.reportingInsightService();
        AdminWebDependencies adminDependencies = AdminWebDependencies.from(getServletContext());
        adminCountryService = adminDependencies.adminCountryService();
        adminCityService = adminDependencies.adminCityService();
        adminShopService = adminDependencies.adminShopService();
        adminWarehouseService = adminDependencies.adminWarehouseService();
        inventoryFruitService = adminDependencies.inventoryFruitService();
    }

    @Override
    @ApiEndpoint(
            method = "GET",
            summary = "Reporting module payload",
            responseType = ReportingData.class,
            responseExample = "api-docs/examples/reporting-get-response.json",
            tags = {"reporting"}
    )
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        UserBean user = requireApiRole(req, resp, RolePolicy.REPORT_VIEWERS);
        if (user == null) {
            return;
        }

        ReportingScope scope = resolveScope(user);
        if (!scope.allowedSectionSet().contains("demand")) {
            // Warehouse users do not have demand access.
            DemandData demand = new DemandData(List.of(), List.of(), List.of(), List.of());
            EntityIdentityDirectory identities = identityDirectory();
            ConsumptionData consumption = buildConsumptionData(scope.scopeType(), scope.scopeValue(), Map.of(), identities);
            ForecastData forecast = buildForecastData(consumption, identities);
            List<InsightItem> insights = reportingInsightService.buildInsights(demand, consumption, forecast);
            Summary summary = new Summary(
                    0,
                    0,
                    0,
                    (int) forecast.skuPressure().stream().filter(item -> item.pressure() >= 0.65).count()
            );
            ReportingData payload = new ReportingData(
                    resolveViewMode(user.getRole()),
                    scope.allowedSections(),
                    summary,
                    new ActiveFilters(scope.scopeType(), scope.scopeValue()),
                    insights,
                    demand,
                    consumption,
                    forecast
            );
            writeJson(req, resp, ApiWeb.ready(ApiWeb.Module.REPORTING, payload));
            return;
        }

        EntityIdentityDirectory identities = identityDirectory();
        DemandData demand = buildDemandData(scope.scopeType(), scope.scopeValue(), identities);
        ConsumptionData consumption = buildConsumptionData(scope.scopeType(), scope.scopeValue(), Map.of(), identities);
        if (RoleNames.STORE_STAFF.equals(user.getRole())) {
            consumption = new ConsumptionData(List.of(), consumption.seasonality(), consumption.throughput());
        }
        ForecastData forecast = buildForecastData(consumption, identities);
        List<InsightItem> insights = reportingInsightService.buildInsights(demand, consumption, forecast);

        Summary summary = new Summary(
                demand.reserveNeeds().size(),
                demand.aggregatedNeeds().size(),
                (int) demand.aggregatedNeeds().stream().filter(item -> item.totalQuantity() >= 30).count(),
                (int) forecast.skuPressure().stream().filter(item -> item.pressure() >= 0.65).count()
        );

        ReportingData payload = new ReportingData(
                resolveViewMode(user.getRole()),
                scope.allowedSections(),
                summary,
                new ActiveFilters(scope.scopeType(), scope.scopeValue()),
                insights,
                demand,
                consumption,
                forecast
        );
        writeJson(req, resp, ApiWeb.ready(ApiWeb.Module.REPORTING, payload));
    }

    @Override
    @ApiEndpoint(
            method = "POST",
            subPath = "/query",
            summary = "Query reporting section data",
            requestType = ReportingQueryRequest.class,
            responseType = ReportingQueryData.class,
            requestExample = "api-docs/examples/reporting-query-request.json",
            responseExample = "api-docs/examples/reporting-query-response.json",
            tags = {"reporting"},
            requiresCsrf = true
    )
    @ApiEndpoint(
            method = "POST",
            subPath = "/export",
            summary = "Export reporting section data",
            requestType = ReportingExportRequest.class,
            responseType = ReportingExportResult.class,
            requestExample = "api-docs/examples/reporting-export-request.json",
            responseExample = "api-docs/examples/reporting-export-response.json",
            tags = {"reporting"},
            requiresCsrf = true
    )
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        UserBean user = requireApiRole(req, resp, RolePolicy.REPORT_VIEWERS);
        if (user == null) {
            return;
        }

        String path = req.getPathInfo();
        if ("/query".equals(path)) {
            handleQuery(req, resp, user);
            return;
        }
        if ("/export".equals(path)) {
            handleExport(req, resp, user);
            return;
        }
        writeNotFound(req, resp, "Unsupported reporting endpoint.");
    }

    private void handleQuery(HttpServletRequest req, HttpServletResponse resp, UserBean user) throws IOException {
        ReportingQueryRequest body;
        try {
            body = readJsonBody(req, ReportingQueryRequest.class);
        } catch (IOException ex) {
            writeBadRequestProblem(req, resp, "Invalid JSON request body.");
            return;
        }

        String section = normalizeSection(body.section());
        ReportingScope enforcedScope = resolveScope(user);
        if (!enforcedScope.allowedSectionSet().contains(section)) {
            writeForbiddenProblem(req, resp);
            return;
        }
        String scopeType = enforcedScope.scopeType();
        String scopeValue = enforcedScope.scopeValue();
        Map<String, String> filters = body.filters() == null ? Map.of() : body.filters();
        EntityIdentityDirectory identities = identityDirectory();

        Object payload;
        Map<String, Integer> summary = new LinkedHashMap<>();
        List<InsightItem> insights;
        if ("demand".equals(section)) {
            DemandData demand = buildDemandData(scopeType, scopeValue, identities);
            payload = demand;
            summary.put("reserveRecordCount", demand.reserveNeeds().size());
            summary.put("aggregatedItemCount", demand.aggregatedNeeds().size());
            insights = reportingInsightService.buildInsights(
                    demand,
                    buildConsumptionData(scopeType, scopeValue, filters, identities),
                    buildForecastData(buildConsumptionData(scopeType, scopeValue, filters, identities), identities)
            );
        } else if ("consumption".equals(section)) {
            ConsumptionData consumption = buildConsumptionData(scopeType, scopeValue, filters, identities);
            payload = consumption;
            summary.put("deliveryCount", consumption.deliveries().size());
            summary.put("seasonalitySlots", consumption.seasonality().size());
            insights = reportingInsightService.buildInsights(
                    buildDemandData(scopeType, scopeValue, identities),
                    consumption,
                    buildForecastData(consumption, identities)
            );
        } else if ("forecast".equals(section)) {
            ConsumptionData consumption = buildConsumptionData(scopeType, scopeValue, filters, identities);
            ForecastData forecast = buildForecastData(consumption, identities);
            payload = forecast;
            summary.put("skuPressureCount", forecast.skuPressure().size());
            summary.put("recommendationCount", forecast.recommendations().size());
            insights = reportingInsightService.buildInsights(
                    buildDemandData(scopeType, scopeValue, identities),
                    consumption,
                    forecast
            );
        } else {
            writeBadRequestProblem(req, resp, "Unsupported reporting section.");
            return;
        }

        ReportingQueryData queryData = new ReportingQueryData(
                section,
                Map.of("scopeType", scopeType, "scopeValue", scopeValue),
                summary,
                insights,
                payload
        );
        writeJson(req, resp, ApiWeb.ready(ApiWeb.Module.REPORTING, queryData));
    }

    private void handleExport(HttpServletRequest req, HttpServletResponse resp, UserBean user) throws IOException {
        ReportingExportRequest body;
        try {
            body = readJsonBody(req, ReportingExportRequest.class);
        } catch (IOException ex) {
            writeBadRequestProblem(req, resp, "Invalid JSON request body.");
            return;
        }

        String exportType = normalize(body.exportType());
        ReportingScope enforcedScope = resolveScope(user);
        if (!enforcedScope.allowedSectionSet().contains(exportSection(exportType))) {
            writeForbiddenProblem(req, resp);
            return;
        }
        String scopeType = enforcedScope.scopeType();
        String scopeValue = enforcedScope.scopeValue();
        Map<String, String> filters = body.filters() == null ? Map.of() : body.filters();
        EntityIdentityDirectory identities = identityDirectory();

        int rows;
        switch (exportType) {
            case "reserve-needs-csv" -> rows = buildDemandData(scopeType, scopeValue, identities).reserveNeeds().size();
            case "demand-summary-csv" -> rows = buildDemandData(scopeType, scopeValue, identities).aggregatedNeeds().size();
            case "forecast-csv" -> rows = buildForecastData(buildConsumptionData(scopeType, scopeValue, filters, identities), identities).recommendations().size();
            default -> {
                writeBadRequestProblem(req, resp, "Unsupported export type.");
                return;
            }
        }

        ReportingExportResult result = new ReportingExportResult(
                exportType,
                ApiDateFormatter.toApiString(java.sql.Timestamp.from(java.time.Instant.now())),
                rows,
                "Export prepared using server-side reporting scope."
        );
        writeJson(req, resp, ApiWeb.ready(ApiWeb.Module.REPORTING, result));
    }

    private DemandData buildDemandData(String scopeType, String scopeValue, EntityIdentityDirectory identities) {
        String repositoryScope = "none".equals(scopeType) ? null : scopeType;
        String repositoryValue = scopeValue.isBlank() ? null : scopeValue;
        List<ReserveBean> reserves = reserveNeedsReportService.resolveReserveNeeds(repositoryScope, repositoryValue);
        HashMap<String, Integer> aggregated = reserveNeedsReportService.aggregateNeeds(reserves);

        List<ReserveNeedItem> reserveItems = toReserveNeeds(reserves, identities);
        List<AggregatedNeedItem> aggregatedItems = aggregated.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> new AggregatedNeedItem(entry.getKey(), entry.getValue(), identities.fruit(entry.getKey())))
                .toList();

        Map<String, Integer> byStatus = new LinkedHashMap<>();
        Map<String, Integer> byLocation = new LinkedHashMap<>();
        for (ReserveBean reserve : reserves) {
            String status = normalize(reserve.getStatus());
            if (status.isBlank()) {
                status = "Unknown";
            }
            byStatus.put(status, byStatus.getOrDefault(status, 0) + 1);
            String shopId = normalize(reserve.getShopId());
            byLocation.put(shopId, byLocation.getOrDefault(shopId, 0) + 1);
        }

        List<StatusCountItem> statusItems = byStatus.entrySet().stream()
                .map(entry -> new StatusCountItem(entry.getKey(), entry.getValue()))
                .toList();
        List<LocationCountItem> locationItems = byLocation.entrySet().stream()
                .map(entry -> new LocationCountItem(entry.getKey(), entry.getValue(), identities.shop(entry.getKey())))
                .toList();

        return new DemandData(aggregatedItems, reserveItems, statusItems, locationItems);
    }

    private ConsumptionData buildConsumptionData(String scopeType, String scopeValue, Map<String, String> filters, EntityIdentityDirectory identities) {
        String repositoryScope = "none".equals(scopeType) ? null : scopeType;
        String repositoryValue = scopeValue.isBlank() ? null : scopeValue;
        String season = filters.getOrDefault("season", null);
        List<DeliveryBean> deliveries = consumptionReportService.queryConsumptionRecords(repositoryScope, repositoryValue, season);
        HashMap<String, Integer> seasonal = consumptionReportService.calculateSeasonalConsumption(deliveries);
        HashMap<String, Double> throughput = consumptionReportService.calculateSkuForecast(deliveries);

        List<DeliveryItem> deliveryItems = deliveries.stream()
                .map(delivery -> new DeliveryItem(
                        nullToEmpty(delivery.getDeliveryId()),
                        normalizeDeliveryType(delivery.getType()),
                        nullToEmpty(delivery.getReferenceId()),
                        nullToEmpty(delivery.getFruitId()),
                        nullToEmpty(delivery.getToLocation()),
                        ApiDateFormatter.toApiString(delivery.getDeliveredAt()),
                        ApiDateFormatter.toApiString(delivery.getDeliveredTime()),
                        identities.delivery(delivery.getDeliveryId(), null),
                        identities.reference(delivery.getType(), delivery.getReferenceId()),
                        identities.fruit(delivery.getFruitId()),
                        identities.composeLocation(delivery.getToLocation(), "shop", null)
                ))
                .toList();

        List<SeasonalityItem> seasonalityItems = seasonal.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> new SeasonalityItem(entry.getKey(), entry.getValue()))
                .toList();

        List<ThroughputItem> throughputItems = throughput.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> new ThroughputItem(entry.getKey(), entry.getValue(), identities.fruit(entry.getKey())))
                .toList();

        return new ConsumptionData(deliveryItems, seasonalityItems, throughputItems);
    }

    private ForecastData buildForecastData(ConsumptionData consumption, EntityIdentityDirectory identities) {
        List<SkuPressureItem> skuPressure = new ArrayList<>();
        List<LeadTimeSignalItem> leadTimeSignals = new ArrayList<>();
        List<RecommendationItem> recommendations = new ArrayList<>();

        int recommendationIndex = 1;
        for (ThroughputItem throughput : consumption.throughput()) {
            double leadTimeDays = throughput.throughputScore() <= 0 ? 0.0 : 1.0 / throughput.throughputScore();
            double pressure = Math.min(1.0, leadTimeDays / 7.0);
            skuPressure.add(new SkuPressureItem(throughput.fruitId(), pressure, identities.fruit(throughput.fruitId())));
            leadTimeSignals.add(new LeadTimeSignalItem(throughput.fruitId(), leadTimeDays, identities.fruit(throughput.fruitId())));

            String severity = pressure >= 0.65 ? "high" : pressure >= 0.35 ? "medium" : "low";
            recommendations.add(new RecommendationItem(
                    "rec-" + recommendationIndex + "-" + throughput.fruitId(),
                    "Pressure response for " + throughput.fruitId(),
                    "Increase reserve planning for " + throughput.fruitId() + " to offset lead time of "
                            + String.format(Locale.US, "%.2f", leadTimeDays) + " days.",
                    severity
            ));
            recommendationIndex++;
        }

        skuPressure.sort(Comparator.comparingDouble(SkuPressureItem::pressure).reversed());
        leadTimeSignals.sort(Comparator.comparingDouble(LeadTimeSignalItem::leadTimeDays).reversed());

        return new ForecastData(skuPressure, leadTimeSignals, recommendations);
    }

    private static List<ReserveNeedItem> toReserveNeeds(List<ReserveBean> reserveNeeds, EntityIdentityDirectory identities) {
        List<ReserveNeedItem> items = new ArrayList<>(reserveNeeds.size());
        for (ReserveBean reserve : reserveNeeds) {
            int quantity = parseQuantity(reserve.getQuantity());
            String reservationId = nullToEmpty(reserve.getReservationId());
            String fruitId = nullToEmpty(reserve.getFruitId());
            String shopId = nullToEmpty(reserve.getShopId());
            items.add(new ReserveNeedItem(
                    reservationId,
                    fruitId,
                    shopId,
                    quantity,
                    nullToEmpty(reserve.getStatus()),
                    ApiDateFormatter.toApiString(reserve.getReserveDate()),
                    identities.reference("reserve", reservationId),
                    identities.fruit(fruitId),
                    identities.shop(shopId)
            ));
        }
        return items;
    }

    private EntityIdentityDirectory identityDirectory() {
        return new EntityIdentityDirectory(
                adminCountryService == null ? List.of() : adminCountryService.getAllCountries(),
                adminCityService == null ? List.of() : adminCityService.getAllCities(),
                adminShopService == null ? List.of() : adminShopService.getAllShops(),
                adminWarehouseService == null ? List.of() : adminWarehouseService.getAllWarehouses(),
                inventoryFruitService == null ? List.of() : inventoryFruitService.getAllFruits()
        );
    }

    private static String resolveViewMode(String role) {
        if (RoleNames.ADMIN.equals(role)) {
            return "admin";
        }
        if (RoleNames.WAREHOUSE_STAFF.equals(role)) {
            return "warehouse";
        }
        return "store";
    }

    private static List<String> allowedSections(String role) {
        if (RoleNames.ADMIN.equals(role)) {
            return List.of("overview", "demand", "consumption", "forecast", "export");
        }
        if (RoleNames.WAREHOUSE_STAFF.equals(role)) {
            return List.of("overview", "consumption", "forecast", "export");
        }
        return List.of("overview", "demand", "forecast", "export");
    }

    private static String normalizeSection(String section) {
        if (section == null) {
            return "";
        }
        return section.trim().toLowerCase(Locale.ROOT);
    }

    private static String normalizeScopeType(String scopeType) {
        if (scopeType == null || scopeType.isBlank()) {
            return "none";
        }
        String normalized = scopeType.trim().toLowerCase(Locale.ROOT);
        if ("shop".equals(normalized)
                || "warehouse".equals(normalized)
                || DomainTypes.FlowStep.CITY.equals(normalized)
                || DomainTypes.FlowStep.COUNTRY.equals(normalized)) {
            return normalized;
        }
        return "none";
    }

    private static String normalizeDeliveryType(String type) {
        if (type == null) {
            return "";
        }
        if ("Reservation".equalsIgnoreCase(type)) {
            return "reserve";
        }
        if ("Borrow".equalsIgnoreCase(type)) {
            return "borrow";
        }
        return type.toLowerCase(Locale.ROOT);
    }

    private static int parseQuantity(String quantity) {
        if (quantity == null || quantity.isBlank()) {
            return 0;
        }
        try {
            return Integer.parseInt(quantity);
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    private static String exportSection(String exportType) {
        return switch (exportType) {
            case "reserve-needs-csv", "demand-summary-csv" -> "demand";
            case "forecast-csv" -> "forecast";
            default -> "";
        };
    }

    private static ReportingScope resolveScope(UserBean user) {
        List<String> sections = allowedSections(user.getRole());
        if (RoleNames.STORE_STAFF.equals(user.getRole())) {
            return new ReportingScope("shop", nullToEmpty(user.getStore_id()), sections);
        }
        if (RoleNames.WAREHOUSE_STAFF.equals(user.getRole())) {
            return new ReportingScope("warehouse", nullToEmpty(user.getWarehouse_id()), sections);
        }
        return new ReportingScope("none", "", sections);
    }

    private void writeForbiddenProblem(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        ProblemResponseWriter.writeForbidden(resp, req.getRequestURI(), requestId(req));
    }

    private record ReportingScope(String scopeType, String scopeValue, List<String> allowedSections) {
        private java.util.Set<String> allowedSectionSet() {
            return java.util.Set.copyOf(allowedSections);
        }
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim();
    }
}
