/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.freshchain.bean;

/**
 * @author denys
 */

import java.io.Serializable;

public class CountryFruitStockBean implements Serializable {
    private String countryId;
    private String countryName;
    private String fruitId;
    private String fruitName;
    private int quantity;
    private String level;

    public CountryFruitStockBean() {
    }

    public CountryFruitStockBean(int quantity, String countryId, String countryName, String fruitId, String fruitName, String level) {
        this.quantity = quantity;
        this.countryId = countryId;
        this.countryName = countryName;
        this.fruitId = fruitId;
        this.fruitName = fruitName;
        this.level = level;
    }

    public String getCountryId() {
        return countryId;
    }

    public void setCountryId(String countryId) {
        this.countryId = countryId;
    }

    public String getCountryName() {
        return countryName;
    }

    public void setCountryName(String countryName) {
        this.countryName = countryName;
    }

    public String getFruitId() {
        return fruitId;
    }

    public void setFruitId(String fruitId) {
        this.fruitId = fruitId;
    }

    public String getFruitName() {
        return fruitName;
    }

    public void setFruitName(String fruitName) {
        this.fruitName = fruitName;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    @Override
    public String toString() {
        return "CountryFruitStockBean{" +
                "countryId='" + countryId + '\'' +
                ", countryName='" + countryName + '\'' +
                ", fruitId='" + fruitId + '\'' +
                ", fruitName='" + fruitName + '\'' +
                ", quantity=" + quantity +
                ", level='" + level + '\'' +
                '}';
    }
}
