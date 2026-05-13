package com.freshchain.admin.service;

import com.freshchain.admin.repository.AdminWarehouseRepository;
import com.freshchain.bean.CityBean;
import com.freshchain.bean.CountryBean;
import com.freshchain.bean.WarehouseBean;
import java.util.List;
import java.util.Optional;

public final class AdminWarehouseService {
    private final AdminWarehouseRepository repository;

    public AdminWarehouseService(AdminWarehouseRepository repository) {
        this.repository = repository;
    }

    public List<WarehouseBean> getAllWarehouses() {
        return repository.getAllWarehouses();
    }

    public List<CityBean> getAllCities() {
        return repository.getAllCities();
    }

    public List<CityBean> getCitiesByCountryId(String countryId) {
        return repository.getCitiesByCountryId(countryId);
    }

    public List<CountryBean> getAllCountries() {
        return repository.getAllCountries();
    }

    public Optional<WarehouseBean> findWarehouseById(String warehouseId) {
        return repository.getAllWarehouses().stream().filter(w -> w.getWarehouseId().equals(warehouseId)).findFirst();
    }

    public String nextWarehouseId() {
        int maxNumericSuffix = 0;
        for (WarehouseBean w : repository.getAllWarehouses()) {
            if (w.getWarehouseId().startsWith("W")) {
                try {
                    int numericSuffix = Integer.parseInt(w.getWarehouseId().substring(1));
                    if (numericSuffix > maxNumericSuffix) {
                        maxNumericSuffix = numericSuffix;
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return "W" + String.format("%03d", maxNumericSuffix + 1);
    }

    public boolean createWarehouse(String warehouseName, String countryId, String cityId, boolean central) {
        WarehouseBean warehouse = new WarehouseBean();
        warehouse.setWarehouseId(nextWarehouseId());
        warehouse.setWarehouseName(warehouseName);
        warehouse.setCountryId(countryId);
        warehouse.setCityId(cityId);
        warehouse.setCentral(central);
        return repository.addWarehouse(warehouse);
    }

    public boolean updateWarehouse(String warehouseId, String warehouseName, String countryId, String cityId, boolean central) {
        WarehouseBean warehouse = new WarehouseBean();
        warehouse.setWarehouseId(warehouseId);
        warehouse.setWarehouseName(warehouseName);
        warehouse.setCountryId(countryId);
        warehouse.setCityId(cityId);
        warehouse.setCentral(central);
        return repository.updateWarehouse(warehouse);
    }

    public boolean deleteWarehouse(String warehouseId) {
        return repository.deleteWarehouse(warehouseId);
    }

    public String countryIdByCityId(String cityId) {
        for (CityBean city : repository.getAllCities()) {
            if (city.getCityId().equals(cityId)) {
                return city.getCountryId();
            }
        }
        return null;
    }
}
