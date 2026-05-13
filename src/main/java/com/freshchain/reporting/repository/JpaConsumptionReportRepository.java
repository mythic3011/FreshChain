package com.freshchain.reporting.repository;

import com.freshchain.bean.CityBean;
import com.freshchain.bean.CountryBean;
import com.freshchain.bean.DeliveryBean;
import com.freshchain.bean.ShopBean;
import com.freshchain.delivery.persistence.DeliveryEntity;
import com.freshchain.reporting.persistence.CityLookupEntity;
import com.freshchain.reporting.persistence.CountryLookupEntity;
import com.freshchain.reporting.persistence.ShopLookupEntity;
import com.freshchain.shared.persistence.AbstractJpaRepositorySupport;
import java.util.List;
import java.util.Optional;

public final class JpaConsumptionReportRepository extends AbstractJpaRepositorySupport implements ConsumptionReportRepository {

    @Override
    public List<DeliveryBean> getAllDeliveries() {
        return inReadOnly(em -> em.createQuery("select d from DeliveryEntity d", DeliveryEntity.class)
                .getResultList()
                .stream()
                .map(JpaConsumptionReportRepository::toBean)
                .toList());
    }

    @Override
    public Optional<ShopBean> getShopById(String shopId) {
        return inReadOnly(em -> Optional.ofNullable(em.find(ShopLookupEntity.class, shopId)).map(JpaConsumptionReportRepository::toShopBean));
    }

    @Override
    public Optional<CityBean> getCityById(String cityId) {
        return inReadOnly(em -> Optional.ofNullable(em.find(CityLookupEntity.class, cityId)).map(JpaConsumptionReportRepository::toCityBean));
    }

    @Override
    public Optional<CountryBean> getCountryById(String countryId) {
        return inReadOnly(em -> Optional.ofNullable(em.find(CountryLookupEntity.class, countryId)).map(JpaConsumptionReportRepository::toCountryBean));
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

    private static ShopBean toShopBean(ShopLookupEntity entity) {
        ShopBean bean = new ShopBean();
        bean.setShopId(entity.getShopId());
        bean.setShopName(entity.getShopName());
        bean.setCityId(entity.getCityId());
        return bean;
    }

    private static CityBean toCityBean(CityLookupEntity entity) {
        CityBean bean = new CityBean();
        bean.setCityId(entity.getCityId());
        bean.setCityName(entity.getCityName());
        bean.setCountryId(entity.getCountryId());
        return bean;
    }

    private static CountryBean toCountryBean(CountryLookupEntity entity) {
        CountryBean bean = new CountryBean();
        bean.setCountryId(entity.getCountryId());
        bean.setCountryName(entity.getCountryName());
        return bean;
    }
}
