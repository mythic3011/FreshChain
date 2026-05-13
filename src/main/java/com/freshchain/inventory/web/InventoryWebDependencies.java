package com.freshchain.inventory.web;

import com.freshchain.inventory.repository.JpaInventoryFruitRepository;
import com.freshchain.inventory.repository.JpaInventoryStockRepository;
import com.freshchain.inventory.service.InventoryFruitService;
import com.freshchain.inventory.service.InventoryStockService;
import com.freshchain.inventory.service.InventoryWarehouseService;
import jakarta.servlet.ServletContext;

public final class InventoryWebDependencies {
    private InventoryWebDependencies() {
    }

    public static InventoryWebDependencies from(ServletContext context) {
        return new InventoryWebDependencies();
    }

    public InventoryStockService inventoryStockService() {
        return new InventoryStockService(new JpaInventoryStockRepository());
    }

    public InventoryFruitService inventoryFruitService() {
        return new InventoryFruitService(new JpaInventoryFruitRepository());
    }

    public InventoryWarehouseService inventoryWarehouseService() {
        return new InventoryWarehouseService(new JpaInventoryStockRepository());
    }
}
