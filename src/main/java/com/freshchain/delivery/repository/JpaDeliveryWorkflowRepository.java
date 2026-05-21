package com.freshchain.delivery.repository;

import com.freshchain.bean.BorrowRequestBean;
import com.freshchain.bean.DeliveryBean;
import com.freshchain.bean.ReserveBean;
import com.freshchain.delivery.persistence.CityEntity;
import com.freshchain.delivery.persistence.DeliveryEntity;
import com.freshchain.delivery.persistence.FruitEntity;
import com.freshchain.delivery.persistence.WarehouseEntity;
import com.freshchain.inventory.persistence.StockEntity;
import com.freshchain.requests.persistence.BorrowRequestEntity;
import com.freshchain.requests.persistence.ReservationEntity;
import com.freshchain.shared.persistence.AbstractJpaRepositorySupport;
import java.io.IOException;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;

public final class JpaDeliveryWorkflowRepository extends AbstractJpaRepositorySupport implements DeliveryWorkflowRepository {

    @Override
    public boolean createDelivery(String type, String referenceId, String fruitId, String fromLocation, String toLocation) {
        try {
            return inTx(em -> {
                DeliveryEntity delivery = new DeliveryEntity();
                delivery.setDeliveryId("D" + (System.currentTimeMillis() % 99999));
                delivery.setType(type);
                delivery.setReferenceId(referenceId);
                delivery.setFruitId(fruitId);
                delivery.setFromLocation(fromLocation);
                delivery.setToLocation(toLocation);
                delivery.setDeliveredAt(new Timestamp(System.currentTimeMillis()));
                em.persist(delivery);
                return true;
            });
        } catch (RuntimeException ex) {
            return false;
        }
    }

    @Override
    public boolean markDeliveryAsDelivered(String type, String referenceId) {
        try {
            return inTx(em -> {
                List<DeliveryEntity> deliveries = em.createQuery(
                                "select d from DeliveryEntity d where d.type = :type and d.referenceId = :referenceId",
                                DeliveryEntity.class)
                        .setParameter("type", type)
                        .setParameter("referenceId", referenceId)
                        .getResultList();
                if (deliveries.isEmpty()) {
                    return false;
                }
                Timestamp now = new Timestamp(System.currentTimeMillis());
                deliveries.forEach(d -> d.setDeliveredTime(now));
                return true;
            });
        } catch (RuntimeException ex) {
            return false;
        }
    }

    @Override
    public String getFruitIdByReservationId(String reservationId) {
        return inReadOnly(em -> {
            ReservationEntity reservation = em.find(ReservationEntity.class, reservationId);
            return reservation == null ? null : reservation.getFruitId();
        });
    }

    @Override
    public String getFruitIdByBorrowRequestId(String requestId) {
        return inReadOnly(em -> {
            BorrowRequestEntity request = em.find(BorrowRequestEntity.class, requestId);
            return request == null ? null : request.getFruitId();
        });
    }

    @Override
    public String getShopIdByReservationId(String reservationId) {
        return inReadOnly(em -> {
            ReservationEntity reservation = em.find(ReservationEntity.class, reservationId);
            return reservation == null ? null : reservation.getShopId();
        });
    }

    @Override
    public String[] getShopsByBorrowRequestId(String requestId) {
        return inReadOnly(em -> {
            BorrowRequestEntity request = em.find(BorrowRequestEntity.class, requestId);
            if (request == null) {
                return null;
            }
            return new String[]{request.getFromShopId(), request.getToShopId()};
        });
    }

    @Override
    public int getQuantityByReservationId(String reservationId) {
        return inReadOnly(em -> {
            ReservationEntity reservation = em.find(ReservationEntity.class, reservationId);
            return reservation == null ? 0 : reservation.getQuantity();
        });
    }

    @Override
    public int getQuantityByBorrowRequestId(String requestId) {
        return inReadOnly(em -> {
            BorrowRequestEntity request = em.find(BorrowRequestEntity.class, requestId);
            return request == null ? 0 : request.getQuantity();
        });
    }

    @Override
    public String getCentralWarehouseByFruitId(String fruitId) throws SQLException, IOException {
        return inReadOnly(em -> {
            FruitEntity fruit = em.find(FruitEntity.class, fruitId);
            if (fruit == null || fruit.getSourceCityId() == null) {
                return null;
            }

            CityEntity sourceCity = em.find(CityEntity.class, fruit.getSourceCityId());
            if (sourceCity == null) {
                return null;
            }

            List<WarehouseEntity> warehouses = em.createQuery(
                            "select w from WarehouseEntity w where w.central = true and w.cityId in (" +
                                    "select c.cityId from CityEntity c where c.countryId = :countryId)", WarehouseEntity.class)
                    .setParameter("countryId", sourceCity.getCountryId())
                    .setMaxResults(1)
                    .getResultList();

            if (warehouses.isEmpty()) {
                return null;
            }
            return warehouses.get(0).getWarehouseId();
        });
    }

    @Override
    public boolean updateReservationStatus(String reservationId, String status) {
        try {
            return inTx(em -> {
                ReservationEntity reservation = em.find(ReservationEntity.class, reservationId);
                if (reservation == null) {
                    return false;
                }
                reservation.setStatus(status);
                return true;
            });
        } catch (RuntimeException ex) {
            return false;
        }
    }

    @Override
    public boolean updateBorrowStatus(String requestId, String status) {
        try {
            return inTx(em -> {
                BorrowRequestEntity request = em.find(BorrowRequestEntity.class, requestId);
                if (request == null) {
                    return false;
                }
                request.setStatus(status);
                return true;
            });
        } catch (RuntimeException ex) {
            return false;
        }
    }

    @Override
    public boolean updateStockQuantity(String locationType, String locationId, String fruitId, int delta) throws SQLException {
        try {
            return inTx(em -> {
                List<StockEntity> stocks = em.createQuery(
                                "select s from StockEntity s where s.locationType = :locationType and s.locationId = :locationId and s.fruitId = :fruitId",
                                StockEntity.class)
                        .setParameter("locationType", locationType)
                        .setParameter("locationId", locationId)
                        .setParameter("fruitId", fruitId)
                        .setMaxResults(1)
                        .getResultList();
                if (stocks.isEmpty()) {
                    return false;
                }
                StockEntity stock = stocks.get(0);
                int newQty = stock.getQuantity() + delta;
                if (newQty < 0) {
                    return false;
                }
                stock.setQuantity(newQty);
                return true;
            });
        } catch (RuntimeException ex) {
            return false;
        }
    }

    @Override
    public boolean markReservationDelivered(String reservationId) {
        return updateReservationStatus(reservationId, "Delivered");
    }

    @Override
    public boolean markBorrowDelivered(String requestId) {
        return updateBorrowStatus(requestId, "Delivered");
    }

    @Override
    public List<ReserveBean> getAllPendingReservations() {
        return inReadOnly(em -> em.createQuery(
                        "select r from ReservationEntity r where r.status = 'Pending'",
                        ReservationEntity.class)
                .getResultList()
                .stream()
                .map(JpaDeliveryWorkflowRepository::toReserveBean)
                .toList());
    }

    @Override
    public List<BorrowRequestBean> getAllApprovedBorrowRequests() {
        return inReadOnly(em -> em.createQuery(
                        "select b from BorrowRequestEntity b where b.status = 'Approved'",
                        BorrowRequestEntity.class)
                .getResultList()
                .stream()
                .map(JpaDeliveryWorkflowRepository::toBorrowBean)
                .toList());
    }

    @Override
    public List<ReserveBean> getReservationsByStatuses(List<String> statuses) {
        if (statuses == null || statuses.isEmpty()) {
            return List.of();
        }
        return inReadOnly(em -> em.createQuery(
                        "select r from ReservationEntity r where r.status in :statuses order by r.reserveDate desc",
                        ReservationEntity.class)
                .setParameter("statuses", statuses)
                .getResultList()
                .stream()
                .map(JpaDeliveryWorkflowRepository::toReserveBean)
                .toList());
    }

    @Override
    public List<BorrowRequestBean> getBorrowRequestsByStatuses(List<String> statuses) {
        if (statuses == null || statuses.isEmpty()) {
            return List.of();
        }
        return inReadOnly(em -> em.createQuery(
                        "select b from BorrowRequestEntity b where b.status in :statuses order by b.createdAt desc",
                        BorrowRequestEntity.class)
                .setParameter("statuses", statuses)
                .getResultList()
                .stream()
                .map(JpaDeliveryWorkflowRepository::toBorrowBean)
                .toList());
    }

    @Override
    public List<DeliveryBean> getAllDeliveries() {
        return inReadOnly(em -> em.createQuery(
                        "select d from DeliveryEntity d order by d.deliveredAt desc",
                        DeliveryEntity.class)
                .getResultList()
                .stream()
                .map(JpaDeliveryWorkflowRepository::toDeliveryBean)
                .toList());
    }

    private static ReserveBean toReserveBean(ReservationEntity entity) {
        ReserveBean bean = new ReserveBean();
        bean.setReservationId(entity.getReservationId());
        bean.setFruitId(entity.getFruitId());
        bean.setShopId(entity.getShopId());
        bean.setQuantity(String.valueOf(entity.getQuantity()));
        bean.setReserveDate(entity.getReserveDate());
        bean.setStatus(entity.getStatus());
        return bean;
    }

    private static BorrowRequestBean toBorrowBean(BorrowRequestEntity entity) {
        BorrowRequestBean bean = new BorrowRequestBean();
        bean.setRequestId(entity.getRequestId());
        bean.setFromShopId(entity.getFromShopId());
        bean.setToShopId(entity.getToShopId());
        bean.setFruitId(entity.getFruitId());
        bean.setQuantity(entity.getQuantity());
        bean.setStatus(entity.getStatus());
        bean.setCreatedAt(entity.getCreatedAt());
        return bean;
    }

    private static DeliveryBean toDeliveryBean(DeliveryEntity entity) {
        DeliveryBean bean = new DeliveryBean();
        bean.setDeliveryId(entity.getDeliveryId());
        bean.setType(entity.getType());
        bean.setReferenceId(entity.getReferenceId());
        bean.setFruitId(entity.getFruitId());
        bean.setFromLocation(entity.getFromLocation());
        bean.setToLocation(entity.getToLocation());
        bean.setDeliveredAt(entity.getDeliveredAt());
        bean.setDeliveredTime(entity.getDeliveredTime());
        return bean;
    }
}
