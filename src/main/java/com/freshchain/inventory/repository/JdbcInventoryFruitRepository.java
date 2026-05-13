package com.freshchain.inventory.repository;

import com.freshchain.bean.CityBean;
import com.freshchain.bean.CountryBean;
import com.freshchain.bean.FruitBean;
import com.freshchain.bean.FruitLocationBean;
import com.freshchain.db.CityDB;
import com.freshchain.db.CountryDB;
import com.freshchain.db.FruitDB;
import java.util.ArrayList;
import java.util.List;

public final class JdbcInventoryFruitRepository implements InventoryFruitRepository {
    private final FruitDB fruitDb;
    private final CountryDB countryDb;
    private final CityDB cityDb;

    public JdbcInventoryFruitRepository(FruitDB fruitDb, CountryDB countryDb, CityDB cityDb) {
        this.fruitDb = fruitDb;
        this.countryDb = countryDb;
        this.cityDb = cityDb;
    }

    @Override
    public List<FruitBean> getAllFruits() {
        return new ArrayList<>(fruitDb.getAllFruits());
    }

    @Override
    public List<FruitLocationBean> getAllFruitWithLocation() {
        return new ArrayList<>(fruitDb.getAllFruitWithLocation());
    }

    @Override
    public boolean addFruit(FruitBean fruit) {
        return fruitDb.addFruit(fruit);
    }

    @Override
    public boolean updateFruit(FruitBean fruit) {
        return fruitDb.editFruit(fruit);
    }

    @Override
    public boolean deleteFruit(String fruitId) {
        return fruitDb.removeFruit(fruitId);
    }

    @Override
    public List<CountryBean> getAllCountries() {
        return new ArrayList<>(countryDb.getAllCountries());
    }

    @Override
    public List<CityBean> getAllCities() {
        return new ArrayList<>(cityDb.getAllCities());
    }

    @Override
    public List<CityBean> getCitiesByCountryId(String countryId) {
        return new ArrayList<>(cityDb.getCitiesByCountryId(countryId));
    }
}
