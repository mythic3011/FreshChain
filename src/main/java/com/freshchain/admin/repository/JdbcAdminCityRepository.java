package com.freshchain.admin.repository;

import com.freshchain.bean.CityBean;
import com.freshchain.bean.CountryBean;
import com.freshchain.db.CityDB;
import com.freshchain.db.CountryDB;
import java.util.ArrayList;
import java.util.List;

public final class JdbcAdminCityRepository implements AdminCityRepository {
    private final CityDB cityDb;
    private final CountryDB countryDb;

    public JdbcAdminCityRepository(CityDB cityDb, CountryDB countryDb) {
        this.cityDb = cityDb;
        this.countryDb = countryDb;
    }

    @Override
    public List<CityBean> getAllCities() {
        return new ArrayList<>(cityDb.getAllCities());
    }

    @Override
    public List<CityBean> getCitiesByCountryId(String countryId) {
        return new ArrayList<>(cityDb.getCitiesByCountryId(countryId));
    }

    @Override
    public boolean addCity(CityBean city) {
        return cityDb.addCity(city);
    }

    @Override
    public void updateCity(CityBean city) {
        cityDb.updateCity(city);
    }

    @Override
    public void deleteCity(String cityId) {
        cityDb.deleteCity(cityId);
    }

    @Override
    public List<CountryBean> getAllCountries() {
        return new ArrayList<>(countryDb.getAllCountries());
    }
}
