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
    public List<ReserveBean> getReservationsByCity(String cityName) {
        return inReadOnly(em -> {
            List<String> cityIds = em.createQuery(
                            "select c.cityId from CityLookupEntity c where c.cityName = :cityName", String.class)
                    .setParameter("cityName", cityName)
                    .getResultList();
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

    @Override
    public List<ReserveBean> getReservationsByCountry(String countryName) {
        return inReadOnly(em -> {
            List<String> countryIds = em.createQuery(
                            "select c.countryId from CountryLookupEntity c where c.countryName = :countryName", String.class)
                    .setParameter("countryName", countryName)
                    .getResultList();
            if (countryIds.isEmpty()) {
                return List.of();
            }
            Set<String> cityIds = Set.copyOf(em.createQuery(
                            "select c.cityId from CityLookupEntity c where c.countryId in :countryIds", String.class)
                    .setParameter("countryIds", countryIds)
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
