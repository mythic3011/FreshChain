package com.freshchain.reporting.repository;

import com.freshchain.bean.ReserveBean;
import com.freshchain.requests.persistence.ReservationEntity;
import com.freshchain.shared.persistence.AbstractJpaRepositorySupport;
import java.util.List;
import java.util.Set;

public final class JpaReserveNeedsReportRepository extends AbstractJpaRepositorySupport implements ReserveNeedsReportRepository {

    @Override
    public List<ReserveBean> getAllReservations() {
        return inReadOnly(em -> em.createQuery("select r from ReservationEntity r", ReservationEntity.class)
                .getResultList()
                .stream()
                .map(JpaReserveNeedsReportRepository::toBean)
                .toList());
    }

    @Override
    public List<ReserveBean> getReservationsByShopId(String shopId) {
        return inReadOnly(em -> em.createQuery(
                        "select r from ReservationEntity r where r.shopId = :shopId", ReservationEntity.class)
                .setParameter("shopId", shopId)
                .getResultList()
                .stream()
                .map(JpaReserveNeedsReportRepository::toBean)
                .toList());
    }

    @Override
    public List<ReserveBean> getReservationsByCityId(String cityId) {
        return inReadOnly(em -> {
            List<String> shopIds = em.createQuery(
                            "select s.shopId from ShopLookupEntity s where s.cityId = :cityId", String.class)
                    .setParameter("cityId", cityId)
                    .getResultList();
            if (shopIds.isEmpty()) {
                return List.of();
            }
            return em.createQuery(
                            "select r from ReservationEntity r where r.shopId in :shopIds", ReservationEntity.class)
                    .setParameter("shopIds", shopIds)
                    .getResultList()
                    .stream()
                    .map(JpaReserveNeedsReportRepository::toBean)
                    .toList();
        });
    }

    @Override
    public List<ReserveBean> getReservationsByCountryId(String countryId) {
        return inReadOnly(em -> {
            Set<String> cityIds = Set.copyOf(em.createQuery(
                            "select c.cityId from CityLookupEntity c where c.countryId = :countryId", String.class)
                    .setParameter("countryId", countryId)
                    .getResultList());
            if (cityIds.isEmpty()) {
                return List.of();
            }
            List<String> shopIds = em.createQuery(
                            "select s.shopId from ShopLookupEntity s where s.cityId in :cityIds", String.class)
                    .setParameter("cityIds", cityIds)
                    .getResultList();
            if (shopIds.isEmpty()) {
                return List.of();
            }
            return em.createQuery(
                            "select r from ReservationEntity r where r.shopId in :shopIds", ReservationEntity.class)
                    .setParameter("shopIds", shopIds)
                    .getResultList()
                    .stream()
                    .map(JpaReserveNeedsReportRepository::toBean)
                    .toList();
        });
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
}
