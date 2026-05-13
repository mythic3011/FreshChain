package com.freshchain.admin.service;

import com.freshchain.admin.repository.AdminCityRepository;
import com.freshchain.bean.CityBean;
import com.freshchain.bean.CountryBean;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class AdminCityService {
    private final AdminCityRepository repository;

    public AdminCityService(AdminCityRepository repository) {
        this.repository = repository;
    }

    public List<CountryBean> getAllCountries() {
        return repository.getAllCountries();
    }

    public List<CityBean> getAllCities() {
        return repository.getAllCities();
    }

    public List<CityBean> getCitiesByCountryId(String countryId) {
        return repository.getCitiesByCountryId(countryId);
    }

    public Optional<CityBean> findCityById(String cityId) {
        return repository.getAllCities().stream().filter(c -> c.getCityId().equals(cityId)).findFirst();
    }

    public String nextCityId(String cityName) {
        String baseId = cityName.length() >= 3 ? cityName.substring(0, 3).toUpperCase() : cityName.toUpperCase();
        ArrayList<CityBean> existingCities = new ArrayList<>(repository.getAllCities());
        String cityId = baseId;
        int suffix = 1;
        while (containsCityId(existingCities, cityId)) {
            cityId = baseId + suffix;
            suffix++;
        }
        return cityId;
    }

    private boolean containsCityId(List<CityBean> cities, String cityId) {
        for (CityBean city : cities) {
            if (city.getCityId().equals(cityId)) {
                return true;
            }
        }
        return false;
    }

    public boolean createCity(String cityName, String countryId) {
        CityBean city = new CityBean();
        city.setCityId(nextCityId(cityName));
        city.setCityName(cityName);
        city.setCountryId(countryId);
        return repository.addCity(city);
    }

    public void updateCity(String cityId, String cityName, String countryId) {
        CityBean city = new CityBean();
        city.setCityId(cityId);
        city.setCityName(cityName);
        city.setCountryId(countryId);
        repository.updateCity(city);
    }

    public void deleteCity(String cityId) {
        repository.deleteCity(cityId);
    }
}
