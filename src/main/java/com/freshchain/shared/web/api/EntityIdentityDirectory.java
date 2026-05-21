package com.freshchain.shared.web.api;

import com.freshchain.bean.CityBean;
import com.freshchain.bean.CountryBean;
import com.freshchain.bean.FruitBean;
import com.freshchain.bean.ShopBean;
import com.freshchain.bean.WarehouseBean;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

public final class EntityIdentityDirectory {
    private static final Pattern SHOP_ID_PATTERN = Pattern.compile("^S\\d{3,}$", Pattern.CASE_INSENSITIVE);
    private static final Pattern WAREHOUSE_ID_PATTERN = Pattern.compile("^W\\d{3,}$", Pattern.CASE_INSENSITIVE);
    private static final Pattern FRUIT_ID_PATTERN = Pattern.compile("^F\\d{3,}$", Pattern.CASE_INSENSITIVE);

    private final Map<String, CountryBean> countriesById;
    private final Map<String, CityBean> citiesById;
    private final Map<String, ShopBean> shopsById;
    private final Map<String, WarehouseBean> warehousesById;
    private final Map<String, FruitBean> fruitsById;

    public EntityIdentityDirectory(
            List<CountryBean> countries,
            List<CityBean> cities,
            List<ShopBean> shops,
            List<WarehouseBean> warehouses,
            List<FruitBean> fruits
    ) {
        countriesById = byId(countries, CountryBean::getCountryId);
        citiesById = byId(cities, CityBean::getCityId);
        shopsById = byId(shops, ShopBean::getShopId);
        warehousesById = byId(warehouses, WarehouseBean::getWarehouseId);
        fruitsById = byId(fruits, FruitBean::getFruitId);
    }

    public EntityIdentity shop(String id) {
        String normalizedId = normalize(id);
        ShopBean shop = normalizedId == null ? null : shopsById.get(normalizedId);
        if (shop == null) {
            return buildIdentity(normalizedId, null, "shop", null, null, null, "Context unavailable");
        }
        CityCountry cityCountry = cityCountryForCityId(shop.getCityId());
        String name = normalize(shop.getShopName());
        return buildIdentity(normalizedId, name, "shop", cityCountry.city, cityCountry.country, null, null);
    }

    public EntityIdentity warehouse(String id) {
        String normalizedId = normalize(id);
        WarehouseBean warehouse = normalizedId == null ? null : warehousesById.get(normalizedId);
        if (warehouse == null) {
            return buildIdentity(normalizedId, null, "warehouse", null, null, null, "Context unavailable");
        }
        CityCountry cityCountry = cityCountryForCityId(warehouse.getCityId());
        String name = normalize(warehouse.getWarehouseName());
        String parent = warehouse.isCentral() ? "Central" : "Regional";
        return buildIdentity(normalizedId, name, "warehouse", cityCountry.city, cityCountry.country, parent, null);
    }

    public EntityIdentity fruit(String id) {
        String normalizedId = normalize(id);
        FruitBean fruit = normalizedId == null ? null : fruitsById.get(normalizedId);
        String name = normalize(fruit == null ? null : fruit.getFruitName());
        return buildIdentity(normalizedId, name, "fruit", null, null, null, null);
    }

    public EntityIdentity reference(String type, String id) {
        String normalizedId = normalize(id);
        String normalizedType = normalizeType(type);
        String label = switch (normalizedType) {
            case "reserve" -> "Reserve request";
            case "borrow" -> "Borrow request";
            default -> "Request";
        };
        return buildIdentity(normalizedId, label, "reference", null, null, null, null);
    }

    public EntityIdentity delivery(String id, String fallbackName) {
        String normalizedId = normalize(id);
        String displayName = normalize(fallbackName);
        if (displayName == null && normalizedId != null) {
            displayName = normalizedId.startsWith("D") && normalizedId.length() > 1
                    ? "Delivery " + normalizedId.substring(1)
                    : normalizedId;
        }
        return buildIdentity(normalizedId, displayName, "delivery", null, null, null, null);
    }

    public EntityIdentity location(String raw) {
        return location(raw, null);
    }

    public EntityIdentity location(String raw, String preferredType) {
        String normalizedRaw = normalize(raw);
        if (normalizedRaw == null) {
            return buildIdentity(null, null, "location", null, null, null, null);
        }

        String detectedType = normalizeType(preferredType);
        String detectedId = normalizedRaw;
        String[] parts = normalizedRaw.split(":", 2);
        if (parts.length == 2) {
            detectedType = normalizeType(parts[0]);
            detectedId = normalize(parts[1]);
        }

        if (isShopId(detectedId) || "shop".equals(detectedType)) {
            return shop(detectedId);
        }
        if (isWarehouseId(detectedId) || "warehouse".equals(detectedType)) {
            return warehouse(detectedId);
        }
        if (isFruitId(detectedId) || "fruit".equals(detectedType)) {
            return fruit(detectedId);
        }

        return buildIdentity(
                detectedId,
                null,
                detectedType == null ? "location" : detectedType,
                null,
                null,
                null,
                "Context unavailable"
        );
    }

    public EntityIdentity composeLocation(String id, String type, String fallbackName) {
        EntityIdentity direct = location(id, type);
        if (direct != null && direct.displayContext() != null && !"Context unavailable".equals(direct.displayContext())) {
            return direct;
        }
        String normalizedId = normalize(id);
        String normalizedType = normalizeType(type);
        if ("shop".equals(normalizedType)) {
            return shop(normalizedId);
        }
        if ("warehouse".equals(normalizedType)) {
            return warehouse(normalizedId);
        }
        return buildIdentity(normalizedId, normalize(fallbackName), normalizedType == null ? "location" : normalizedType, null, null, null, "Context unavailable");
    }

    private CityCountry cityCountryForCityId(String cityId) {
        CityBean city = normalize(cityId) == null ? null : citiesById.get(normalize(cityId));
        if (city == null) {
            return new CityCountry(null, null);
        }
        CountryBean country = normalize(city.getCountryId()) == null ? null : countriesById.get(normalize(city.getCountryId()));
        return new CityCountry(normalize(city.getCityName()), normalize(country == null ? null : country.getCountryName()));
    }

    private EntityIdentity buildIdentity(
            String id,
            String name,
            String type,
            String city,
            String country,
            String parent,
            String fallbackContext
    ) {
        String normalizedId = normalize(id);
        String normalizedName = normalize(name);
        String normalizedType = normalizeType(type);
        String normalizedCity = normalize(city);
        String normalizedCountry = normalize(country);
        String normalizedParent = normalize(parent);
        String normalizedFallbackContext = normalize(fallbackContext);

        String displayName = normalizedName != null ? normalizedName : normalizedId;
        String displayContext = composeContext(normalizedId, normalizedType, normalizedCity, normalizedCountry, normalizedParent);
        if (normalizedFallbackContext != null
                && normalizedName == null
                && normalizedCity == null
                && normalizedCountry == null) {
            displayContext = normalizedFallbackContext;
        }
        if (displayContext == null) {
            displayContext = normalizedFallbackContext;
        }

        return new EntityIdentity(
                normalizedId,
                normalizedName,
                displayName,
                displayContext,
                normalizedType,
                normalizedCity,
                normalizedCountry,
                normalizedParent
        );
    }

    private static String composeContext(String id, String type, String city, String country, String parent) {
        List<String> contextParts = new ArrayList<>();

        if (id != null) {
            contextParts.add(id);
        }
        if (isLocationType(type)) {
            contextParts.add(toDisplayType(type));
        }
        if (isLocationType(type) && parent != null) {
            contextParts.add(parent);
        }

        String geoContext = joinNonBlank(", ", city, country);
        if (geoContext != null) {
            contextParts.add(geoContext);
        }

        if (contextParts.isEmpty()) {
            return null;
        }
        return String.join(" · ", contextParts);
    }

    private static boolean isLocationType(String type) {
        return "shop".equals(type) || "warehouse".equals(type);
    }

    private static String joinNonBlank(String delimiter, String first, String second) {
        String normalizedFirst = normalize(first);
        String normalizedSecond = normalize(second);
        if (normalizedFirst == null && normalizedSecond == null) {
            return null;
        }
        if (normalizedFirst == null) {
            return normalizedSecond;
        }
        if (normalizedSecond == null) {
            return normalizedFirst;
        }
        return normalizedFirst + delimiter + normalizedSecond;
    }

    private static String toDisplayType(String type) {
        String normalized = normalizeType(type);
        if (normalized == null) {
            return null;
        }
        return normalized.substring(0, 1).toUpperCase(Locale.ROOT) + normalized.substring(1);
    }

    private static String normalizeType(String type) {
        String normalized = normalize(type);
        if (normalized == null) {
            return null;
        }
        if ("reservation".equalsIgnoreCase(normalized) || "reserve".equalsIgnoreCase(normalized)) {
            return "reserve";
        }
        if ("borrow".equalsIgnoreCase(normalized)) {
            return "borrow";
        }
        if ("shop".equalsIgnoreCase(normalized)) {
            return "shop";
        }
        if ("warehouse".equalsIgnoreCase(normalized)) {
            return "warehouse";
        }
        if ("fruit".equalsIgnoreCase(normalized)) {
            return "fruit";
        }
        if ("delivery".equalsIgnoreCase(normalized)) {
            return "delivery";
        }
        if ("reference".equalsIgnoreCase(normalized) || "request".equalsIgnoreCase(normalized)) {
            return "reference";
        }
        return normalized.toLowerCase(Locale.ROOT);
    }

    private static boolean isShopId(String value) {
        return value != null && SHOP_ID_PATTERN.matcher(value).matches();
    }

    private static boolean isWarehouseId(String value) {
        return value != null && WAREHOUSE_ID_PATTERN.matcher(value).matches();
    }

    private static boolean isFruitId(String value) {
        return value != null && FRUIT_ID_PATTERN.matcher(value).matches();
    }

    private static <T> Map<String, T> byId(List<T> items, java.util.function.Function<T, String> idSelector) {
        Map<String, T> map = new LinkedHashMap<>();
        if (items == null) {
            return map;
        }
        for (T item : items) {
            String id = normalize(idSelector.apply(item));
            if (id == null) {
                continue;
            }
            map.put(id, item);
        }
        return map;
    }

    private static String normalize(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private record CityCountry(String city, String country) {
    }
}
