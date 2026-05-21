package com.freshchain.requests.service;

import com.freshchain.bean.ReserveBean;
import com.freshchain.requests.repository.ReservationRepository;
import java.util.Date;
import java.util.List;

public final class ReservationService {
    private final ReservationRepository repository;

    public ReservationService(ReservationRepository repository) {
        this.repository = repository;
    }

    public void initialize() {
        repository.createReserveTable();
    }

    public List<ReserveBean> getReservationsByShopId(String shopId) {
        return repository.getReservationsByShopId(shopId);
    }

    public List<ReserveBean> getAllReservations() {
        return repository.getAllReservations();
    }

    public boolean createReservation(
            String reservationId,
            String fruitId,
            String shopId,
            String quantity,
            Date reserveDate,
            String status) {
        ReserveBean bean = new ReserveBean();
        bean.setReservationId(reservationId);
        bean.setFruitId(fruitId);
        bean.setShopId(shopId);
        bean.setQuantity(quantity);
        bean.setReserveDate(reserveDate);
        bean.setStatus(status);
        return repository.addReservation(bean);
    }

    public boolean cancelReservation(String reservationId, String shopId) {
        return repository.cancelReservation(reservationId, shopId);
    }
}
