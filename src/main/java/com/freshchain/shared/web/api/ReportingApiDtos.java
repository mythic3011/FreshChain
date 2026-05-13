package com.freshchain.shared.web.api;

import java.util.List;

public final class ReportingApiDtos {
    private ReportingApiDtos() {
    }

    public record ReportingData(
            ReportFilters filters,
            List<ReserveNeedItem> reserveNeeds,
            List<AggregatedNeedItem> aggregatedNeeds
    ) {
    }

    public record ReportFilters(String filterType, String filterValue) {
    }

    public record ReserveNeedItem(
            String reservationId,
            String fruitId,
            String shopId,
            String quantity,
            String status,
            String reserveDate
    ) {
    }

    public record AggregatedNeedItem(String fruitId, int totalQuantity) {
    }
}
