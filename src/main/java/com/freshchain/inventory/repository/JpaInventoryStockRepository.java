package com.freshchain.inventory.repository;

import com.freshchain.bean.CountryFruitNeedBean;
import com.freshchain.bean.CountryFruitStockBean;
import com.freshchain.bean.StockBean;
import com.freshchain.admin.persistence.AdminWarehouseEntity;
import com.freshchain.inventory.persistence.ShopEntity;
import com.freshchain.inventory.persistence.StockEntity;
import com.freshchain.inventory.persistence.FruitCatalogEntity;
import com.freshchain.reporting.persistence.CityLookupEntity;
import com.freshchain.reporting.persistence.CountryLookupEntity;
import com.freshchain.requests.persistence.BorrowRequestEntity;
import com.freshchain.requests.persistence.ReservationEntity;
import com.freshchain.shared.persistence.AbstractJpaRepositorySupport;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public final class JpaInventoryStockRepository extends AbstractJpaRepositorySupport implements InventoryStockRepository {

    @Override
    public boolean create(StockBean stock) {
        return addStock(stock);
    }

    @Override
    public boolean edit(StockBean stock) {
        return updateStock(stock);
    }

    @Override
    public List<StockBean> list(String locationId) {
        return getStocksByLocation(locationId);
    }

    @Override
    public List<StockBean> getStocksByLocation(String locationId) {
        if ("all".equals(locationId)) {
            return inReadOnly(em -> em.createQuery("select s from StockEntity s", StockEntity.class)
                    .getResultList()
                    .stream()
                    .map(JpaInventoryStockRepository::toBean)
                    .toList());
        }
        return inReadOnly(em -> em.createQuery("select s from StockEntity s where s.locationId = :locationId", StockEntity.class)
                .setParameter("locationId", locationId)
                .getResultList()
                .stream()
                .map(JpaInventoryStockRepository::toBean)
                .toList());
    }

    @Override
    public Optional<StockBean> getStockById(String stockId) {
        return inReadOnly(em -> Optional.ofNullable(em.find(StockEntity.class, stockId)).map(JpaInventoryStockRepository::toBean));
    }

    @Override
    public boolean addStock(StockBean stock) {
        try {
            return inTx(em -> {
                em.persist(toEntity(stock));
                return true;
            });
        } catch (RuntimeException ex) {
            return false;
        }
    }

    @Override
    public boolean updateStock(StockBean stock) {
        try {
            return inTx(em -> {
                StockEntity existing = em.find(StockEntity.class, stock.getStockId());
                if (existing == null) {
                    return false;
                }
                existing.setLocationType(stock.getLocationType());
                existing.setLocationId(stock.getLocationId());
                existing.setFruitId(stock.getFruitId());
                existing.setQuantity(stock.getQuantity());
                return true;
            });
        } catch (RuntimeException ex) {
            return false;
        }
    }

    @Override
    public boolean deleteStock(String stockId) {
        try {
            return inTx(em -> {
                StockEntity existing = em.find(StockEntity.class, stockId);
                if (existing == null) {
                    return false;
                }
                em.remove(existing);
                return true;
            });
        } catch (RuntimeException ex) {
            return false;
        }
    }

    @Override
    public List<StockBean> getStocksFromOtherShopsInCity(String cityId, String excludeShopId) {
        return inReadOnly(em -> em.createQuery(
                        "select s from StockEntity s where s.locationType = 'Shop' and s.locationId <> :excludeShopId and s.locationId in (" +
                                "select sh.shopId from ShopEntity sh where sh.cityId = :cityId)", StockEntity.class)
                .setParameter("excludeShopId", excludeShopId)
                .setParameter("cityId", cityId)
                .getResultList()
                .stream()
                .map(JpaInventoryStockRepository::toBean)
                .toList());
    }

    @Override
    public String getCityIdByShopId(String shopId) {
        return inReadOnly(em -> {
            ShopEntity shop = em.find(ShopEntity.class, shopId);
            return shop == null ? null : shop.getCityId();
        });
    }

    @Override
    public List<CountryFruitNeedBean> getTotalNeedsByCountry() {
        return inReadOnly(em -> {
            Map<String, CountryLookupEntity> countryById = em.createQuery("select c from CountryLookupEntity c", CountryLookupEntity.class)
                    .getResultList()
                    .stream()
                    .collect(Collectors.toMap(CountryLookupEntity::getCountryId, c -> c));
            Map<String, CityLookupEntity> cityById = em.createQuery("select c from CityLookupEntity c", CityLookupEntity.class)
                    .getResultList()
                    .stream()
                    .collect(Collectors.toMap(CityLookupEntity::getCityId, c -> c));
            Map<String, ShopEntity> shopById = em.createQuery("select s from ShopEntity s", ShopEntity.class)
                    .getResultList()
                    .stream()
                    .collect(Collectors.toMap(ShopEntity::getShopId, s -> s));
            Map<String, FruitCatalogEntity> fruitById = em.createQuery("select f from FruitCatalogEntity f", FruitCatalogEntity.class)
                    .getResultList()
                    .stream()
                    .collect(Collectors.toMap(FruitCatalogEntity::getFruitId, f -> f));

            Map<String, Integer> aggregate = new java.util.HashMap<>();

            List<ReservationEntity> pendingReservations = em.createQuery(
                            "select r from ReservationEntity r where r.status = 'Pending'",
                            ReservationEntity.class)
                    .getResultList();
            for (ReservationEntity reservation : pendingReservations) {
                ShopEntity shop = shopById.get(reservation.getShopId());
                if (shop == null) {
                    continue;
                }
                CityLookupEntity city = cityById.get(shop.getCityId());
                if (city == null) {
                    continue;
                }
                String key = city.getCountryId() + "|" + reservation.getFruitId();
                aggregate.put(key, aggregate.getOrDefault(key, 0) + reservation.getQuantity());
            }

            List<BorrowRequestEntity> pendingBorrowRequests = em.createQuery(
                            "select b from BorrowRequestEntity b where b.status = 'Pending'",
                            BorrowRequestEntity.class)
                    .getResultList();
            for (BorrowRequestEntity request : pendingBorrowRequests) {
                ShopEntity destinationShop = shopById.get(request.getToShopId());
                if (destinationShop == null) {
                    continue;
                }
                CityLookupEntity city = cityById.get(destinationShop.getCityId());
                if (city == null) {
                    continue;
                }
                String key = city.getCountryId() + "|" + request.getFruitId();
                aggregate.put(key, aggregate.getOrDefault(key, 0) + request.getQuantity());
            }

            List<CountryFruitNeedBean> result = new ArrayList<>();
            for (Map.Entry<String, Integer> entry : aggregate.entrySet()) {
                String[] parts = entry.getKey().split("\\|");
                String countryId = parts[0];
                String fruitId = parts[1];
                CountryFruitNeedBean bean = new CountryFruitNeedBean();
                bean.setCountryId(countryId);
                CountryLookupEntity country = countryById.get(countryId);
                bean.setCountryName(country == null ? null : country.getCountryName());
                bean.setFruitId(fruitId);
                FruitCatalogEntity fruit = fruitById.get(fruitId);
                bean.setFruitName(fruit == null ? null : fruit.getFruitName());
                bean.setQuantity(entry.getValue());
                result.add(bean);
            }
            return result;
        });
    }

    @Override
    public List<CountryFruitStockBean> getTotalStockByCountry() {
        return inReadOnly(em -> {
            Map<String, CountryLookupEntity> countryById = em.createQuery("select c from CountryLookupEntity c", CountryLookupEntity.class)
                    .getResultList()
                    .stream()
                    .collect(Collectors.toMap(CountryLookupEntity::getCountryId, c -> c));
            Map<String, CityLookupEntity> cityById = em.createQuery("select c from CityLookupEntity c", CityLookupEntity.class)
                    .getResultList()
                    .stream()
                    .collect(Collectors.toMap(CityLookupEntity::getCityId, c -> c));
            Map<String, ShopEntity> shopById = em.createQuery("select s from ShopEntity s", ShopEntity.class)
                    .getResultList()
                    .stream()
                    .collect(Collectors.toMap(ShopEntity::getShopId, s -> s));
            Map<String, AdminWarehouseEntity> warehouseById = em.createQuery("select w from AdminWarehouseEntity w", AdminWarehouseEntity.class)
                    .getResultList()
                    .stream()
                    .collect(Collectors.toMap(AdminWarehouseEntity::getWarehouseId, w -> w));
            Map<String, FruitCatalogEntity> fruitById = em.createQuery("select f from FruitCatalogEntity f", FruitCatalogEntity.class)
                    .getResultList()
                    .stream()
                    .collect(Collectors.toMap(FruitCatalogEntity::getFruitId, f -> f));

            Map<String, Integer> aggregate = new java.util.HashMap<>();
            List<StockEntity> stocks = em.createQuery("select s from StockEntity s", StockEntity.class).getResultList();
            for (StockEntity stock : stocks) {
                String cityId = null;
                if ("Shop".equalsIgnoreCase(stock.getLocationType())) {
                    ShopEntity shop = shopById.get(stock.getLocationId());
                    cityId = shop == null ? null : shop.getCityId();
                } else if ("Warehouse".equalsIgnoreCase(stock.getLocationType())) {
                    AdminWarehouseEntity warehouse = warehouseById.get(stock.getLocationId());
                    cityId = warehouse == null ? null : warehouse.getCityId();
                }
                if (cityId == null) {
                    continue;
                }
                CityLookupEntity city = cityById.get(cityId);
                if (city == null) {
                    continue;
                }
                String key = city.getCountryId() + "|" + stock.getFruitId();
                aggregate.put(key, aggregate.getOrDefault(key, 0) + stock.getQuantity());
            }

            List<CountryFruitStockBean> result = new ArrayList<>();
            for (Map.Entry<String, Integer> entry : aggregate.entrySet()) {
                String[] parts = entry.getKey().split("\\|");
                String countryId = parts[0];
                String fruitId = parts[1];
                CountryFruitStockBean bean = new CountryFruitStockBean();
                bean.setCountryId(countryId);
                CountryLookupEntity country = countryById.get(countryId);
                bean.setCountryName(country == null ? null : country.getCountryName());
                bean.setFruitId(fruitId);
                FruitCatalogEntity fruit = fruitById.get(fruitId);
                bean.setFruitName(fruit == null ? null : fruit.getFruitName());
                int quantity = entry.getValue();
                bean.setQuantity(quantity);
                bean.setLevel(calculateStockLevel(quantity));
                result.add(bean);
            }
            return result;
        });
    }

    private static String calculateStockLevel(int quantity) {
        if (quantity < 100) {
            return "Low";
        }
        if (quantity < 500) {
            return "Medium";
        }
        return "High";
    }

    private static StockBean toBean(StockEntity entity) {
        StockBean bean = new StockBean();
        bean.setStockId(entity.getStockId());
        bean.setLocationType(entity.getLocationType());
        bean.setLocationId(entity.getLocationId());
        bean.setFruitId(entity.getFruitId());
        bean.setQuantity(entity.getQuantity());
        return bean;
    }

    private static StockEntity toEntity(StockBean bean) {
        StockEntity entity = new StockEntity();
        entity.setStockId(bean.getStockId());
        entity.setLocationType(bean.getLocationType());
        entity.setLocationId(bean.getLocationId());
        entity.setFruitId(bean.getFruitId());
        entity.setQuantity(bean.getQuantity());
        return entity;
    }
}
