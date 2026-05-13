package com.freshchain.admin.repository;

import com.freshchain.admin.persistence.AdminWarehouseEntity;
import com.freshchain.auth.persistence.UserEntity;
import com.freshchain.bean.CityBean;
import com.freshchain.bean.CountryBean;
import com.freshchain.bean.ShopBean;
import com.freshchain.bean.UserBean;
import com.freshchain.bean.WarehouseBean;
import com.freshchain.reporting.persistence.CityLookupEntity;
import com.freshchain.reporting.persistence.CountryLookupEntity;
import com.freshchain.reporting.persistence.ShopLookupEntity;

final class AdminJpaMapper {
    private AdminJpaMapper() {
    }

    static CountryBean toCountryBean(CountryLookupEntity entity) {
        CountryBean bean = new CountryBean();
        bean.setCountryId(entity.getCountryId());
        bean.setCountryName(entity.getCountryName());
        return bean;
    }

    static CityBean toCityBean(CityLookupEntity entity) {
        CityBean bean = new CityBean();
        bean.setCityId(entity.getCityId());
        bean.setCityName(entity.getCityName());
        bean.setCountryId(entity.getCountryId());
        return bean;
    }

    static ShopBean toShopBean(ShopLookupEntity entity) {
        ShopBean bean = new ShopBean();
        bean.setShopId(entity.getShopId());
        bean.setShopName(entity.getShopName());
        bean.setCityId(entity.getCityId());
        return bean;
    }

    static WarehouseBean toWarehouseBean(AdminWarehouseEntity entity) {
        WarehouseBean bean = new WarehouseBean();
        bean.setWarehouseId(entity.getWarehouseId());
        bean.setWarehouseName(entity.getWarehouseName());
        bean.setCityId(entity.getCityId());
        bean.setCentral(entity.isCentral());
        return bean;
    }

    static UserBean toUserBean(UserEntity entity) {
        UserBean bean = new UserBean();
        bean.setUid(entity.getId() == null ? null : String.valueOf(entity.getId()));
        bean.setUsername(entity.getUsername());
        bean.setPassword(entity.getPassword());
        bean.setRole(entity.getRole());
        bean.setStore_id(entity.getStoreId());
        bean.setWarehouse_id(entity.getWarehouseId());
        return bean;
    }
}
