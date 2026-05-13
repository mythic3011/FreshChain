package com.freshchain.requests.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "reserve")
public class ReservationEntity {
    @Id
    @Column(name = "reservation_id", nullable = false, length = 5)
    private String reservationId;

    @Column(name = "fruit_id", nullable = false, length = 5)
    private String fruitId;

    @Column(name = "shop_id", nullable = false, length = 5)
    private String shopId;

    @Column(name = "quantity", nullable = false)
    private int quantity;

    @Column(name = "reserve_date", nullable = false)
    @Temporal(TemporalType.DATE)
    private Date reserveDate;

    @Column(name = "status", length = 20)
    private String status;

    public String getReservationId() {
        return reservationId;
    }

    public void setReservationId(String reservationId) {
        this.reservationId = reservationId;
    }

    public String getFruitId() {
        return fruitId;
    }

    public void setFruitId(String fruitId) {
        this.fruitId = fruitId;
    }

    public String getShopId() {
        return shopId;
    }

    public void setShopId(String shopId) {
        this.shopId = shopId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public Date getReserveDate() {
        return reserveDate;
    }

    public void setReserveDate(Date reserveDate) {
        this.reserveDate = reserveDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
