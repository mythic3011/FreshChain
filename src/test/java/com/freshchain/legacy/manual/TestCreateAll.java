/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.freshchain.legacy.manual;

import com.freshchain.shared.web.DomainTypes;
/**
 * @author denys
 */

import com.freshchain.bean.*;
import com.freshchain.db.*;

public class TestCreateAll {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/ITP4511_db";
        String username = "root";
        String password = "";

        // create db


        // Initialize DB handlers
        CountryDB countryDB = new CountryDB(url, username, password);
        CityDB cityDB = new CityDB(url, username, password);
        ShopDB shopDB = new ShopDB(url, username, password);
        FruitDB fruitDB = new FruitDB(url, username, password);
        StockDB stockDB = new StockDB(url, username, password);

        // Step 1: Create tables in the correct order
        countryDB.createCountryTable();
        cityDB.createCityTable();
        shopDB.createShopTable();
        fruitDB.createFruitTable();
        stockDB.createStockTable();

        // Step 2: Insert sample countries
        countryDB.addCountry(new CountryBean("C001", "USA"));
        countryDB.addCountry(new CountryBean("C002", "Brazil"));

        // Step 3: Insert sample cities
        cityDB.addCity(new CityBean("CT001", "New York", "C001"));
        cityDB.addCity(new CityBean("CT002", "Los Angeles", "C001"));
        cityDB.addCity(new CityBean("CT003", "São Paulo", "C002"));

        // Step 4: Insert sample shops
        shopDB.addShop(new ShopBean("L001", "Downtown Market", "CT001"));
        shopDB.addShop(new ShopBean("L002", "Central Warehouse", "CT002"));
        shopDB.addShop(new ShopBean("L003", "Fruit Plaza", "CT003"));

        // Step 5: Insert sample fruits
        FruitBean fruit1 = new FruitBean();
        fruit1.setFruitId("F001");
        fruit1.setFruitName("Apple");
        fruit1.setSourceCityId("CT001"); // USA

        FruitBean fruit2 = new FruitBean();
        fruit2.setFruitId("F002");
        fruit2.setFruitName("Banana");
        fruit2.setSourceCityId("CT002"); // Brazil

        FruitBean fruit3 = new FruitBean();
        fruit3.setFruitId("F003");
        fruit3.setFruitName("Mango");
        fruit3.setSourceCityId("CT003"); // Brazil

        fruitDB.addFruit(fruit1);
        fruitDB.addFruit(fruit2);
        fruitDB.addFruit(fruit3);

        // Step 6: Insert stock records
        StockBean stock1 = new StockBean();
        stock1.setStockId("S001");
        stock1.setLocationType(DomainTypes.Location.SHOP);
        stock1.setLocationId("L001");
        stock1.setFruitId("F001");
        stock1.setQuantity(100);

        StockBean stock2 = new StockBean();
        stock2.setStockId("S002");
        stock2.setLocationType(DomainTypes.Location.WAREHOUSE);
        stock2.setLocationId("L002");
        stock2.setFruitId("F002");
        stock2.setQuantity(200);

        StockBean stock3 = new StockBean();
        stock3.setStockId("S003");
        stock3.setLocationType(DomainTypes.Location.SHOP);
        stock3.setLocationId("L003");
        stock3.setFruitId("F003");
        stock3.setQuantity(150);

        // Execute stock insertions
        boolean r1 = stockDB.addStock(stock1);
        boolean r2 = stockDB.addStock(stock2);
        boolean r3 = stockDB.addStock(stock3);
    }
}
