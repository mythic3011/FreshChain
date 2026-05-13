package com.freshchain.inventory.service;

import com.freshchain.bean.CityBean;
import com.freshchain.bean.CountryBean;
import com.freshchain.bean.FruitBean;
import com.freshchain.bean.FruitLocationBean;
import com.freshchain.inventory.repository.InventoryFruitRepository;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InventoryFruitServiceTest {
    @Test
    void nextFruitIdUsesMaxNumericSuffix() {
        FakeInventoryFruitRepository repository = new FakeInventoryFruitRepository();
        repository.fruits.add(seedFruit("F001", "Apple", "HKG"));
        repository.fruits.add(seedFruit("F018", "Mango", "MNL"));
        InventoryFruitService service = new InventoryFruitService(repository);

        assertEquals("F019", service.nextFruitId());
    }

    @Test
    void createFruitStoresFruitWithGeneratedId() {
        FakeInventoryFruitRepository repository = new FakeInventoryFruitRepository();
        repository.fruits.add(seedFruit("F001", "Apple", "HKG"));
        InventoryFruitService service = new InventoryFruitService(repository);

        boolean created = service.createFruit("Banana", "BKK");

        assertTrue(created);
        FruitBean fruit = repository.fruits.get(1);
        assertEquals("F002", fruit.getFruitId());
        assertEquals("Banana", fruit.getFruitName());
        assertEquals("BKK", fruit.getSourceCityId());
    }

    private static FruitBean seedFruit(String id, String name, String sourceCityId) {
        FruitBean bean = new FruitBean();
        bean.setFruitId(id);
        bean.setFruitName(name);
        bean.setSourceCityId(sourceCityId);
        return bean;
    }

    private static final class FakeInventoryFruitRepository implements InventoryFruitRepository {
        private final List<FruitBean> fruits = new ArrayList<>();

        @Override
        public List<FruitBean> getAllFruits() {
            return new ArrayList<>(fruits);
        }

        @Override
        public List<FruitLocationBean> getAllFruitWithLocation() {
            return new ArrayList<>();
        }

        @Override
        public boolean addFruit(FruitBean fruit) {
            fruits.add(fruit);
            return true;
        }

        @Override
        public boolean updateFruit(FruitBean fruit) {
            for (FruitBean existing : fruits) {
                if (existing.getFruitId().equals(fruit.getFruitId())) {
                    existing.setFruitName(fruit.getFruitName());
                    existing.setSourceCityId(fruit.getSourceCityId());
                    return true;
                }
            }
            return false;
        }

        @Override
        public boolean deleteFruit(String fruitId) {
            return fruits.removeIf(f -> f.getFruitId().equals(fruitId));
        }

        @Override
        public List<CountryBean> getAllCountries() {
            return new ArrayList<>();
        }

        @Override
        public List<CityBean> getAllCities() {
            return new ArrayList<>();
        }

        @Override
        public List<CityBean> getCitiesByCountryId(String countryId) {
            return new ArrayList<>();
        }
    }
}
