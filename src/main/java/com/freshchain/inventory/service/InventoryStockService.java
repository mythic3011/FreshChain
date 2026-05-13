package com.freshchain.inventory.service;

import com.freshchain.shared.web.DomainTypes;
import com.freshchain.bean.StockBean;
import com.freshchain.inventory.repository.InventoryStockRepository;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class InventoryStockService {
    private final InventoryStockRepository repository;

    public InventoryStockService(InventoryStockRepository repository) {
        this.repository = repository;
    }

    public List<StockBean> getStocksByLocation(String locationId) {
        return repository.getStocksByLocation(locationId);
    }

    public StockBean getEditableStock(String locationId, String stockId) {
        return repository.getStockById(stockId)
                .filter(stock -> locationId.equals(stock.getLocationId()))
                .orElse(null);
    }

    public boolean deleteStockIfOwned(String locationId, String stockId) {
        StockBean stock = getEditableStock(locationId, stockId);
        return stock != null && repository.deleteStock(stockId);
    }

    public boolean saveStock(String locationId, String stockId, String fruitId, int quantity, boolean isEdit) {
        StockBean stock = new StockBean();
        stock.setStockId(stockId);
        stock.setFruitId(fruitId);
        stock.setQuantity(quantity);
        stock.setLocationId(locationId);
        stock.setLocationType(DomainTypes.Location.SHOP);
        return isEdit ? repository.updateStock(stock) : repository.addStock(stock);
    }

    public String getCityIdByShopId(String shopId) {
        return repository.getCityIdByShopId(shopId);
    }

    public List<StockBean> getStocksFromOtherShopsInCity(String cityId, String excludeShopId) {
        return repository.getStocksFromOtherShopsInCity(cityId, excludeShopId);
    }

    public Map<String, List<StockBean>> groupByShop(List<StockBean> stockList) {
        Map<String, List<StockBean>> grouped = new LinkedHashMap<>();
        for (StockBean stock : stockList) {
            grouped.computeIfAbsent(stock.getLocationId(), key -> new java.util.ArrayList<>()).add(stock);
        }
        return grouped;
    }
}
