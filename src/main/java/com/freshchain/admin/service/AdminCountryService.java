package com.freshchain.admin.service;

import com.freshchain.admin.repository.AdminCountryRepository;
import com.freshchain.bean.CountryBean;
import java.util.ArrayList;
import java.util.List;

public final class AdminCountryService {
    private final AdminCountryRepository repository;

    public AdminCountryService(AdminCountryRepository repository) {
        this.repository = repository;
    }

    public List<CountryBean> getAllCountries() {
        return repository.getAllCountries();
    }

    public CountryBean findCountryById(String countryId) {
        return repository.getCountryById(countryId);
    }

    public String nextCountryId() {
        ArrayList<CountryBean> countries = new ArrayList<>(repository.getAllCountries());
        if (countries.isEmpty()) {
            return "C001";
        }
        String lastId = countries.stream().map(CountryBean::getCountryId).max((id1, id2) -> {
            int num1 = Integer.parseInt(id1.replaceAll("\\D", ""));
            int num2 = Integer.parseInt(id2.replaceAll("\\D", ""));
            return Integer.compare(num1, num2);
        }).orElse("C000");
        String prefix = lastId.replaceAll("\\d.*", "");
        if (prefix.isEmpty()) {
            prefix = "C";
        }
        int numValue = Integer.parseInt(lastId.replaceAll("\\D", "")) + 1;
        return prefix + String.format("%03d", numValue);
    }

    public boolean createCountry(String countryName) {
        CountryBean country = new CountryBean();
        country.setCountryId(nextCountryId());
        country.setCountryName(countryName);
        return repository.addCountry(country);
    }

    public void updateCountry(String countryId, String countryName) {
        CountryBean country = new CountryBean();
        country.setCountryId(countryId);
        country.setCountryName(countryName);
        repository.updateCountry(country);
    }

    public void deleteCountry(String countryId) {
        repository.deleteCountry(countryId);
    }
}
