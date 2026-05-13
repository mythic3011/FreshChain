package com.freshchain.admin.repository;

import com.freshchain.bean.CityBean;
import com.freshchain.bean.CountryBean;
import com.freshchain.bean.ShopBean;
import com.freshchain.bean.WarehouseBean;
import java.util.List;

public interface AdminLocationRepository {
    List<CountryBean> getAllCountries();
    List<CityBean> getCitiesByCountryId(String countryId);
    List<ShopBean> getShopsByCityId(String cityId);
    List<WarehouseBean> getWarehousesByCityId(String cityId);
}
