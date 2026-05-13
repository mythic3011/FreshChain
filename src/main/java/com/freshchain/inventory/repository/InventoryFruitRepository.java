package com.freshchain.inventory.repository;

import com.freshchain.bean.CityBean;
import com.freshchain.bean.CountryBean;
import com.freshchain.bean.FruitBean;
import com.freshchain.bean.FruitLocationBean;
import java.util.List;

public interface InventoryFruitRepository {
    List<FruitBean> getAllFruits();
    List<FruitLocationBean> getAllFruitWithLocation();
    boolean addFruit(FruitBean fruit);
    boolean updateFruit(FruitBean fruit);
    boolean deleteFruit(String fruitId);
    List<CountryBean> getAllCountries();
    List<CityBean> getAllCities();
    List<CityBean> getCitiesByCountryId(String countryId);
}
