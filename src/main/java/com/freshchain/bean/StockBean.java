/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.freshchain.bean;

import java.io.Serializable;

/**
 * @author denys
 */
public class StockBean implements Serializable {
    private String stockId;
    private String locationType; // 'Shop' or 'Warehouse'
    private String locationId;
    private String fruitId;
    private int quantity;
    private String level;

    public StockBean() {
    }

    public StockBean(String fruitId, String stockId, String locationType, String locationId, int quantity, String level) {
        this.fruitId = fruitId;
        this.stockId = stockId;
        this.locationType = locationType;
        this.locationId = locationId;
        this.quantity = quantity;
        this.level = level;
    }

    public String getStockId() {
        return stockId;
    }

    public void setStockId(String stockId) {
        this.stockId = stockId;
    }

    public String getLocationType() {
        return locationType;
    }

    public void setLocationType(String locationType) {
        this.locationType = locationType;
    }

    public String getLocationId() {
        return locationId;
    }

    public void setLocationId(String locationId) {
        this.locationId = locationId;
    }

    public String getFruitId() {
        return fruitId;
    }

    public void setFruitId(String fruitId) {
        this.fruitId = fruitId;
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
        return "StockBean{" + "stockId='" + stockId + '\'' + ", locationType='" + locationType + '\'' + ", locationId='" + locationId + '\'' + ", fruitId='" + fruitId + '\'' + ", quantity=" + quantity + ", level='" + level + '\'' + '}';
    }
}
