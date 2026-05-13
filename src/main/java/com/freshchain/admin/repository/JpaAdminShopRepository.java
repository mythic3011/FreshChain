package com.freshchain.admin.repository;

import com.freshchain.bean.CityBean;
import com.freshchain.bean.CountryBean;
import com.freshchain.bean.ShopBean;
import com.freshchain.reporting.persistence.CityLookupEntity;
import com.freshchain.reporting.persistence.CountryLookupEntity;
import com.freshchain.reporting.persistence.ShopLookupEntity;
import com.freshchain.shared.persistence.AbstractJpaRepositorySupport;
import java.util.List;

public final class JpaAdminShopRepository extends AbstractJpaRepositorySupport implements AdminShopRepository {
    @Override
    public List<ShopBean> getAllShops() {
        return inReadOnly(em -> em.createQuery("select s from ShopLookupEntity s", ShopLookupEntity.class)
                .getResultList()
                .stream()
                .map(AdminJpaMapper::toShopBean)
                .toList());
    }

    @Override
    public boolean addShop(ShopBean shop) {
        try {
            return inTx(em -> {
                ShopLookupEntity entity = new ShopLookupEntity();
                entity.setShopId(shop.getShopId());
                entity.setShopName(shop.getShopName());
                entity.setCityId(shop.getCityId());
                em.persist(entity);
                return true;
            });
        } catch (RuntimeException ex) {
            return false;
        }
    }

    @Override
    public boolean updateShop(ShopBean shop) {
        try {
            return inTx(em -> {
                ShopLookupEntity entity = em.find(ShopLookupEntity.class, shop.getShopId());
                if (entity == null) {
                    return false;
                }
                entity.setShopName(shop.getShopName());
                entity.setCityId(shop.getCityId());
                return true;
            });
        } catch (RuntimeException ex) {
            return false;
        }
    }

    @Override
    public boolean deleteShop(String shopId) {
        try {
            return inTx(em -> {
                ShopLookupEntity entity = em.find(ShopLookupEntity.class, shopId);
                if (entity == null) {
                    return false;
                }
                em.remove(entity);
                return true;
            });
        } catch (RuntimeException ex) {
            return false;
        }
    }

    @Override
    public List<CityBean> getAllCities() {
        return inReadOnly(em -> em.createQuery("select c from CityLookupEntity c", CityLookupEntity.class)
                .getResultList()
                .stream()
                .map(AdminJpaMapper::toCityBean)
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
    public List<CountryBean> getAllCountries() {
        return inReadOnly(em -> em.createQuery("select c from CountryLookupEntity c", CountryLookupEntity.class)
                .getResultList()
                .stream()
                .map(AdminJpaMapper::toCountryBean)
                .toList());
    }
}
