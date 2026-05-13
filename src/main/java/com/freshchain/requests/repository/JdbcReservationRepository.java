package com.freshchain.requests.repository;

import com.freshchain.bean.ReserveBean;
import com.freshchain.db.ReserveDB;
import java.util.ArrayList;
import java.util.List;

public final class JdbcReservationRepository implements ReservationRepository {
    private final ReserveDB reserveDb;

    public JdbcReservationRepository(ReserveDB reserveDb) {
        this.reserveDb = reserveDb;
    }

    @Override
    public void createReserveTable() {
        reserveDb.createReserveTable();
    }

    @Override
    public boolean addReservation(ReserveBean reserveBean) {
        return reserveDb.addReservation(reserveBean);
    }

    @Override
    public List<ReserveBean> getReservationsByShopId(String shopId) {
        return new ArrayList<>(reserveDb.getReservationsByShopId(shopId));
    }
}
