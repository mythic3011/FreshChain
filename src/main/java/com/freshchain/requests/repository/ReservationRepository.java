package com.freshchain.requests.repository;

import com.freshchain.bean.ReserveBean;
import java.util.List;

public interface ReservationRepository {
    boolean create(ReserveBean reservation);
    boolean edit(ReserveBean reservation);
    List<ReserveBean> list(String shopId);
    boolean cancel(String reservationId, String shopId);
    void createReserveTable();
    boolean addReservation(ReserveBean reserveBean);
    boolean cancelReservation(String reservationId, String shopId);
    List<ReserveBean> getReservationsByShopId(String shopId);
    List<ReserveBean> getAllReservations();
}
