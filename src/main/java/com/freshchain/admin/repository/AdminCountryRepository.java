package com.freshchain.admin.repository;

import com.freshchain.bean.CountryBean;
import java.util.List;

public interface AdminCountryRepository {
    List<CountryBean> getAllCountries();
    CountryBean getCountryById(String countryId);
    boolean addCountry(CountryBean country);
    void updateCountry(CountryBean country);
    void deleteCountry(String countryId);
}
