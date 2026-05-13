package com.freshchain.inventory.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "stock")
public class StockEntity {
    @Id
    @Column(name = "stock_id", nullable = false, length = 5)
    private String stockId;

    @Column(name = "location_type", nullable = false, length = 20)
    private String locationType;

    @Column(name = "location_id", nullable = false, length = 5)
    private String locationId;

    @Column(name = "fruit_id", nullable = false, length = 5)
    private String fruitId;

    @Column(name = "quantity", nullable = false)
    private int quantity;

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
}
