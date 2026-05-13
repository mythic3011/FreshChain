package com.freshchain.admin.repository;

import com.freshchain.admin.persistence.AdminWarehouseEntity;
import com.freshchain.auth.persistence.UserEntity;
import com.freshchain.bean.UserBean;
import com.freshchain.reporting.persistence.CityLookupEntity;
import com.freshchain.reporting.persistence.CountryLookupEntity;
import com.freshchain.reporting.persistence.ShopLookupEntity;
import com.freshchain.security.PasswordHasher;
import com.freshchain.shared.persistence.AbstractJpaRepositorySupport;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public final class JpaAdminUserRepository extends AbstractJpaRepositorySupport implements AdminUserRepository {
    @Override
    public List<UserBean> getAllUsers() {
        return inReadOnly(em -> em.createQuery("select u from UserEntity u", UserEntity.class)
                .getResultList()
                .stream()
                .map(AdminJpaMapper::toUserBean)
                .toList());
    }

    @Override
    public List<UserBean> getAllUsersWithDetails() {
        return inReadOnly(em -> {
            List<UserEntity> users = em.createQuery("select u from UserEntity u", UserEntity.class).getResultList();
            var shops = em.createQuery("select s from ShopLookupEntity s", ShopLookupEntity.class).getResultList().stream()
                    .collect(Collectors.toMap(ShopLookupEntity::getShopId, s -> s));
            var warehouses = em.createQuery("select w from AdminWarehouseEntity w", AdminWarehouseEntity.class).getResultList().stream()
                    .collect(Collectors.toMap(AdminWarehouseEntity::getWarehouseId, w -> w));
            var cities = em.createQuery("select c from CityLookupEntity c", CityLookupEntity.class).getResultList().stream()
                    .collect(Collectors.toMap(CityLookupEntity::getCityId, c -> c));
            var countries = em.createQuery("select c from CountryLookupEntity c", CountryLookupEntity.class).getResultList().stream()
                    .collect(Collectors.toMap(CountryLookupEntity::getCountryId, c -> c));

            return users.stream().map(user -> {
                UserBean bean = AdminJpaMapper.toUserBean(user);
                ShopLookupEntity shop = user.getStoreId() == null ? null : shops.get(user.getStoreId());
                AdminWarehouseEntity warehouse = user.getWarehouseId() == null ? null : warehouses.get(user.getWarehouseId());
                bean.setShopName(shop == null ? null : shop.getShopName());
                bean.setWarehouseName(warehouse == null ? null : warehouse.getWarehouseName());

                CityLookupEntity city = null;
                if (shop != null) {
                    city = cities.get(shop.getCityId());
                } else if (warehouse != null) {
                    city = cities.get(warehouse.getCityId());
                }
                bean.setCityName(city == null ? null : city.getCityName());
                CountryLookupEntity country = city == null ? null : countries.get(city.getCountryId());
                bean.setCountryName(country == null ? null : country.getCountryName());
                return bean;
            }).toList();
        });
    }

    @Override
    public Optional<UserBean> findByUsername(String username) {
        return inReadOnly(em -> em.createQuery(
                        "select u from UserEntity u where u.username = :username", UserEntity.class)
                .setParameter("username", username)
                .setMaxResults(1)
                .getResultList()
                .stream()
                .findFirst()
                .map(AdminJpaMapper::toUserBean));
    }

    @Override
    public boolean addUser(UserBean user) {
        try {
            return inTx(em -> {
                UserEntity entity = new UserEntity();
                entity.setUsername(user.getUsername());
                entity.setPassword(PasswordHasher.hash(user.getPassword()));
                entity.setRole(user.getRole());
                entity.setStoreId(user.getStore_id());
                entity.setWarehouseId(user.getWarehouse_id());
                em.persist(entity);
                return true;
            });
        } catch (RuntimeException ex) {
            return false;
        }
    }

    @Override
    public boolean updateUser(UserBean user) {
        try {
            return inTx(em -> {
                List<UserEntity> found = em.createQuery(
                                "select u from UserEntity u where u.username = :username", UserEntity.class)
                        .setParameter("username", user.getUsername())
                        .setMaxResults(1)
                        .getResultList();
                if (found.isEmpty()) {
                    return false;
                }
                UserEntity entity = found.get(0);
                entity.setPassword(PasswordHasher.hash(user.getPassword()));
                entity.setRole(user.getRole());
                entity.setStoreId(user.getStore_id());
                entity.setWarehouseId(user.getWarehouse_id());
                return true;
            });
        } catch (RuntimeException ex) {
            return false;
        }
    }

    @Override
    public boolean deleteUser(String id) {
        try {
            return inTx(em -> {
                UserEntity entity = em.find(UserEntity.class, Integer.valueOf(id));
                if (entity == null) {
                    return false;
                }
                em.remove(entity);
                return true;
            });
        } catch (RuntimeException ex) {
            return false;
        }
    }
}
