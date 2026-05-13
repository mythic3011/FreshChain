package com.freshchain.reporting.repository;

import com.freshchain.bean.ReserveBean;
import com.freshchain.db.ReserveDB;
import java.util.ArrayList;
import java.util.List;

public final class JdbcReserveNeedsReportRepository implements ReserveNeedsReportRepository {
    private final ReserveDB reserveDb;

    public JdbcReserveNeedsReportRepository(ReserveDB reserveDb) {
        this.reserveDb = reserveDb;
    }

    @Override
    public List<ReserveBean> getAllReservations() {
        return new ArrayList<>(reserveDb.getAllReservations());
    }

    @Override
    public List<ReserveBean> getReservationsByShopId(String shopId) {
        return new ArrayList<>(reserveDb.getReservationsByShopId(shopId));
    }

    @Override
    public List<ReserveBean> getReservationsByCity(String cityName) {
        return new ArrayList<>(reserveDb.getReservationsByCity(cityName));
    }

    @Override
    public List<ReserveBean> getReservationsByCountry(String countryName) {
        return new ArrayList<>(reserveDb.getReservationsByCountry(countryName));
    }
}
