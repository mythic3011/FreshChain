package com.freshchain.delivery.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.sql.Timestamp;

@Entity
@Table(name = "delivery")
public class DeliveryEntity {
    @Id
    @Column(name = "delivery_id", nullable = false, length = 6)
    private String deliveryId;

    @Column(name = "type", nullable = false, length = 20)
    private String type;

    @Column(name = "reference_id", nullable = false, length = 5)
    private String referenceId;

    @Column(name = "fruit_id", nullable = false, length = 5)
    private String fruitId;

    @Column(name = "from_location", nullable = false, length = 5)
    private String fromLocation;

    @Column(name = "to_location", nullable = false, length = 5)
    private String toLocation;

    @Column(name = "delivered_at")
    private Timestamp deliveredAt;

    @Column(name = "delivered_time")
    private Timestamp deliveredTime;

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

    public String getFruitId() {
        return fruitId;
    }

    public void setFruitId(String fruitId) {
        this.fruitId = fruitId;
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
}
