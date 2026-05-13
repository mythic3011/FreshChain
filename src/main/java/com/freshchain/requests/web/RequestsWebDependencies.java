package com.freshchain.requests.web;

import com.freshchain.db.ReserveDB;
import com.freshchain.db.StockDB;
import com.freshchain.requests.repository.JdbcBorrowRequestRepository;
import com.freshchain.requests.repository.JdbcReservationRepository;
import com.freshchain.requests.service.BorrowRequestService;
import com.freshchain.requests.service.ReservationService;
import com.freshchain.shared.config.DbConnectionConfig;
import jakarta.servlet.ServletContext;

public final class RequestsWebDependencies {
    private final DbConnectionConfig config;

    private RequestsWebDependencies(DbConnectionConfig config) {
        this.config = config;
    }

    public static RequestsWebDependencies from(ServletContext context) {
        return new RequestsWebDependencies(DbConnectionConfig.from(context));
    }

    public BorrowRequestService borrowRequestService() {
        return new BorrowRequestService(new JdbcBorrowRequestRepository(stockDb()));
    }

    public ReservationService reservationService() {
        return new ReservationService(new JdbcReservationRepository(reserveDb()));
    }

    private StockDB stockDb() {
        return new StockDB(config.dbUrl(), config.dbUser(), config.dbPassword());
    }

    private ReserveDB reserveDb() {
        return new ReserveDB(config.dbUrl(), config.dbUser(), config.dbPassword());
    }
}
