package com.freshchain.inventory.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "shop")
public class ShopEntity {
    @Id
    @Column(name = "shop_id", nullable = false, length = 5)
    private String shopId;

    @Column(name = "city_id", nullable = false, length = 5)
    private String cityId;

    public String getShopId() {
        return shopId;
    }

    public void setShopId(String shopId) {
        this.shopId = shopId;
    }

    public String getCityId() {
        return cityId;
    }

    public void setCityId(String cityId) {
        this.cityId = cityId;
    }
}
