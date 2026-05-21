package com.freshchain.requests.repository;

import com.freshchain.bean.ReserveBean;
import com.freshchain.requests.persistence.ReservationEntity;
import com.freshchain.shared.persistence.AbstractJpaRepositorySupport;
import java.util.List;

public final class JpaReservationRepository extends AbstractJpaRepositorySupport implements ReservationRepository {

    @Override
    public boolean create(ReserveBean reservation) {
        return addReservation(reservation);
    }

    @Override
    public boolean edit(ReserveBean reservation) {
        if (reservation == null || reservation.getReservationId() == null) {
            return false;
        }
        try {
            return inTx(em -> {
                ReservationEntity entity = em.find(ReservationEntity.class, reservation.getReservationId());
                if (entity == null) {
                    return false;
                }
                entity.setFruitId(reservation.getFruitId());
                entity.setShopId(reservation.getShopId());
                entity.setQuantity(parseQuantity(reservation.getQuantity()));
                entity.setReserveDate(reservation.getReserveDate());
                entity.setStatus(reservation.getStatus());
                return true;
            });
        } catch (RuntimeException ex) {
            return false;
        }
    }

    @Override
    public List<ReserveBean> list(String shopId) {
        return getReservationsByShopId(shopId);
    }

    @Override
    public boolean cancel(String reservationId, String shopId) {
        return cancelReservation(reservationId, shopId);
    }

    @Override
    public void createReserveTable() {
        // Managed via schema migrations/DDL outside ORM runtime.
    }

    @Override
    public boolean addReservation(ReserveBean reserveBean) {
        try {
            return inTx(em -> {
                em.persist(toEntity(reserveBean));
                return true;
            });
        } catch (RuntimeException ex) {
            return false;
        }
    }

    @Override
    public boolean cancelReservation(String reservationId, String shopId) {
        try {
            return inTx(em -> {
                ReservationEntity entity = em.find(ReservationEntity.class, reservationId);
                if (entity == null || !shopId.equals(entity.getShopId())) {
                    return false;
                }
                entity.setStatus("Cancelled");
                return true;
            });
        } catch (RuntimeException ex) {
            return false;
        }
    }

    @Override
    public List<ReserveBean> getReservationsByShopId(String shopId) {
        return inReadOnly(em -> em.createQuery(
                        "select r from ReservationEntity r where r.shopId = :shopId order by r.reserveDate desc",
                        ReservationEntity.class)
                .setParameter("shopId", shopId)
                .getResultList()
                .stream()
                .map(JpaReservationRepository::toBean)
                .toList());
    }

    @Override
    public List<ReserveBean> getAllReservations() {
        return inReadOnly(em -> em.createQuery(
                        "select r from ReservationEntity r order by r.reserveDate desc",
                        ReservationEntity.class)
                .getResultList()
                .stream()
                .map(JpaReservationRepository::toBean)
                .toList());
    }

    private static ReserveBean toBean(ReservationEntity entity) {
        ReserveBean bean = new ReserveBean();
        bean.setReservationId(entity.getReservationId());
        bean.setFruitId(entity.getFruitId());
        bean.setShopId(entity.getShopId());
        bean.setQuantity(String.valueOf(entity.getQuantity()));
        bean.setReserveDate(entity.getReserveDate());
        bean.setStatus(entity.getStatus());
        return bean;
    }

    private static ReservationEntity toEntity(ReserveBean bean) {
        ReservationEntity entity = new ReservationEntity();
        entity.setReservationId(bean.getReservationId());
        entity.setFruitId(bean.getFruitId());
        entity.setShopId(bean.getShopId());
        entity.setQuantity(parseQuantity(bean.getQuantity()));
        entity.setReserveDate(bean.getReserveDate());
        entity.setStatus(bean.getStatus());
        return entity;
    }

    private static int parseQuantity(String quantity) {
        if (quantity == null || quantity.isBlank()) {
            return 0;
        }
        return Integer.parseInt(quantity);
    }
}
