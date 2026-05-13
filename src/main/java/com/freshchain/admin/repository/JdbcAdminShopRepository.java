package com.freshchain.admin.repository;

import com.freshchain.bean.CityBean;
import com.freshchain.bean.CountryBean;
import com.freshchain.bean.ShopBean;
import com.freshchain.db.CityDB;
import com.freshchain.db.CountryDB;
import com.freshchain.db.ShopDB;
import java.util.ArrayList;
import java.util.List;

public final class JdbcAdminShopRepository implements AdminShopRepository {
    private final ShopDB shopDb;
    private final CityDB cityDb;
    private final CountryDB countryDb;

    public JdbcAdminShopRepository(ShopDB shopDb, CityDB cityDb, CountryDB countryDb) {
        this.shopDb = shopDb;
        this.cityDb = cityDb;
        this.countryDb = countryDb;
    }

    @Override
    public List<ShopBean> getAllShops() {
        return new ArrayList<>(shopDb.getAllShops());
    }

    @Override
    public boolean addShop(ShopBean shop) {
        return shopDb.addShop(shop);
    }

    @Override
    public boolean updateShop(ShopBean shop) {
        return shopDb.updateShop(shop);
    }

    @Override
    public boolean deleteShop(String shopId) {
        return shopDb.deleteShop(shopId);
    }

    @Override
    public List<CityBean> getAllCities() {
        return new ArrayList<>(cityDb.getAllCities());
    }

    @Override
    public List<CityBean> getCitiesByCountryId(String countryId) {
        return new ArrayList<>(cityDb.getCitiesByCountryId(countryId));
    }

    @Override
    public List<CountryBean> getAllCountries() {
        return new ArrayList<>(countryDb.getAllCountries());
    }
}
