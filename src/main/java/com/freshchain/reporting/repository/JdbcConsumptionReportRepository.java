package com.freshchain.reporting.repository;

import com.freshchain.bean.CityBean;
import com.freshchain.bean.CountryBean;
import com.freshchain.bean.DeliveryBean;
import com.freshchain.bean.ShopBean;
import com.freshchain.db.CityDB;
import com.freshchain.db.CountryDB;
import com.freshchain.db.DeliveryDB;
import com.freshchain.db.ShopDB;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class JdbcConsumptionReportRepository implements ConsumptionReportRepository {
    private final DeliveryDB deliveryDb;
    private final ShopDB shopDb;
    private final CityDB cityDb;
    private final CountryDB countryDb;

    public JdbcConsumptionReportRepository(DeliveryDB deliveryDb, ShopDB shopDb, CityDB cityDb, CountryDB countryDb) {
        this.deliveryDb = deliveryDb;
        this.shopDb = shopDb;
        this.cityDb = cityDb;
        this.countryDb = countryDb;
    }

    @Override
    public List<DeliveryBean> getAllDeliveries() {
        return new ArrayList<>(deliveryDb.getAllDeliveries());
    }

    @Override
    public Optional<ShopBean> getShopById(String shopId) {
        return Optional.ofNullable(shopDb.getShopById(shopId));
    }

    @Override
    public Optional<CityBean> getCityById(String cityId) {
        return Optional.ofNullable(cityDb.getCityById(cityId));
    }

    @Override
    public Optional<CountryBean> getCountryById(String countryId) {
        return Optional.ofNullable(countryDb.getCountryById(countryId));
    }
}
