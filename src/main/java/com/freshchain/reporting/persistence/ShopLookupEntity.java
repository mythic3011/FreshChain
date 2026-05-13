package com.freshchain.reporting.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "shop")
public class ShopLookupEntity {
    @Id
    @Column(name = "shop_id", nullable = false, length = 5)
    private String shopId;

    @Column(name = "shop_name", nullable = false)
    private String shopName;

    @Column(name = "city_id", nullable = false, length = 5)
    private String cityId;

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
