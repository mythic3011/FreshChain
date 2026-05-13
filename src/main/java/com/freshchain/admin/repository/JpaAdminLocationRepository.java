package com.freshchain.admin.repository;

import com.freshchain.admin.persistence.AdminWarehouseEntity;
import com.freshchain.bean.CityBean;
import com.freshchain.bean.CountryBean;
import com.freshchain.bean.ShopBean;
import com.freshchain.bean.WarehouseBean;
import com.freshchain.reporting.persistence.CityLookupEntity;
import com.freshchain.reporting.persistence.CountryLookupEntity;
import com.freshchain.reporting.persistence.ShopLookupEntity;
import com.freshchain.shared.persistence.AbstractJpaRepositorySupport;
import java.util.List;

public final class JpaAdminLocationRepository extends AbstractJpaRepositorySupport implements AdminLocationRepository {
    @Override
    public List<CountryBean> getAllCountries() {
        return inReadOnly(em -> em.createQuery("select c from CountryLookupEntity c", CountryLookupEntity.class)
                .getResultList()
                .stream()
                .map(AdminJpaMapper::toCountryBean)
                .toList());
    }

    @Override
    public List<CityBean> getCitiesByCountryId(String countryId) {
        return inReadOnly(em -> em.createQuery(
                        "select c from CityLookupEntity c where c.countryId = :countryId", CityLookupEntity.class)
                .setParameter("countryId", countryId)
                .getResultList()
                .stream()
                .map(AdminJpaMapper::toCityBean)
                .toList());
    }

    @Override
    public List<ShopBean> getShopsByCityId(String cityId) {
        return inReadOnly(em -> em.createQuery(
                        "select s from ShopLookupEntity s where s.cityId = :cityId", ShopLookupEntity.class)
                .setParameter("cityId", cityId)
                .getResultList()
                .stream()
                .map(AdminJpaMapper::toShopBean)
                .toList());
    }

    @Override
    public List<WarehouseBean> getWarehousesByCityId(String cityId) {
        return inReadOnly(em -> em.createQuery(
                        "select w from AdminWarehouseEntity w where w.cityId = :cityId", AdminWarehouseEntity.class)
                .setParameter("cityId", cityId)
                .getResultList()
                .stream()
                .map(AdminJpaMapper::toWarehouseBean)
                .toList());
    }
}
