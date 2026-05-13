package com.freshchain.requests.web;

import com.freshchain.requests.repository.JpaBorrowRequestRepository;
import com.freshchain.requests.repository.JpaReservationRepository;
import com.freshchain.requests.service.BorrowRequestService;
import com.freshchain.requests.service.ReservationService;
import jakarta.servlet.ServletContext;

public final class RequestsWebDependencies {
    private RequestsWebDependencies() {
    }

    public static RequestsWebDependencies from(ServletContext context) {
        return new RequestsWebDependencies();
    }

    public BorrowRequestService borrowRequestService() {
        return new BorrowRequestService(new JpaBorrowRequestRepository());
    }

    public ReservationService reservationService() {
        return new ReservationService(new JpaReservationRepository());
    }
}
