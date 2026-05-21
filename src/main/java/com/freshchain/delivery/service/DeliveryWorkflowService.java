package com.freshchain.delivery.service;

import com.freshchain.shared.web.DomainTypes;
import com.freshchain.bean.BorrowRequestBean;
import com.freshchain.bean.DeliveryBean;
import com.freshchain.bean.ReserveBean;
import com.freshchain.delivery.repository.DeliveryWorkflowRepository;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public final class DeliveryWorkflowService {
    private final DeliveryWorkflowRepository repository;

    public DeliveryWorkflowService(DeliveryWorkflowRepository repository) {
        this.repository = repository;
    }

    public boolean startDelivery(String type, String referenceId) {
        String fromLocation;
        String toLocation;
        String fruitId;
        String normalizedType = normalizeType(type);

        if ("Reservation".equalsIgnoreCase(normalizedType)) {
            fruitId = repository.getFruitIdByReservationId(referenceId);
            try {
                fromLocation = repository.getCentralWarehouseByFruitId(fruitId);
            } catch (Exception e) {
                return false;
            }
            toLocation = repository.getShopIdByReservationId(referenceId);
        } else if ("Borrow".equalsIgnoreCase(normalizedType)) {
            String[] shops = repository.getShopsByBorrowRequestId(referenceId);
            if (shops == null || shops.length < 2) {
                return false;
            }
            fromLocation = shops[0];
            toLocation = shops[1];
            fruitId = repository.getFruitIdByBorrowRequestId(referenceId);
        } else {
            return false;
        }

        if (fruitId == null || fromLocation == null || toLocation == null) {
            return false;
        }

        boolean success = repository.createDelivery(normalizedType, referenceId, fruitId, fromLocation, toLocation);
        if (!success) {
            return false;
        }
        return "Reservation".equalsIgnoreCase(normalizedType)
                ? repository.updateReservationStatus(referenceId, "Delivering")
                : repository.updateBorrowStatus(referenceId, "Delivering");
    }

    public boolean finishDelivery(String type, String referenceId) {
        boolean success;
        String normalizedType = normalizeType(type);
        if ("Reservation".equalsIgnoreCase(normalizedType)) {
            String fruitId = repository.getFruitIdByReservationId(referenceId);
            String fromWarehouse;
            try {
                fromWarehouse = repository.getCentralWarehouseByFruitId(fruitId);
            } catch (Exception e) {
                return false;
            }
            String toShop = repository.getShopIdByReservationId(referenceId);
            int quantity = repository.getQuantityByReservationId(referenceId);

            try {
                boolean decrease = repository.updateStockQuantity(DomainTypes.Location.WAREHOUSE, fromWarehouse, fruitId, -quantity);
                boolean increase = repository.updateStockQuantity(DomainTypes.Location.SHOP, toShop, fruitId, quantity);
                success = decrease && increase && repository.updateReservationStatus(referenceId, "Delivered");
            } catch (SQLException e) {
                return false;
            }
        } else if ("Borrow".equalsIgnoreCase(normalizedType)) {
            String[] shops = repository.getShopsByBorrowRequestId(referenceId);
            if (shops == null || shops.length < 2) {
                return false;
            }
            String fruitId = repository.getFruitIdByBorrowRequestId(referenceId);
            int quantity = repository.getQuantityByBorrowRequestId(referenceId);

            try {
                boolean decrease = repository.updateStockQuantity(DomainTypes.Location.SHOP, shops[0], fruitId, -quantity);
                boolean increase = repository.updateStockQuantity(DomainTypes.Location.SHOP, shops[1], fruitId, quantity);
                success = decrease && increase && repository.updateBorrowStatus(referenceId, "Delivered");
            } catch (SQLException e) {
                return false;
            }
        } else {
            return false;
        }

        if (success) {
            repository.markDeliveryAsDelivered(normalizedType, referenceId);
        }
        return success;
    }

    private String normalizeType(String type) {
        if (DomainTypes.Delivery.RESERVE.equalsIgnoreCase(type)) {
            return "Reservation";
        }
        if (DomainTypes.Delivery.BORROW.equalsIgnoreCase(type)) {
            return "Borrow";
        }
        return type;
    }

    public List<ReserveBean> getPendingReservations() {
        return repository.getAllPendingReservations();
    }

    public List<BorrowRequestBean> getApprovedBorrowRequests() {
        return repository.getAllApprovedBorrowRequests();
    }

    public boolean markDeliveryComplete(String type, String id) {
        if ("reservation".equalsIgnoreCase(type)) {
            return repository.markReservationDelivered(id);
        }
        if (DomainTypes.Delivery.BORROW.equalsIgnoreCase(type)) {
            return repository.markBorrowDelivered(id);
        }
        return false;
    }

    public List<ReserveBean> getReservationsByStatuses(List<String> statuses) {
        return repository.getReservationsByStatuses(statuses);
    }

    public List<BorrowRequestBean> getBorrowRequestsByStatuses(List<String> statuses) {
        return repository.getBorrowRequestsByStatuses(statuses);
    }

    public List<DeliveryBean> getAllDeliveries() {
        return repository.getAllDeliveries();
    }

    public String getReservationFruitId(String reservationId) {
        return repository.getFruitIdByReservationId(reservationId);
    }

    public String getReservationShopId(String reservationId) {
        return repository.getShopIdByReservationId(reservationId);
    }

    public String[] getBorrowShopIds(String requestId) {
        return repository.getShopsByBorrowRequestId(requestId);
    }

    public String getBorrowFruitId(String requestId) {
        return repository.getFruitIdByBorrowRequestId(requestId);
    }

    public String getCentralWarehouseByFruitId(String fruitId) {
        if (fruitId == null || fruitId.isBlank()) {
            return null;
        }
        try {
            return repository.getCentralWarehouseByFruitId(fruitId);
        } catch (IOException | SQLException ex) {
            return null;
        }
    }
}
