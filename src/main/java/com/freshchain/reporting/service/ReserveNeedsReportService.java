package com.freshchain.reporting.service;

import com.freshchain.shared.web.DomainTypes;
import com.freshchain.bean.ReserveBean;
import com.freshchain.reporting.repository.ReserveNeedsReportRepository;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public final class ReserveNeedsReportService {
    private final ReserveNeedsReportRepository repository;

    public ReserveNeedsReportService(ReserveNeedsReportRepository repository) {
        this.repository = repository;
    }

    public List<ReserveBean> resolveReserveNeeds(String filterType, String filterValue) {
        if (filterType == null || filterValue == null || filterValue.isEmpty()) {
            return repository.getAllReservations();
        }
        return switch (filterType) {
            case "shop" -> repository.getReservationsByShopId(filterValue);
            case DomainTypes.FlowStep.CITY -> repository.getReservationsByCityId(filterValue);
            case DomainTypes.FlowStep.COUNTRY -> repository.getReservationsByCountryId(filterValue);
            default -> repository.getAllReservations();
        };
    }

    public HashMap<String, Integer> aggregateNeeds(List<ReserveBean> reserveNeeds) {
        HashMap<String, Integer> aggregatedNeeds = new HashMap<>();
        for (ReserveBean reserve : reserveNeeds) {
            String key = reserve.getFruitId();
            int qty = Integer.parseInt(reserve.getQuantity());
            aggregatedNeeds.put(key, aggregatedNeeds.getOrDefault(key, 0) + qty);
        }
        return aggregatedNeeds;
    }

    public ArrayList<ReserveBean> asArrayList(List<ReserveBean> reserveNeeds) {
        return new ArrayList<>(reserveNeeds);
    }
}
