package com.freshchain.admin.service;

import com.freshchain.admin.repository.AdminShopRepository;
import com.freshchain.bean.CityBean;
import com.freshchain.bean.CountryBean;
import com.freshchain.bean.ShopBean;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class AdminShopService {
    private final AdminShopRepository repository;

    public AdminShopService(AdminShopRepository repository) {
        this.repository = repository;
    }

    public List<ShopBean> getAllShops() {
        return repository.getAllShops();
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

    public Optional<ShopBean> findShopById(String shopId) {
        return repository.getAllShops().stream().filter(s -> s.getShopId().equals(shopId)).findFirst();
    }

    public String nextShopId() {
        int maxNumericSuffix = 0;
        for (ShopBean s : repository.getAllShops()) {
            if (s.getShopId().startsWith("S")) {
                try {
                    int numericSuffix = Integer.parseInt(s.getShopId().substring(1));
                    if (numericSuffix > maxNumericSuffix) {
                        maxNumericSuffix = numericSuffix;
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return "S" + String.format("%03d", maxNumericSuffix + 1);
    }

    public boolean createShop(String shopName, String cityId) {
        ShopBean shop = new ShopBean();
        shop.setShopId(nextShopId());
        shop.setShopName(shopName);
        shop.setCityId(cityId);
        return repository.addShop(shop);
    }

    public boolean updateShop(String shopId, String shopName, String cityId) {
        ShopBean shop = new ShopBean();
        shop.setShopId(shopId);
        shop.setShopName(shopName);
        shop.setCityId(cityId);
        return repository.updateShop(shop);
    }

    public boolean deleteShop(String shopId) {
        return repository.deleteShop(shopId);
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
