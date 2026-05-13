package com.freshchain.reporting.repository;

import com.freshchain.bean.CityBean;
import com.freshchain.bean.CountryBean;
import com.freshchain.bean.DeliveryBean;
import com.freshchain.bean.ShopBean;
import java.util.List;
import java.util.Optional;

public interface ConsumptionReportRepository {
    List<DeliveryBean> getAllDeliveries();
    Optional<ShopBean> getShopById(String shopId);
    Optional<CityBean> getCityById(String cityId);
    Optional<CountryBean> getCountryById(String countryId);
}
