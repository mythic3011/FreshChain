package com.freshchain.admin.repository;

import com.freshchain.bean.CityBean;
import com.freshchain.bean.CountryBean;
import com.freshchain.bean.ShopBean;
import com.freshchain.bean.WarehouseBean;
import com.freshchain.db.CityDB;
import com.freshchain.db.CountryDB;
import com.freshchain.db.ShopDB;
import com.freshchain.db.WarehouseDB;
import java.util.ArrayList;
import java.util.List;

public final class JdbcAdminLocationRepository implements AdminLocationRepository {
    private final CountryDB countryDb;
    private final CityDB cityDb;
    private final ShopDB shopDb;
    private final WarehouseDB warehouseDb;

    public JdbcAdminLocationRepository(CountryDB countryDb, CityDB cityDb, ShopDB shopDb, WarehouseDB warehouseDb) {
        this.countryDb = countryDb;
        this.cityDb = cityDb;
        this.shopDb = shopDb;
        this.warehouseDb = warehouseDb;
    }

    @Override
    public List<CountryBean> getAllCountries() {
        return new ArrayList<>(countryDb.getAllCountries());
    }

    @Override
    public List<CityBean> getCitiesByCountryId(String countryId) {
        return new ArrayList<>(cityDb.getCitiesByCountryId(countryId));
    }

    @Override
    public List<ShopBean> getShopsByCityId(String cityId) {
        return new ArrayList<>(shopDb.getShopsByCityId(cityId));
    }

    @Override
    public List<WarehouseBean> getWarehousesByCityId(String cityId) {
        return new ArrayList<>(warehouseDb.getWarehousesByCityId(cityId));
    }
}
