package com.freshchain.inventory.web;

import com.freshchain.db.CityDB;
import com.freshchain.db.CountryDB;
import com.freshchain.db.FruitDB;
import com.freshchain.db.ShopDB;
import com.freshchain.db.StockDB;
import com.freshchain.inventory.repository.JdbcInventoryFruitRepository;
import com.freshchain.inventory.repository.JdbcInventoryStockRepository;
import com.freshchain.inventory.service.InventoryFruitService;
import com.freshchain.inventory.service.InventoryStockService;
import com.freshchain.inventory.service.InventoryWarehouseService;
import com.freshchain.shared.config.DbConnectionConfig;
import jakarta.servlet.ServletContext;

public final class InventoryWebDependencies {
    private final DbConnectionConfig config;

    private InventoryWebDependencies(DbConnectionConfig config) {
        this.config = config;
    }

    public static InventoryWebDependencies from(ServletContext context) {
        return new InventoryWebDependencies(DbConnectionConfig.from(context));
    }

    public InventoryStockService inventoryStockService() {
        return new InventoryStockService(new JdbcInventoryStockRepository(stockDb(), shopDb()));
    }

    public InventoryFruitService inventoryFruitService() {
        return new InventoryFruitService(new JdbcInventoryFruitRepository(fruitDb(), countryDb(), cityDb()));
    }

    public InventoryWarehouseService inventoryWarehouseService() {
        return new InventoryWarehouseService(new JdbcInventoryStockRepository(stockDb(), shopDb()));
    }

    private StockDB stockDb() {
        return new StockDB(config.dbUrl(), config.dbUser(), config.dbPassword());
    }

    private ShopDB shopDb() {
        return new ShopDB(config.dbUrl(), config.dbUser(), config.dbPassword());
    }

    private FruitDB fruitDb() {
        return new FruitDB(config.dbUrl(), config.dbUser(), config.dbPassword());
    }

    private CountryDB countryDb() {
        return new CountryDB(config.dbUrl(), config.dbUser(), config.dbPassword());
    }

    private CityDB cityDb() {
        return new CityDB(config.dbUrl(), config.dbUser(), config.dbPassword());
    }
}
