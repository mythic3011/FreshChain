package com.freshchain.admin.service;

import com.freshchain.admin.repository.AdminCityRepository;
import com.freshchain.bean.CityBean;
import com.freshchain.bean.CountryBean;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AdminCityServiceTest {
    @Test
    void nextCityIdAppendsSuffixWhenBaseExists() {
        FakeAdminCityRepository repository = new FakeAdminCityRepository();
        repository.cities.add(seedCity("HON", "Hong Kong", "C001"));
        repository.cities.add(seedCity("HON1", "Honolulu", "C001"));
        AdminCityService service = new AdminCityService(repository);

        assertEquals("HON2", service.nextCityId("Hongzhou"));
    }

    @Test
    void createCityPersistsGeneratedIdAndCountry() {
        FakeAdminCityRepository repository = new FakeAdminCityRepository();
        repository.cities.add(seedCity("TOK", "Tokyo", "C002"));
        AdminCityService service = new AdminCityService(repository);

        boolean created = service.createCity("Toronto", "C003");

        assertTrue(created);
        CityBean createdCity = repository.cities.get(1);
        assertEquals("TOR", createdCity.getCityId());
        assertEquals("Toronto", createdCity.getCityName());
        assertEquals("C003", createdCity.getCountryId());
    }

    private static CityBean seedCity(String id, String name, String countryId) {
        CityBean city = new CityBean();
        city.setCityId(id);
        city.setCityName(name);
        city.setCountryId(countryId);
        return city;
    }

    private static final class FakeAdminCityRepository implements AdminCityRepository {
        private final List<CityBean> cities = new ArrayList<>();

        @Override
        public List<CityBean> getAllCities() {
            return new ArrayList<>(cities);
        }

        @Override
        public List<CityBean> getCitiesByCountryId(String countryId) {
            return cities.stream().filter(c -> c.getCountryId().equals(countryId)).toList();
        }

        @Override
        public boolean addCity(CityBean city) {
            cities.add(city);
            return true;
        }

        @Override
        public void updateCity(CityBean city) {
            for (CityBean existing : cities) {
                if (existing.getCityId().equals(city.getCityId())) {
                    existing.setCityName(city.getCityName());
                    existing.setCountryId(city.getCountryId());
                    return;
                }
            }
        }

        @Override
        public void deleteCity(String cityId) {
            cities.removeIf(c -> c.getCityId().equals(cityId));
        }

        @Override
        public List<CountryBean> getAllCountries() {
            return new ArrayList<>();
        }
    }
}
