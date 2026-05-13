package com.freshchain.requests.repository;

import com.freshchain.bean.ReserveBean;
import java.util.List;

public interface ReservationRepository {
    void createReserveTable();
    boolean addReservation(ReserveBean reserveBean);
    List<ReserveBean> getReservationsByShopId(String shopId);
}
