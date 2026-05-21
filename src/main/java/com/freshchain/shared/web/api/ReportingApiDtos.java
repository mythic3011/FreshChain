package com.freshchain.shared.web.api;

import java.util.List;
import java.util.Map;

public final class ReportingApiDtos {
    private ReportingApiDtos() {
    }

    public record ReportingData(
            String viewMode,
            List<String> allowedSections,
            Summary summary,
            ActiveFilters activeFilters,
            List<InsightItem> insights,
            DemandData demand,
            ConsumptionData consumption,
            ForecastData forecast
    ) {
    }

    public record Summary(
            int reserveRecordCount,
            int aggregatedItemCount,
            int highRiskFruitCount,
            int forecastHotspotCount
    ) {
    }

    public record ActiveFilters(String scopeType, String scopeValue) {
    }

    public record InsightItem(
            String id,
            String title,
            String whatChanged,
            String whyItMatters,
            String recommendedAction,
            String severity
    ) {
    }

    public record DemandData(
            List<AggregatedNeedItem> aggregatedNeeds,
            List<ReserveNeedItem> reserveNeeds,
            List<StatusCountItem> byStatus,
            List<LocationCountItem> byLocation
    ) {
    }

    public record ConsumptionData(
            List<DeliveryItem> deliveries,
            List<SeasonalityItem> seasonality,
            List<ThroughputItem> throughput
    ) {
    }

    public record ForecastData(
            List<SkuPressureItem> skuPressure,
            List<LeadTimeSignalItem> leadTimeSignals,
            List<RecommendationItem> recommendations
    ) {
    }

    public record ReportingQueryRequest(
            String section,
            String scopeType,
            String scopeValue,
            Map<String, String> filters
    ) {
    }

    public record ReportingQueryData(
            String section,
            Map<String, String> activeFilters,
            Map<String, Integer> summary,
            List<InsightItem> insights,
            Object payload
    ) {
    }

    public record ReportingExportRequest(
            String exportType,
            String scopeType,
            String scopeValue,
            Map<String, String> filters
    ) {
    }

    public record ReportingExportResult(
            String exportType,
            String generatedAt,
            int rows,
            String message
    ) {
    }

    public record ReserveNeedItem(
            String reservationId,
            String fruitId,
            String shopId,
            int quantity,
            String status,
            String reserveDate,
            EntityIdentity reservation,
            EntityIdentity fruit,
            EntityIdentity shop
    ) {
    }

    public record AggregatedNeedItem(String fruitId, int totalQuantity, EntityIdentity fruit) {
    }

    public record StatusCountItem(String status, int count) {
    }

    public record LocationCountItem(String locationId, int count, EntityIdentity location) {
    }

    public record DeliveryItem(
            String deliveryId,
            String type,
            String referenceId,
            String fruitId,
            String toLocation,
            String deliveredAt,
            String deliveredTime,
            EntityIdentity delivery,
            EntityIdentity reference,
            EntityIdentity fruit,
            EntityIdentity toLocationIdentity
    ) {
    }

    public record SeasonalityItem(String season, int count) {
    }

    public record ThroughputItem(String fruitId, double throughputScore, EntityIdentity fruit) {
    }

    public record SkuPressureItem(String fruitId, double pressure, EntityIdentity fruit) {
    }

    public record LeadTimeSignalItem(String fruitId, double leadTimeDays, EntityIdentity fruit) {
    }

    public record RecommendationItem(String id, String title, String action, String severity) {
    }
}
