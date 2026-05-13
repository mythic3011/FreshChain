package com.freshchain.bean;

import java.io.Serializable;
import java.sql.Timestamp;

public class DeliveryBean implements Serializable {
    private String deliveryId;
    private String type;
    private String referenceId;
    private String fromLocation;
    private String toLocation;
    private Timestamp deliveredAt;
    private Timestamp deliveredTime;
    private String fruitId;

    public DeliveryBean(String deliveryId, String type, String referenceId, String fromLocation, String toLocation, Timestamp deliveredAt, Timestamp deliveredTime, String fruitId) {
        this.deliveryId = deliveryId;
        this.type = type;
        this.referenceId = referenceId;
        this.fromLocation = fromLocation;
        this.toLocation = toLocation;
        this.deliveredAt = deliveredAt;
        this.deliveredTime = deliveredTime;
        this.fruitId = fruitId;
    }

    public DeliveryBean() {
    }


    public String getDeliveryId() {
        return deliveryId;
    }

    public void setDeliveryId(String deliveryId) {
        this.deliveryId = deliveryId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getReferenceId() {
        return referenceId;
    }

    public void setReferenceId(String referenceId) {
        this.referenceId = referenceId;
    }

    public String getFromLocation() {
        return fromLocation;
    }

    public void setFromLocation(String fromLocation) {
        this.fromLocation = fromLocation;
    }

    public String getToLocation() {
        return toLocation;
    }

    public void setToLocation(String toLocation) {
        this.toLocation = toLocation;
    }


    public String getFruitId() {
        return fruitId;
    }

    public void setFruitId(String fruitId) {
        this.fruitId = fruitId;
    }


    public Timestamp getDeliveredAt() {
        return deliveredAt;
    }

    public void setDeliveredAt(Timestamp deliveredAt) {
        this.deliveredAt = deliveredAt;
    }

    public Timestamp getDeliveredTime() {
        return deliveredTime;
    }

    public void setDeliveredTime(Timestamp deliveredTime) {
        this.deliveredTime = deliveredTime;
    }

    @Override
    public String toString() {
        return "DeliveryBean{" + "deliveryId='" + deliveryId + '\'' + ", type='" + type + '\'' + ", referenceId='" + referenceId + '\'' + ", fromLocation='" + fromLocation + '\'' + ", toLocation='" + toLocation + '\'' + ", deliveredAt=" + deliveredAt + ", deliveredTime=" + deliveredTime + ", fruitId='" + fruitId + '\'' + '}';
    }
}

