package com.freshchain.reporting.repository;

import com.freshchain.bean.ReserveBean;
import java.util.List;

public interface ReserveNeedsReportRepository {
    List<ReserveBean> getAllReservations();
    List<ReserveBean> getReservationsByShopId(String shopId);
    List<ReserveBean> getReservationsByCity(String cityName);
    List<ReserveBean> getReservationsByCountry(String countryName);
}
