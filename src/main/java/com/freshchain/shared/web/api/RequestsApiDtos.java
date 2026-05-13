package com.freshchain.shared.web.api;

import java.util.List;

public final class RequestsApiDtos {
    private RequestsApiDtos() {
    }

    public record RequestsData(BorrowPayload borrow, List<ReservationItem> reservations) {
    }

    public record BorrowPayload(List<BorrowItem> sent, List<BorrowItem> received) {
    }

    public record BorrowItem(
            String requestId,
            String fromShopId,
            String toShopId,
            String fruitId,
            int quantity,
            String status,
            String createdAt
    ) {
    }

    public record ReservationItem(
            String reservationId,
            String fruitId,
            String shopId,
            String quantity,
            String status,
            String reserveDate
    ) {
    }
}
