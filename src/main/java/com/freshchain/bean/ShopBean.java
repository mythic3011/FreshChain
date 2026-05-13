/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.freshchain.bean;

/**
 * @author denys
 */

import java.io.Serializable;

public class ShopBean implements Serializable {
    private String shopId;
    private String shopName;
    private String cityId;

    public ShopBean() {
    }

    public ShopBean(String shopId, String shopName, String cityId) {
        this.shopId = shopId;
        this.shopName = shopName;
        this.cityId = cityId;
    }

    public String getShopId() {
        return shopId;
    }

    public void setShopId(String shopId) {
        this.shopId = shopId;
    }

    public String getShopName() {
        return shopName;
    }

    public void setShopName(String shopName) {
        this.shopName = shopName;
    }

    public String getCityId() {
        return cityId;
    }

    public void setCityId(String cityId) {
        this.cityId = cityId;
    }
}