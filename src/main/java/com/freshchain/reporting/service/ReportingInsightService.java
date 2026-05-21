package com.freshchain.reporting.service;

import com.freshchain.shared.web.api.ReportingApiDtos.AggregatedNeedItem;
import com.freshchain.shared.web.api.ReportingApiDtos.ConsumptionData;
import com.freshchain.shared.web.api.ReportingApiDtos.DemandData;
import com.freshchain.shared.web.api.ReportingApiDtos.ForecastData;
import com.freshchain.shared.web.api.ReportingApiDtos.InsightItem;
import com.freshchain.shared.web.api.ReportingApiDtos.RecommendationItem;
import com.freshchain.shared.web.api.ReportingApiDtos.SeasonalityItem;
import com.freshchain.shared.web.api.ReportingApiDtos.SkuPressureItem;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class ReportingInsightService {

    public List<InsightItem> buildInsights(
            DemandData demand,
            ConsumptionData consumption,
            ForecastData forecast
    ) {
        List<InsightItem> insights = new ArrayList<>();

        AggregatedNeedItem topNeed = demand.aggregatedNeeds().stream()
                .max(Comparator.comparingInt(AggregatedNeedItem::totalQuantity))
                .orElse(null);
        if (topNeed != null) {
            insights.add(new InsightItem(
                    "insight-demand-top-need-" + topNeed.fruitId(),
                    "Demand hotspot: " + topNeed.fruitId(),
                    "Reserve demand reached " + topNeed.totalQuantity() + " units.",
                    "High reserve concentration can delay downstream fulfillment.",
                    "Prioritize replenishment and transfer planning for " + topNeed.fruitId() + ".",
                    topNeed.totalQuantity() >= 30 ? "high" : "medium"
            ));
        }

        SeasonalityItem topSeason = consumption.seasonality().stream()
                .max(Comparator.comparingInt(SeasonalityItem::count))
                .orElse(null);
        if (topSeason != null) {
            insights.add(new InsightItem(
                    "insight-consumption-season-" + topSeason.season(),
                    "Peak consumption: " + topSeason.season(),
                    "Delivery throughput is highest in " + topSeason.season() + ".",
                    "Seasonal demand spikes can reduce buffer stock and SLA headroom.",
                    "Adjust warehouse dispatch cadence for " + topSeason.season() + " demand.",
                    topSeason.count() >= 15 ? "medium" : "low"
            ));
        }

        SkuPressureItem topPressure = forecast.skuPressure().stream()
                .max(Comparator.comparingDouble(SkuPressureItem::pressure))
                .orElse(null);
        if (topPressure != null) {
            RecommendationItem recommendation = forecast.recommendations().stream()
                    .filter(item -> item.id().contains(topPressure.fruitId()) || item.title().contains(topPressure.fruitId()))
                    .findFirst()
                    .orElse(null);
            insights.add(new InsightItem(
                    "insight-forecast-pressure-" + topPressure.fruitId(),
                    "Forecast pressure: " + topPressure.fruitId(),
                    "Projected pressure score is " + String.format("%.2f", topPressure.pressure()) + ".",
                    "Rising pressure increases risk of delivery lead-time breaches.",
                    recommendation != null ? recommendation.action() : "Escalate " + topPressure.fruitId() + " in forecast planning.",
                    topPressure.pressure() >= 0.65 ? "high" : "medium"
            ));
        }

        return insights;
    }
}
