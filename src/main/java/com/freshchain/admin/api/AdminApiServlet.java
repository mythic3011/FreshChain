package com.freshchain.admin.api;

import com.freshchain.admin.service.AdminCityService;
import com.freshchain.admin.service.AdminCountryService;
import com.freshchain.admin.service.AdminShopService;
import com.freshchain.admin.service.AdminUserService;
import com.freshchain.admin.service.AdminWarehouseService;
import com.freshchain.admin.web.AdminWebDependencies;
import com.freshchain.bean.CityBean;
import com.freshchain.bean.CountryBean;
import com.freshchain.bean.FruitBean;
import com.freshchain.bean.ShopBean;
import com.freshchain.bean.UserBean;
import com.freshchain.bean.WarehouseBean;
import com.freshchain.inventory.service.InventoryFruitService;
import com.freshchain.shared.web.ApiWeb;
import com.freshchain.shared.web.ApiServletSupport;
import com.freshchain.shared.web.DomainValidation;
import com.freshchain.shared.web.RolePolicy;
import com.freshchain.shared.web.docs.ApiEndpoint;
import com.freshchain.shared.web.api.AdminManagementActionRequest;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet(name = "AdminApiServlet", urlPatterns = ApiWeb.Route.ADMIN)
public class AdminApiServlet extends ApiServletSupport {
    private AdminCountryService adminCountryService;
    private AdminCityService adminCityService;
    private AdminShopService adminShopService;
    private AdminWarehouseService adminWarehouseService;
    private AdminUserService adminUserService;
    private InventoryFruitService inventoryFruitService;

    @Override
    public void init() {
        AdminWebDependencies deps = AdminWebDependencies.from(getServletContext());
        adminCountryService = deps.adminCountryService();
        adminCityService = deps.adminCityService();
        adminShopService = deps.adminShopService();
        adminWarehouseService = deps.adminWarehouseService();
        adminUserService = deps.adminUserService();
        inventoryFruitService = deps.inventoryFruitService();
    }

    @Override
    @ApiEndpoint(method = "GET", summary = "Admin module payload",
            responseType = AdminData.class,
            responseExample = "api-docs/examples/admin-get-response.json")
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (requireApiRole(req, resp, RolePolicy.ADMIN_ONLY) == null) {
            return;
        }
        AdminData data = new AdminData(
                toCountryItems(adminCountryService.getAllCountries()),
                toCityItems(adminCityService.getAllCities()),
                toShopItems(adminShopService.getAllShops()),
                toWarehouseItems(adminWarehouseService.getAllWarehouses()),
                toFruitItems(inventoryFruitService.getAllFruits()),
                toUserItems(adminUserService.getAllUsersWithDetails())
        );
        writeJson(req, resp, ApiWeb.ready(ApiWeb.Module.ADMIN, data));
    }

    @Override
    @ApiEndpoint(method = "POST", summary = "Transitional action endpoint for admin entity management",
            requestType = AdminManagementActionRequest.class,
            responseType = ApiWeb.ActionResult.class,
            requestExample = "api-docs/examples/admin-post-request.json",
            responseExample = "api-docs/examples/admin-post-response.json",
            tags = {"admin", "transitional"},
            requiresCsrf = true)
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (requireApiRole(req, resp, RolePolicy.ADMIN_ONLY) == null) {
            return;
        }

        AdminManagementActionRequest body;
        try {
            body = readJsonBody(req, AdminManagementActionRequest.class);
        } catch (IOException ex) {
            writeBadRequestProblem(req, resp, "Invalid JSON request body.");
            return;
        }

        String entity = normalize(body.entity());
        String action = normalize(body.action());
        if (entity.isEmpty()) {
            writeBadRequestProblem(req, resp, "Missing required field: entity");
            return;
        }
        if (action.isEmpty()) {
            writeBadRequestProblem(req, resp, "Missing required field: action");
            return;
        }

        boolean success;
        try {
            success = switch (entity) {
                case "country" -> manageCountry(body, action);
                case "city" -> manageCity(body, action);
                case "shop" -> manageShop(body, action);
                case "warehouse" -> manageWarehouse(body, action);
                case "fruit" -> manageFruit(body, action);
                case "user" -> manageUser(body, action);
                default -> throw new IllegalArgumentException("Unsupported entity.");
            };
        } catch (IllegalArgumentException ex) {
            writeBadRequestProblem(req, resp, ex.getMessage());
            return;
        }

        writeJson(req, resp, ApiWeb.ready(ApiWeb.Module.ADMIN, ApiWeb.actionResult(success, entity + ":" + action)));
    }

    private boolean manageCountry(AdminManagementActionRequest body, String action) {
        return switch (action) {
            case "create" -> adminCountryService.createCountry(requireNonBlank(body.countryName(), "countryName"));
            case "update" -> {
                adminCountryService.updateCountry(
                        DomainValidation.requireId(body.countryId(), "countryId"),
                        requireNonBlank(body.countryName(), "countryName")
                );
                yield true;
            }
            case "delete" -> {
                adminCountryService.deleteCountry(DomainValidation.requireId(body.countryId(), "countryId"));
                yield true;
            }
            default -> throw new IllegalArgumentException("Unsupported action for country.");
        };
    }

    private boolean manageCity(AdminManagementActionRequest body, String action) {
        return switch (action) {
            case "create" -> adminCityService.createCity(
                    requireNonBlank(body.cityName(), "cityName"),
                    DomainValidation.requireId(body.countryId(), "countryId")
            );
            case "update" -> {
                adminCityService.updateCity(
                        DomainValidation.requireId(body.cityId(), "cityId"),
                        requireNonBlank(body.cityName(), "cityName"),
                        DomainValidation.requireId(body.countryId(), "countryId")
                );
                yield true;
            }
            case "delete" -> {
                adminCityService.deleteCity(DomainValidation.requireId(body.cityId(), "cityId"));
                yield true;
            }
            default -> throw new IllegalArgumentException("Unsupported action for city.");
        };
    }

    private boolean manageShop(AdminManagementActionRequest body, String action) {
        return switch (action) {
            case "create" -> adminShopService.createShop(
                    requireNonBlank(body.shopName(), "shopName"),
                    DomainValidation.requireId(body.cityId(), "cityId")
            );
            case "update" -> adminShopService.updateShop(
                    DomainValidation.requireId(body.shopId(), "shopId"),
                    requireNonBlank(body.shopName(), "shopName"),
                    DomainValidation.requireId(body.cityId(), "cityId")
            );
            case "delete" -> adminShopService.deleteShop(DomainValidation.requireId(body.shopId(), "shopId"));
            default -> throw new IllegalArgumentException("Unsupported action for shop.");
        };
    }

    private boolean manageWarehouse(AdminManagementActionRequest body, String action) {
        boolean central = body.central() != null && body.central();
        return switch (action) {
            case "create" -> adminWarehouseService.createWarehouse(
                    requireNonBlank(body.warehouseName(), "warehouseName"),
                    DomainValidation.requireId(body.countryId(), "countryId"),
                    DomainValidation.requireId(body.cityId(), "cityId"),
                    central
            );
            case "update" -> adminWarehouseService.updateWarehouse(
                    DomainValidation.requireId(body.warehouseId(), "warehouseId"),
                    requireNonBlank(body.warehouseName(), "warehouseName"),
                    DomainValidation.requireId(body.countryId(), "countryId"),
                    DomainValidation.requireId(body.cityId(), "cityId"),
                    central
            );
            case "delete" -> adminWarehouseService.deleteWarehouse(DomainValidation.requireId(body.warehouseId(), "warehouseId"));
            default -> throw new IllegalArgumentException("Unsupported action for warehouse.");
        };
    }

    private boolean manageFruit(AdminManagementActionRequest body, String action) {
        return switch (action) {
            case "create" -> inventoryFruitService.createFruit(
                    requireNonBlank(body.fruitName(), "fruitName"),
                    DomainValidation.requireId(body.sourceCityId(), "sourceCityId")
            );
            case "update" -> inventoryFruitService.updateFruit(
                    DomainValidation.requireId(body.fruitId(), "fruitId"),
                    requireNonBlank(body.fruitName(), "fruitName"),
                    DomainValidation.requireId(body.sourceCityId(), "sourceCityId")
            );
            case "delete" -> inventoryFruitService.deleteFruit(DomainValidation.requireId(body.fruitId(), "fruitId"));
            default -> throw new IllegalArgumentException("Unsupported action for fruit.");
        };
    }

    private boolean manageUser(AdminManagementActionRequest body, String action) {
        return switch (action) {
            case "create" -> {
                UserBean user = new UserBean();
                user.setUsername(requireNonBlank(body.username(), "username"));
                user.setPassword(requireNonBlank(body.password(), "password"));
                user.setRole(requireNonBlank(body.role(), "role"));
                user.setStore_id(normalizeNullable(body.storeId()));
                user.setWarehouse_id(normalizeNullable(body.warehouseId()));
                yield adminUserService.createUser(user);
            }
            case "update" -> {
                UserBean user = new UserBean();
                user.setUsername(requireNonBlank(body.username(), "username"));
                user.setPassword(requireNonBlank(body.password(), "password"));
                user.setRole(requireNonBlank(body.role(), "role"));
                user.setStore_id(normalizeNullable(body.storeId()));
                user.setWarehouse_id(normalizeNullable(body.warehouseId()));
                yield adminUserService.updateUser(user);
            }
            case "delete" -> adminUserService.deleteUser(DomainValidation.requireId(body.userId(), "userId"));
            default -> throw new IllegalArgumentException("Unsupported action for user.");
        };
    }

    private static String requireNonBlank(String value, String field) {
        String normalized = normalize(value);
        if (normalized.isEmpty()) {
            throw new IllegalArgumentException("Missing required field: " + field);
        }
        return normalized;
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim();
    }

    private static String normalizeNullable(String value) {
        String normalized = normalize(value);
        return normalized.isEmpty() ? null : normalized;
    }

    private static List<CountryItem> toCountryItems(List<CountryBean> countries) {
        return countries.stream()
                .map(country -> new CountryItem(normalize(country.getCountryId()), normalize(country.getCountryName())))
                .toList();
    }

    private static List<CityItem> toCityItems(List<CityBean> cities) {
        return cities.stream()
                .map(city -> new CityItem(
                        normalize(city.getCityId()),
                        normalize(city.getCityName()),
                        normalize(city.getCountryId())
                ))
                .toList();
    }

    private static List<ShopItem> toShopItems(List<ShopBean> shops) {
        return shops.stream()
                .map(shop -> new ShopItem(
                        normalize(shop.getShopId()),
                        normalize(shop.getShopName()),
                        normalize(shop.getCityId())
                ))
                .toList();
    }

    private static List<WarehouseItem> toWarehouseItems(List<WarehouseBean> warehouses) {
        return warehouses.stream()
                .map(warehouse -> new WarehouseItem(
                        normalize(warehouse.getWarehouseId()),
                        normalize(warehouse.getWarehouseName()),
                        normalize(warehouse.getCountryId()),
                        normalize(warehouse.getCityId()),
                        warehouse.isCentral()
                ))
                .toList();
    }

    private static List<FruitItem> toFruitItems(List<FruitBean> fruits) {
        return fruits.stream()
                .map(fruit -> new FruitItem(
                        normalize(fruit.getFruitId()),
                        normalize(fruit.getFruitName()),
                        normalize(fruit.getSourceCityId())
                ))
                .toList();
    }

    private static List<UserItem> toUserItems(List<UserBean> users) {
        return users.stream()
                .map(user -> new UserItem(
                        normalize(user.getUid()),
                        normalize(user.getUsername()),
                        normalize(user.getRole()),
                        normalize(user.getStore_id()),
                        normalize(user.getWarehouse_id()),
                        normalize(user.getShopName()),
                        normalize(user.getWarehouseName()),
                        normalize(user.getCityName()),
                        normalize(user.getCountryName())
                ))
                .<UserItem>toList();
    }

    private record AdminData(
            List<CountryItem> countries,
            List<CityItem> cities,
            List<ShopItem> shops,
            List<WarehouseItem> warehouses,
            List<FruitItem> fruits,
            List<UserItem> users
    ) {
    }

    private record CountryItem(String countryId, String countryName) {
    }

    private record CityItem(String cityId, String cityName, String countryId) {
    }

    private record ShopItem(String shopId, String shopName, String cityId) {
    }

    private record WarehouseItem(String warehouseId, String warehouseName, String countryId, String cityId, boolean central) {
    }

    private record FruitItem(String fruitId, String fruitName, String sourceCityId) {
    }

    private record UserItem(
            String userId,
            String username,
            String role,
            String storeId,
            String warehouseId,
            String shopName,
            String warehouseName,
            String cityName,
            String countryName
    ) {
    }
}
