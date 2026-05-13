package com.freshchain.admin.repository;

import com.freshchain.admin.persistence.AdminWarehouseEntity;
import com.freshchain.bean.CityBean;
import com.freshchain.bean.CountryBean;
import com.freshchain.bean.WarehouseBean;
import com.freshchain.reporting.persistence.CityLookupEntity;
import com.freshchain.reporting.persistence.CountryLookupEntity;
import com.freshchain.shared.persistence.AbstractJpaRepositorySupport;
import java.util.List;

public final class JpaAdminWarehouseRepository extends AbstractJpaRepositorySupport implements AdminWarehouseRepository {
    @Override
    public List<WarehouseBean> getAllWarehouses() {
        return inReadOnly(em -> em.createQuery("select w from AdminWarehouseEntity w", AdminWarehouseEntity.class)
                .getResultList()
                .stream()
                .map(AdminJpaMapper::toWarehouseBean)
                .toList());
    }

    @Override
    public boolean addWarehouse(WarehouseBean warehouse) {
        try {
            return inTx(em -> {
                AdminWarehouseEntity entity = new AdminWarehouseEntity();
                entity.setWarehouseId(warehouse.getWarehouseId());
                entity.setWarehouseName(warehouse.getWarehouseName());
                entity.setCityId(warehouse.getCityId());
                entity.setCentral(warehouse.isCentral());
                em.persist(entity);
                return true;
            });
        } catch (RuntimeException ex) {
            return false;
        }
    }

    @Override
    public boolean updateWarehouse(WarehouseBean warehouse) {
        try {
            return inTx(em -> {
                AdminWarehouseEntity entity = em.find(AdminWarehouseEntity.class, warehouse.getWarehouseId());
                if (entity == null) {
                    return false;
                }
                entity.setWarehouseName(warehouse.getWarehouseName());
                entity.setCityId(warehouse.getCityId());
                entity.setCentral(warehouse.isCentral());
                return true;
            });
        } catch (RuntimeException ex) {
            return false;
        }
    }

    @Override
    public boolean deleteWarehouse(String warehouseId) {
        try {
            return inTx(em -> {
                AdminWarehouseEntity entity = em.find(AdminWarehouseEntity.class, warehouseId);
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
