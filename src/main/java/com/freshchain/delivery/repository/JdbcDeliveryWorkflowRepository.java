package com.freshchain.delivery.repository;

import com.freshchain.bean.BorrowRequestBean;
import com.freshchain.bean.ReserveBean;
import com.freshchain.db.DeliveryDB;
import com.freshchain.db.StockDB;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public final class JdbcDeliveryWorkflowRepository implements DeliveryWorkflowRepository {
    private final DeliveryDB deliveryDb;
    private final StockDB stockDb;

    public JdbcDeliveryWorkflowRepository(DeliveryDB deliveryDb, StockDB stockDb) {
        this.deliveryDb = deliveryDb;
        this.stockDb = stockDb;
    }

    @Override
    public boolean createDelivery(String type, String referenceId, String fruitId, String fromLocation, String toLocation) {
        return deliveryDb.createDelivery(type, referenceId, fruitId, fromLocation, toLocation);
    }

    @Override
    public boolean markDeliveryAsDelivered(String type, String referenceId) {
        return deliveryDb.markDeliveryAsDelivered(type, referenceId);
    }

    @Override
    public String getFruitIdByReservationId(String reservationId) {
        return stockDb.getFruitIdByReservationId(reservationId);
    }

    @Override
    public String getFruitIdByBorrowRequestId(String requestId) {
        return stockDb.getFruitIdByBorrowRequestId(requestId);
    }

    @Override
    public String getShopIdByReservationId(String reservationId) {
        return stockDb.getShopIdByReservationId(reservationId);
    }

    @Override
    public String[] getShopsByBorrowRequestId(String requestId) {
        return stockDb.getShopsByBorrowRequestId(requestId);
    }

    @Override
    public int getQuantityByReservationId(String reservationId) {
        return stockDb.getQuantityByReservationId(reservationId);
    }

    @Override
    public int getQuantityByBorrowRequestId(String requestId) {
        return stockDb.getQuantityByBorrowRequestId(requestId);
    }

    @Override
    public String getCentralWarehouseByFruitId(String fruitId) throws SQLException, IOException {
        return stockDb.getCentralWarehouseByFruitId(fruitId);
    }

    @Override
    public boolean updateReservationStatus(String reservationId, String status) {
        return stockDb.updateReservationStatus(reservationId, status);
    }

    @Override
    public boolean updateBorrowStatus(String requestId, String status) {
        return stockDb.updateBorrowStatus(requestId, status);
    }

    @Override
    public boolean updateStockQuantity(String locationType, String locationId, String fruitId, int delta) throws SQLException {
        return stockDb.updateStockQuantity(locationType, locationId, fruitId, delta);
    }

    @Override
    public boolean markReservationDelivered(String reservationId) {
        return stockDb.markReservationDelivered(reservationId);
    }

    @Override
    public boolean markBorrowDelivered(String requestId) {
        return stockDb.markBorrowDelivered(requestId);
    }

    @Override
    public List<ReserveBean> getAllPendingReservations() {
        return new ArrayList<>(stockDb.getAllPendingReservations());
    }

    @Override
    public List<BorrowRequestBean> getAllApprovedBorrowRequests() {
        return new ArrayList<>(stockDb.getAllApprovedBorrowRequests());
    }
}
