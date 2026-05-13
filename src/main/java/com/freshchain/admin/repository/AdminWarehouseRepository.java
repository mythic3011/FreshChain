package com.freshchain.admin.repository;

import com.freshchain.bean.CityBean;
import com.freshchain.bean.CountryBean;
import com.freshchain.bean.WarehouseBean;
import java.util.List;

public interface AdminWarehouseRepository {
    List<WarehouseBean> getAllWarehouses();
    boolean addWarehouse(WarehouseBean warehouse);
    boolean updateWarehouse(WarehouseBean warehouse);
    boolean deleteWarehouse(String warehouseId);
    List<CityBean> getAllCities();
    List<CityBean> getCitiesByCountryId(String countryId);
    List<CountryBean> getAllCountries();
}
