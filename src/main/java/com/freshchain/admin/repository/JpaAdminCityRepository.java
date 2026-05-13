package com.freshchain.admin.repository;

import com.freshchain.bean.CityBean;
import com.freshchain.bean.CountryBean;
import com.freshchain.reporting.persistence.CityLookupEntity;
import com.freshchain.reporting.persistence.CountryLookupEntity;
import com.freshchain.shared.persistence.AbstractJpaRepositorySupport;
import java.util.List;

public final class JpaAdminCityRepository extends AbstractJpaRepositorySupport implements AdminCityRepository {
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
    public boolean addCity(CityBean city) {
        try {
            return inTx(em -> {
                CityLookupEntity entity = new CityLookupEntity();
                entity.setCityId(city.getCityId());
                entity.setCityName(city.getCityName());
                entity.setCountryId(city.getCountryId());
                em.persist(entity);
                return true;
            });
        } catch (RuntimeException ex) {
            return false;
        }
    }

    @Override
    public void updateCity(CityBean city) {
        inTx(em -> {
            CityLookupEntity entity = em.find(CityLookupEntity.class, city.getCityId());
            if (entity != null) {
                entity.setCityName(city.getCityName());
                entity.setCountryId(city.getCountryId());
            }
            return null;
        });
    }

    @Override
    public void deleteCity(String cityId) {
        inTx(em -> {
            CityLookupEntity entity = em.find(CityLookupEntity.class, cityId);
            if (entity != null) {
                em.remove(entity);
            }
            return null;
        });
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
