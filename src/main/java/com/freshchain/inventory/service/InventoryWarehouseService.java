package com.freshchain.inventory.service;

import com.freshchain.bean.CountryFruitNeedBean;
import com.freshchain.bean.CountryFruitStockBean;
import com.freshchain.bean.StockBean;
import com.freshchain.inventory.repository.InventoryStockRepository;
import java.util.List;

public final class InventoryWarehouseService {
    private final InventoryStockRepository repository;

    public InventoryWarehouseService(InventoryStockRepository repository) {
        this.repository = repository;
    }

    public void upsertStock(StockBean stock) {
        StockBean existingStock = repository.getStockById(stock.getStockId()).orElse(null);
        if (existingStock != null) {
            repository.updateStock(stock);
        } else {
            repository.addStock(stock);
        }
    }

    public List<StockBean> getAllStock() {
        return repository.getStocksByLocation("all");
    }

    public List<CountryFruitNeedBean> getNeedsByCountry() {
        return repository.getTotalNeedsByCountry();
    }

    public List<CountryFruitStockBean> getStockByCountry() {
        return repository.getTotalStockByCountry();
    }
}
