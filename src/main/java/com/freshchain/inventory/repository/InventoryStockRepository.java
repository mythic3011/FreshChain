package com.freshchain.inventory.repository;

import com.freshchain.bean.CountryFruitNeedBean;
import com.freshchain.bean.CountryFruitStockBean;
import com.freshchain.bean.StockBean;
import java.util.List;
import java.util.Optional;

public interface InventoryStockRepository {
    boolean create(StockBean stock);
    boolean edit(StockBean stock);
    List<StockBean> list(String locationId);
    List<StockBean> getStocksByLocation(String locationId);
    Optional<StockBean> getStockById(String stockId);
    boolean addStock(StockBean stock);
    boolean updateStock(StockBean stock);
    boolean deleteStock(String stockId);
    List<StockBean> getStocksFromOtherShopsInCity(String cityId, String excludeShopId);
    String getCityIdByShopId(String shopId);
    List<CountryFruitNeedBean> getTotalNeedsByCountry();
    List<CountryFruitStockBean> getTotalStockByCountry();
}
