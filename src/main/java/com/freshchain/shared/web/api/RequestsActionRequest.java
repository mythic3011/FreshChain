package com.freshchain.shared.web.api;

public record RequestsActionRequest(
        String action,
        String requestId,
        String fromShopId,
        String fruitId,
        Integer quantity,
        String reservationId,
        String reserveDate,
        String status
) {
}
