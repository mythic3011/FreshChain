package com.freshchain.shared.web.api;

public record AdminManagementActionRequest(
        String entity,
        String action,
        String countryId,
        String countryName,
        String cityId,
        String cityName,
        String shopId,
        String shopName,
        String warehouseId,
        String warehouseName,
        String fruitId,
        String fruitName,
        String sourceCityId,
        Boolean central,
        String userId,
        String username,
        String password,
        String role,
        String storeId
) {
}
