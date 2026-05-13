package com.freshchain.shared.web.api;

public record InventoryActionRequest(String action, String stockId, String fruitId, Integer quantity) {
}
