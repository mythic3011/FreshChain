package com.freshchain.reporting.repository;

import com.freshchain.bean.DeliveryBean;
import com.freshchain.delivery.persistence.DeliveryEntity;
import com.freshchain.shared.persistence.AbstractJpaRepositorySupport;
import java.util.List;

public final class JpaConsumptionReportRepository extends AbstractJpaRepositorySupport implements ConsumptionReportRepository {

    @Override
    public List<DeliveryBean> queryDeliveries(String scopeType, String scopeValue) {
        return inReadOnly(em -> {
            String normalizedType = scopeType == null ? "" : scopeType.trim().toLowerCase();
            String normalizedValue = scopeValue == null ? "" : scopeValue.trim();
            if (normalizedType.isEmpty() || normalizedValue.isEmpty()) {
                return em.createQuery("select d from DeliveryEntity d", DeliveryEntity.class)
                        .getResultList()
                        .stream()
                        .map(JpaConsumptionReportRepository::toBean)
                        .toList();
            }
            if ("warehouse".equals(normalizedType)) {
                return em.createQuery(
                                "select d from DeliveryEntity d where d.fromLocation = :warehouseId or d.toLocation = :warehouseId",
                                DeliveryEntity.class)
                        .setParameter("warehouseId", normalizedValue)
                        .getResultList()
                        .stream()
                        .map(JpaConsumptionReportRepository::toBean)
                        .toList();
            }
            if ("shop".equals(normalizedType)) {
                return em.createQuery("select d from DeliveryEntity d where d.toLocation = :shopId", DeliveryEntity.class)
                        .setParameter("shopId", normalizedValue)
                        .getResultList()
                        .stream()
                        .map(JpaConsumptionReportRepository::toBean)
                        .toList();
            }
            if ("city".equals(normalizedType)) {
                return em.createQuery(
                                "select d from DeliveryEntity d join ShopLookupEntity s on s.shopId = d.toLocation where s.cityId = :cityId",
                                DeliveryEntity.class)
                        .setParameter("cityId", normalizedValue)
                        .getResultList()
                        .stream()
                        .map(JpaConsumptionReportRepository::toBean)
                        .toList();
            }
            if ("country".equals(normalizedType)) {
                return em.createQuery(
                                "select d from DeliveryEntity d join ShopLookupEntity s on s.shopId = d.toLocation join CityLookupEntity c on c.cityId = s.cityId where c.countryId = :countryId",
                                DeliveryEntity.class)
                        .setParameter("countryId", normalizedValue)
                        .getResultList()
                        .stream()
                        .map(JpaConsumptionReportRepository::toBean)
                        .toList();
            }
            return em.createQuery("select d from DeliveryEntity d", DeliveryEntity.class)
                    .getResultList()
                    .stream()
                    .map(JpaConsumptionReportRepository::toBean)
                    .toList();
        });
    }

    private static DeliveryBean toBean(DeliveryEntity entity) {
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
