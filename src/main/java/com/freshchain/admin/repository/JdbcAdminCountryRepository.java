package com.freshchain.admin.repository;

import com.freshchain.bean.CountryBean;
import com.freshchain.db.CountryDB;
import java.util.ArrayList;
import java.util.List;

public final class JdbcAdminCountryRepository implements AdminCountryRepository {
    private final CountryDB countryDb;

    public JdbcAdminCountryRepository(CountryDB countryDb) {
        this.countryDb = countryDb;
    }

    @Override
    public List<CountryBean> getAllCountries() {
        return new ArrayList<>(countryDb.getAllCountries());
    }

    @Override
    public CountryBean getCountryById(String countryId) {
        return countryDb.getCountryById(countryId);
    }

    @Override
    public boolean addCountry(CountryBean country) {
        return countryDb.addCountry(country);
    }

    @Override
    public void updateCountry(CountryBean country) {
        countryDb.updateCountry(country);
    }

    @Override
    public void deleteCountry(String countryId) {
        countryDb.deleteCountry(countryId);
    }
}
