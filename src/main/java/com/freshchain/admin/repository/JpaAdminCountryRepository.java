package com.freshchain.admin.repository;

import com.freshchain.bean.CountryBean;
import com.freshchain.reporting.persistence.CountryLookupEntity;
import com.freshchain.shared.persistence.AbstractJpaRepositorySupport;
import java.util.List;

public final class JpaAdminCountryRepository extends AbstractJpaRepositorySupport implements AdminCountryRepository {
    @Override
    public List<CountryBean> getAllCountries() {
        return inReadOnly(em -> em.createQuery("select c from CountryLookupEntity c", CountryLookupEntity.class)
                .getResultList()
                .stream()
                .map(AdminJpaMapper::toCountryBean)
                .toList());
    }

    @Override
    public CountryBean getCountryById(String countryId) {
        return inReadOnly(em -> {
            CountryLookupEntity entity = em.find(CountryLookupEntity.class, countryId);
            return entity == null ? null : AdminJpaMapper.toCountryBean(entity);
        });
    }

    @Override
    public boolean addCountry(CountryBean country) {
        try {
            return inTx(em -> {
                CountryLookupEntity entity = new CountryLookupEntity();
                entity.setCountryId(country.getCountryId());
                entity.setCountryName(country.getCountryName());
                em.persist(entity);
                return true;
            });
        } catch (RuntimeException ex) {
            return false;
        }
    }

    @Override
    public void updateCountry(CountryBean country) {
        inTx(em -> {
            CountryLookupEntity entity = em.find(CountryLookupEntity.class, country.getCountryId());
            if (entity != null) {
                entity.setCountryName(country.getCountryName());
            }
            return null;
        });
    }

    @Override
    public void deleteCountry(String countryId) {
        inTx(em -> {
            CountryLookupEntity entity = em.find(CountryLookupEntity.class, countryId);
            if (entity != null) {
                em.remove(entity);
            }
            return null;
        });
    }
}
