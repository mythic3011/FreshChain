package com.freshchain.delivery.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "warehouse")
public class WarehouseEntity {
    @Id
    @Column(name = "warehouse_id", nullable = false, length = 5)
    private String warehouseId;

    @Column(name = "city_id", nullable = false, length = 5)
    private String cityId;

    @Column(name = "is_central", nullable = false)
    private boolean central;

    public String getWarehouseId() {
        return warehouseId;
    }

    public void setWarehouseId(String warehouseId) {
        this.warehouseId = warehouseId;
    }

    public String getCityId() {
        return cityId;
    }

    public void setCityId(String cityId) {
        this.cityId = cityId;
    }

    public boolean isCentral() {
        return central;
    }

    public void setCentral(boolean central) {
        this.central = central;
    }
}
