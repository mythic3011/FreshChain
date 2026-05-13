package com.freshchain.inventory.repository;

import com.freshchain.bean.CountryFruitNeedBean;
import com.freshchain.bean.CountryFruitStockBean;
import com.freshchain.bean.StockBean;
import com.freshchain.db.ShopDB;
import com.freshchain.db.StockDB;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class JdbcInventoryStockRepository implements InventoryStockRepository {
    private final StockDB stockDb;
    private final ShopDB shopDb;

    public JdbcInventoryStockRepository(StockDB stockDb, ShopDB shopDb) {
        this.stockDb = stockDb;
        this.shopDb = shopDb;
    }

    @Override
    public List<StockBean> getStocksByLocation(String locationId) {
        return new ArrayList<>(stockDb.getStocksByLocation(locationId));
    }

    @Override
    public Optional<StockBean> getStockById(String stockId) {
        return Optional.ofNullable(stockDb.getStockById(stockId));
    }

    @Override
    public boolean addStock(StockBean stock) {
        return stockDb.addStock(stock);
    }

    @Override
    public boolean updateStock(StockBean stock) {
        return stockDb.updateStock(stock);
    }

    @Override
    public boolean deleteStock(String stockId) {
        return stockDb.deleteStock(stockId);
    }

    @Override
    public List<StockBean> getStocksFromOtherShopsInCity(String cityId, String excludeShopId) {
        return new ArrayList<>(stockDb.getStocksFromOtherShopsInCity(cityId, excludeShopId));
    }

    @Override
    public String getCityIdByShopId(String shopId) {
        return shopDb.getCityIdByShopId(shopId);
    }

    @Override
    public List<CountryFruitNeedBean> getTotalNeedsByCountry() {
        return new ArrayList<>(stockDb.getTotalNeedsByCountry());
    }

    @Override
    public List<CountryFruitStockBean> getTotalStockByCountry() {
        return new ArrayList<>(stockDb.getTotalStockByCountry());
    }
}
