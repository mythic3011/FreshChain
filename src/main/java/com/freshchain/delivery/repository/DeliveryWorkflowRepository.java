package com.freshchain.delivery.repository;

import com.freshchain.bean.BorrowRequestBean;
import com.freshchain.bean.DeliveryBean;
import com.freshchain.bean.ReserveBean;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public interface DeliveryWorkflowRepository {
    boolean createDelivery(String type, String referenceId, String fruitId, String fromLocation, String toLocation);
    boolean markDeliveryAsDelivered(String type, String referenceId);
    String getFruitIdByReservationId(String reservationId);
    String getFruitIdByBorrowRequestId(String requestId);
    String getShopIdByReservationId(String reservationId);
    String[] getShopsByBorrowRequestId(String requestId);
    int getQuantityByReservationId(String reservationId);
    int getQuantityByBorrowRequestId(String requestId);
    String getCentralWarehouseByFruitId(String fruitId) throws SQLException, IOException;
    boolean updateReservationStatus(String reservationId, String status);
    boolean updateBorrowStatus(String requestId, String status);
    boolean updateStockQuantity(String locationType, String locationId, String fruitId, int delta) throws SQLException;
    boolean markReservationDelivered(String reservationId);
    boolean markBorrowDelivered(String requestId);
    List<ReserveBean> getAllPendingReservations();
    List<BorrowRequestBean> getAllApprovedBorrowRequests();
    List<ReserveBean> getReservationsByStatuses(List<String> statuses);
    List<BorrowRequestBean> getBorrowRequestsByStatuses(List<String> statuses);
    List<DeliveryBean> getAllDeliveries();
}
