package com.freshchain.inventory.repository;

import com.freshchain.bean.CityBean;
import com.freshchain.bean.CountryBean;
import com.freshchain.bean.FruitBean;
import com.freshchain.bean.FruitLocationBean;
import com.freshchain.inventory.persistence.FruitCatalogEntity;
import com.freshchain.reporting.persistence.CityLookupEntity;
import com.freshchain.reporting.persistence.CountryLookupEntity;
import com.freshchain.shared.persistence.AbstractJpaRepositorySupport;
import java.util.List;

public final class JpaInventoryFruitRepository extends AbstractJpaRepositorySupport implements InventoryFruitRepository {

    @Override
    public List<FruitBean> getAllFruits() {
        return inReadOnly(em -> em.createQuery("select f from FruitCatalogEntity f", FruitCatalogEntity.class)
                .getResultList()
                .stream()
                .map(JpaInventoryFruitRepository::toFruitBean)
                .toList());
    }

    @Override
    public List<FruitLocationBean> getAllFruitWithLocation() {
        return inReadOnly(em -> {
            List<FruitCatalogEntity> fruits = em.createQuery("select f from FruitCatalogEntity f", FruitCatalogEntity.class)
                    .getResultList();
            List<CityLookupEntity> cities = em.createQuery("select c from CityLookupEntity c", CityLookupEntity.class)
                    .getResultList();
            List<CountryLookupEntity> countries = em.createQuery("select c from CountryLookupEntity c", CountryLookupEntity.class)
                    .getResultList();

            java.util.Map<String, CityLookupEntity> cityById = cities.stream()
                    .collect(java.util.stream.Collectors.toMap(CityLookupEntity::getCityId, c -> c));
            java.util.Map<String, CountryLookupEntity> countryById = countries.stream()
                    .collect(java.util.stream.Collectors.toMap(CountryLookupEntity::getCountryId, c -> c));

            return fruits.stream().map(fruit -> {
                FruitLocationBean bean = new FruitLocationBean();
                bean.setFruitId(fruit.getFruitId());
                bean.setFruitName(fruit.getFruitName());
                CityLookupEntity city = fruit.getSourceCityId() == null ? null : cityById.get(fruit.getSourceCityId());
                bean.setCityName(city == null ? null : city.getCityName());
                CountryLookupEntity country = city == null ? null : countryById.get(city.getCountryId());
                bean.setCountryName(country == null ? null : country.getCountryName());
                return bean;
            }).toList();
        });
    }

    @Override
    public boolean addFruit(FruitBean fruit) {
        try {
            return inTx(em -> {
                em.persist(toEntity(fruit));
                return true;
            });
        } catch (RuntimeException ex) {
            return false;
        }
    }

    @Override
    public boolean updateFruit(FruitBean fruit) {
        try {
            return inTx(em -> {
                FruitCatalogEntity existing = em.find(FruitCatalogEntity.class, fruit.getFruitId());
                if (existing == null) {
                    return false;
                }
                existing.setFruitName(fruit.getFruitName());
                existing.setSourceCityId(fruit.getSourceCityId());
                return true;
            });
        } catch (RuntimeException ex) {
            return false;
        }
    }

    @Override
    public boolean deleteFruit(String fruitId) {
        try {
            return inTx(em -> {
                FruitCatalogEntity existing = em.find(FruitCatalogEntity.class, fruitId);
                if (existing == null) {
                    return false;
                }
                em.remove(existing);
                return true;
            });
        } catch (RuntimeException ex) {
            return false;
        }
    }

    @Override
    public List<CountryBean> getAllCountries() {
        return inReadOnly(em -> em.createQuery("select c from CountryLookupEntity c", CountryLookupEntity.class)
                .getResultList()
                .stream()
                .map(JpaInventoryFruitRepository::toCountryBean)
                .toList());
    }

    @Override
    public List<CityBean> getAllCities() {
        return inReadOnly(em -> em.createQuery("select c from CityLookupEntity c", CityLookupEntity.class)
                .getResultList()
                .stream()
                .map(JpaInventoryFruitRepository::toCityBean)
                .toList());
    }

    @Override
    public List<CityBean> getCitiesByCountryId(String countryId) {
        return inReadOnly(em -> em.createQuery(
                        "select c from CityLookupEntity c where c.countryId = :countryId", CityLookupEntity.class)
                .setParameter("countryId", countryId)
                .getResultList()
                .stream()
                .map(JpaInventoryFruitRepository::toCityBean)
                .toList());
    }

    private static FruitBean toFruitBean(FruitCatalogEntity entity) {
        FruitBean bean = new FruitBean();
        bean.setFruitId(entity.getFruitId());
        bean.setFruitName(entity.getFruitName());
        bean.setSourceCityId(entity.getSourceCityId());
        return bean;
    }

    private static FruitCatalogEntity toEntity(FruitBean bean) {
        FruitCatalogEntity entity = new FruitCatalogEntity();
        entity.setFruitId(bean.getFruitId());
        entity.setFruitName(bean.getFruitName());
        entity.setSourceCityId(bean.getSourceCityId());
        return entity;
    }

    private static CountryBean toCountryBean(CountryLookupEntity entity) {
        CountryBean bean = new CountryBean();
        bean.setCountryId(entity.getCountryId());
        bean.setCountryName(entity.getCountryName());
        return bean;
    }

    private static CityBean toCityBean(CityLookupEntity entity) {
        CityBean bean = new CityBean();
        bean.setCityId(entity.getCityId());
        bean.setCityName(entity.getCityName());
        bean.setCountryId(entity.getCountryId());
        return bean;
    }
}
