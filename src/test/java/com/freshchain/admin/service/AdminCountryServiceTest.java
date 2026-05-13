package com.freshchain.admin.service;

import com.freshchain.admin.repository.AdminCountryRepository;
import com.freshchain.bean.CountryBean;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AdminCountryServiceTest {
    @Test
    void nextCountryIdIncrementsHighestNumericSuffix() {
        FakeAdminCountryRepository repository = new FakeAdminCountryRepository();
        repository.add(seedCountry("C001", "One"));
        repository.add(seedCountry("C009", "Nine"));

        AdminCountryService service = new AdminCountryService(repository);

        assertEquals("C010", service.nextCountryId());
    }

    @Test
    void createCountryUsesGeneratedId() {
        FakeAdminCountryRepository repository = new FakeAdminCountryRepository();
        repository.add(seedCountry("C001", "One"));
        AdminCountryService service = new AdminCountryService(repository);

        boolean created = service.createCountry("Two");

        assertTrue(created);
        assertEquals(2, repository.countries.size());
        assertEquals("C002", repository.countries.get(1).getCountryId());
        assertEquals("Two", repository.countries.get(1).getCountryName());
    }

    private static CountryBean seedCountry(String id, String name) {
        CountryBean bean = new CountryBean();
        bean.setCountryId(id);
        bean.setCountryName(name);
        return bean;
    }

    private static final class FakeAdminCountryRepository implements AdminCountryRepository {
        private final List<CountryBean> countries = new ArrayList<>();

        @Override
        public List<CountryBean> getAllCountries() {
            return new ArrayList<>(countries);
        }

        @Override
        public CountryBean getCountryById(String countryId) {
            return countries.stream().filter(c -> c.getCountryId().equals(countryId)).findFirst().orElse(null);
        }

        @Override
        public boolean addCountry(CountryBean country) {
            return add(country);
        }

        private boolean add(CountryBean country) {
            countries.add(country);
            return true;
        }

        @Override
        public void updateCountry(CountryBean country) {
            for (CountryBean existing : countries) {
                if (existing.getCountryId().equals(country.getCountryId())) {
                    existing.setCountryName(country.getCountryName());
                    return;
                }
            }
        }

        @Override
        public void deleteCountry(String countryId) {
            countries.removeIf(c -> c.getCountryId().equals(countryId));
        }
    }
}
