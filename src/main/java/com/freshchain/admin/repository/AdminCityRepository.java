package com.freshchain.admin.repository;

import com.freshchain.bean.CityBean;
import com.freshchain.bean.CountryBean;
import java.util.List;

public interface AdminCityRepository {
    List<CityBean> getAllCities();
    List<CityBean> getCitiesByCountryId(String countryId);
    boolean addCity(CityBean city);
    void updateCity(CityBean city);
    void deleteCity(String cityId);
    List<CountryBean> getAllCountries();
}
