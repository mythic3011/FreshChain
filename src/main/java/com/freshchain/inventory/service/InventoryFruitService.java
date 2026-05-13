package com.freshchain.inventory.service;

import com.freshchain.bean.CityBean;
import com.freshchain.bean.CountryBean;
import com.freshchain.bean.FruitBean;
import com.freshchain.bean.FruitLocationBean;
import com.freshchain.inventory.repository.InventoryFruitRepository;
import java.util.List;
import java.util.Optional;

public final class InventoryFruitService {
    private final InventoryFruitRepository repository;

    public InventoryFruitService(InventoryFruitRepository repository) {
        this.repository = repository;
    }

    public List<FruitBean> getAllFruits() {
        return repository.getAllFruits();
    }

    public List<FruitLocationBean> getFruitLocations() {
        return repository.getAllFruitWithLocation();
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

    public Optional<FruitBean> findFruitById(String fruitId) {
        return repository.getAllFruits().stream().filter(f -> f.getFruitId().equals(fruitId)).findFirst();
    }

    public String nextFruitId() {
        int max = 0;
        for (FruitBean fruit : repository.getAllFruits()) {
            String id = fruit.getFruitId();
            if (id != null && id.startsWith("F")) {
                try {
                    int numeric = Integer.parseInt(id.substring(1));
                    if (numeric > max) {
                        max = numeric;
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return "F" + String.format("%03d", max + 1);
    }

    public boolean createFruit(String fruitName, String sourceCityId) {
        FruitBean fruit = new FruitBean();
        fruit.setFruitId(nextFruitId());
        fruit.setFruitName(fruitName);
        fruit.setSourceCityId(sourceCityId);
        return repository.addFruit(fruit);
    }

    public boolean updateFruit(String fruitId, String fruitName, String sourceCityId) {
        FruitBean fruit = new FruitBean();
        fruit.setFruitId(fruitId);
        fruit.setFruitName(fruitName);
        fruit.setSourceCityId(sourceCityId);
        return repository.updateFruit(fruit);
    }

    public boolean deleteFruit(String fruitId) {
        return repository.deleteFruit(fruitId);
    }
}
