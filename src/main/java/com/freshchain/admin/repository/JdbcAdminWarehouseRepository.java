package com.freshchain.admin.repository;

import com.freshchain.bean.CityBean;
import com.freshchain.bean.CountryBean;
import com.freshchain.bean.WarehouseBean;
import com.freshchain.db.CityDB;
import com.freshchain.db.CountryDB;
import com.freshchain.db.WarehouseDB;
import java.util.ArrayList;
import java.util.List;

public final class JdbcAdminWarehouseRepository implements AdminWarehouseRepository {
    private final WarehouseDB warehouseDb;
    private final CityDB cityDb;
    private final CountryDB countryDb;

    public JdbcAdminWarehouseRepository(WarehouseDB warehouseDb, CityDB cityDb, CountryDB countryDb) {
        this.warehouseDb = warehouseDb;
        this.cityDb = cityDb;
        this.countryDb = countryDb;
    }

    @Override
    public List<WarehouseBean> getAllWarehouses() {
        return new ArrayList<>(warehouseDb.getAllWarehouses());
    }

    @Override
    public boolean addWarehouse(WarehouseBean warehouse) {
        return warehouseDb.addWarehouse(warehouse);
    }

    @Override
    public boolean updateWarehouse(WarehouseBean warehouse) {
        return warehouseDb.updateWarehouse(warehouse);
    }

    @Override
    public boolean deleteWarehouse(String warehouseId) {
        return warehouseDb.deleteWarehouse(warehouseId);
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
