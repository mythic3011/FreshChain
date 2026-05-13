/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.freshchain.bean;

/**
 * @author denys
 */

import java.io.Serializable;

public class UserBean implements Serializable {
    private String uid;
    private String username;
    private String password;
    private String role;
    private String store_id;
    private String warehouse_id;
    private String shopName;
    private String warehouseName;
    private String cityName;
    private String countryName;


    // Default constructor
    public UserBean() {
    }


    // Getters and Setters
    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getStore_id() {
        return store_id;
    }

    public void setStore_id(String store_id) {
        this.store_id = store_id;
    }

    public String getWarehouse_id() {
        return warehouse_id;
    }

    public void setWarehouse_id(String warehouse_id) {
        this.warehouse_id = warehouse_id;
    }

    public String getShopName() {
        return shopName;
    }

    public void setShopName(String shopName) {
        this.shopName = shopName;
    }

    public String getWarehouseName() {
        return warehouseName;
    }

    public void setWarehouseName(String warehouseName) {
        this.warehouseName = warehouseName;
    }

    public String getCityName() {
        return cityName;
    }

    public void setCityName(String cityName) {
        this.cityName = cityName;
    }

    public String getCountryName() {
        return countryName;
    }

    public void setCountryName(String countryName) {
        this.countryName = countryName;
    }

    public String getLocationId() {
        if (store_id != null && !store_id.isBlank()) {
            return store_id;
        }
        if (warehouse_id != null && !warehouse_id.isBlank()) {
            return warehouse_id;
        }
        return "";
    }

    public String getLocationType() {
        if (store_id != null && !store_id.isBlank()) {
            return "shop";
        }
        if (warehouse_id != null && !warehouse_id.isBlank()) {
            return "warehouse";
        }
        return "";
    }


}
