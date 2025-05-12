/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ict.bean;

import java.io.Serializable;

/**
 *
 * @author denys
 */
import java.io.Serializable;

public class WarehouseBean implements Serializable {
    private String warehouseId;
    private String warehouseName;
    private String cityId;
    private String storeId;
    private boolean isCentral;

    public WarehouseBean() {
    }

    public WarehouseBean(String warehouseId, String warehouseName, String cityId, String storeId, boolean isCentral) {
        this.warehouseId = warehouseId;
        this.warehouseName = warehouseName;
        this.cityId = cityId;
        this.storeId = storeId;
        this.isCentral = isCentral;
    }

    public String getWarehouseId() {
        return warehouseId;
    }

    public void setWarehouseId(String warehouseId) {
        this.warehouseId = warehouseId;
    }

    public String getWarehouseName() {
        return warehouseName;
    }

    public void setWarehouseName(String warehouseName) {
        this.warehouseName = warehouseName;
    }

    public String getCityId() {
        return cityId;
    }

    public void setCityId(String cityId) {
        this.cityId = cityId;
    }

    public String getStoreId() {
        return storeId;
    }

    public void setStoreId(String storeId) {
        this.storeId = storeId;
    }

    public boolean isCentral() {
        return isCentral;
    }

    public void setCentral(boolean central) {
        isCentral = central;
    }
}