package com.freshchain.admin.repository;

import com.freshchain.bean.CityBean;
import com.freshchain.bean.CountryBean;
import com.freshchain.bean.ShopBean;
import java.util.List;

public interface AdminShopRepository {
    List<ShopBean> getAllShops();
    boolean addShop(ShopBean shop);
    boolean updateShop(ShopBean shop);
    boolean deleteShop(String shopId);
    List<CityBean> getAllCities();
    List<CityBean> getCitiesByCountryId(String countryId);
    List<CountryBean> getAllCountries();
}
