package com.freshchain.inventory.api;

import com.freshchain.admin.service.AdminCityService;
import com.freshchain.admin.service.AdminCountryService;
import com.freshchain.admin.service.AdminShopService;
import com.freshchain.admin.service.AdminWarehouseService;
import com.freshchain.admin.web.AdminWebDependencies;
import com.freshchain.bean.StockBean;
import com.freshchain.bean.UserBean;
import com.freshchain.inventory.service.InventoryFruitService;
import com.freshchain.inventory.service.InventoryStockService;
import com.freshchain.inventory.web.InventoryWebDependencies;
import com.freshchain.shared.web.ApiServletSupport;
import com.freshchain.shared.web.ApiWeb;
import com.freshchain.shared.web.DomainKeys;
import com.freshchain.shared.web.DomainTypes;
import com.freshchain.shared.web.DomainValidation;
import com.freshchain.shared.web.RolePolicy;
import com.freshchain.shared.web.RoleNames;
import com.freshchain.shared.web.docs.ApiEndpoint;
import com.freshchain.shared.web.api.EntityIdentity;
import com.freshchain.shared.web.api.EntityIdentityDirectory;
import com.freshchain.shared.web.api.InventoryActionRequest;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@WebServlet(name = "InventoryApiServlet", urlPatterns = ApiWeb.Route.INVENTORY)
public class InventoryApiServlet extends ApiServletSupport {
    private InventoryStockService inventoryStockService;
    private AdminCountryService adminCountryService;
    private AdminCityService adminCityService;
    private AdminShopService adminShopService;
    private AdminWarehouseService adminWarehouseService;
    private InventoryFruitService inventoryFruitService;

    @Override
    public void init() {
        inventoryStockService = InventoryWebDependencies.from(getServletContext()).inventoryStockService();
        AdminWebDependencies adminDependencies = AdminWebDependencies.from(getServletContext());
        adminCountryService = adminDependencies.adminCountryService();
        adminCityService = adminDependencies.adminCityService();
        adminShopService = adminDependencies.adminShopService();
        adminWarehouseService = adminDependencies.adminWarehouseService();
        inventoryFruitService = adminDependencies.inventoryFruitService();
    }

    @Override
    @ApiEndpoint(
            method = "GET",
            summary = "Inventory module payload",
            responseType = InventoryPayload.class,
            responseExample = "api-docs/examples/inventory-get-response.json",
            tags = {"inventory"}
    )
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        UserBean user = requireApiRole(req, resp, RolePolicy.INVENTORY_VIEWERS);
        if (user == null) {
            return;
        }

        String role = user.getRole();
        String queryLocation = resolveQueryLocation(role, user);
        if (queryLocation == null) {
            writeJson(req, resp, ApiWeb.unavailable(ApiWeb.Module.INVENTORY, emptyPayload(role)));
            return;
        }

        EntityIdentityDirectory identities = identityDirectory();

        List<StockItem> items = toStockItems(inventoryStockService.getStocksByLocation(queryLocation), identities);
        InventorySummary summary = summarize(items);
        List<StockAlertItem> alerts = toAlerts(items);
        List<LocationSummaryItem> locationSummary = summarizeByLocation(items, identities);

        writeJson(req, resp, ApiWeb.ready(ApiWeb.Module.INVENTORY, new InventoryPayload(
                resolveViewMode(role),
                allowedSections(role),
                capabilities(role),
                summary,
                items,
                alerts,
                locationSummary
        )));
    }

    @Override
    @ApiEndpoint(
            method = "POST",
            summary = "Transitional action endpoint for inventory mutations",
            requestType = InventoryActionRequest.class,
            responseType = ApiWeb.ActionResult.class,
            requestExample = "api-docs/examples/inventory-post-request.json",
            responseExample = "api-docs/examples/inventory-post-response.json",
            tags = {"inventory", "transitional"},
            requiresCsrf = true
    )
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        UserBean user = requireApiRole(req, resp, RolePolicy.INVENTORY_MANAGERS);
        if (user == null) {
            return;
        }

        InventoryActionRequest body;
        try {
            body = readJsonBody(req, InventoryActionRequest.class);
        } catch (IOException ex) {
            writeBadRequestProblem(req, resp, "Invalid JSON request body.");
            return;
        }

        String action = body.action();
        if (action == null || action.isBlank()) {
            writeBadRequestProblem(req, resp, "Missing required field: action");
            return;
        }

        String locationId = user.getStore_id();
        if (locationId == null || locationId.isBlank()) {
            writeJson(req, resp, ApiWeb.unavailable(ApiWeb.Module.INVENTORY, ApiWeb.actionResult(false, action)));
            return;
        }

        boolean success;
        switch (action.toLowerCase()) {
            case DomainKeys.Action.ADD, DomainKeys.Action.UPDATE -> {
                String stockId = body.stockId();
                String fruitId = body.fruitId();
                int quantity;
                try {
                    stockId = DomainValidation.requireId(stockId, DomainKeys.Param.STOCK_ID);
                    fruitId = DomainValidation.requireId(fruitId, DomainKeys.Param.FRUIT_ID);
                    quantity = body.quantity() == null ? 0 : body.quantity();
                    if (quantity <= 0) {
                        writeBadRequestProblem(req, resp, "quantity must be positive");
                        return;
                    }
                } catch (IllegalArgumentException | NullPointerException ex) {
                    writeBadRequestProblem(req, resp, ex.getMessage());
                    return;
                }

                success = inventoryStockService.saveStock(
                        locationId,
                        stockId,
                        fruitId,
                        quantity,
                        DomainKeys.Action.UPDATE.equalsIgnoreCase(action)
                );
            }
            case DomainKeys.Action.DELETE -> {
                String stockId;
                try {
                    stockId = DomainValidation.requireId(body.stockId(), DomainKeys.Param.STOCK_ID);
                } catch (IllegalArgumentException ex) {
                    writeBadRequestProblem(req, resp, ex.getMessage());
                    return;
                }
                success = inventoryStockService.deleteStockIfOwned(locationId, stockId);
            }
            default -> {
                writeBadRequestProblem(req, resp, "Unsupported inventory action.");
                return;
            }
        }

        writeJson(req, resp, ApiWeb.ready(ApiWeb.Module.INVENTORY, ApiWeb.actionResult(success, action)));
    }

    private static InventoryPayload emptyPayload(String role) {
        return new InventoryPayload(
                resolveViewMode(role),
                allowedSections(role),
                capabilities(role),
                new InventorySummary(0, 0, 0, 0),
                List.of(),
                List.of(),
                List.of()
        );
    }

    private static String resolveQueryLocation(String role, UserBean user) {
        if (RoleNames.ADMIN.equals(role)) {
            return "all";
        }
        if (RoleNames.WAREHOUSE_STAFF.equals(role)) {
            return user.getWarehouse_id();
        }
        if (RoleNames.STORE_STAFF.equals(role)) {
            return user.getStore_id();
        }
        return null;
    }

    private static String resolveViewMode(String role) {
        if (RoleNames.ADMIN.equals(role)) {
            return "admin-overview";
        }
        if (RoleNames.WAREHOUSE_STAFF.equals(role)) {
            return "warehouse-operations";
        }
        return "store-operations";
    }

    private static List<String> allowedSections(String role) {
        if (RoleNames.ADMIN.equals(role)) {
            return List.of("overview", "network", "risk");
        }
        if (RoleNames.WAREHOUSE_STAFF.equals(role)) {
            return List.of("stock", "alerts");
        }
        return List.of("stock", "adjustments", "alerts");
    }

    private static InventoryCapabilities capabilities(String role) {
        boolean canMutate = RoleNames.STORE_STAFF.equals(role);
        return new InventoryCapabilities(canMutate, canMutate, canMutate);
    }

    private static List<StockItem> toStockItems(List<StockBean> stocks, EntityIdentityDirectory identities) {
        List<StockItem> items = new ArrayList<>(stocks.size());
        for (StockBean stock : stocks) {
            String level = normalizeLevel(stock.getLevel(), stock.getQuantity());
            String stockId = nullToEmpty(stock.getStockId());
            String fruitId = nullToEmpty(stock.getFruitId());
            String locationType = nullToEmpty(stock.getLocationType());
            String locationId = nullToEmpty(stock.getLocationId());
            String normalizedLocationType = normalizeLocationType(locationType);
            items.add(new StockItem(
                    stockId,
                    fruitId,
                    locationType,
                    locationId,
                    stock.getQuantity(),
                    level,
                    new EntityIdentity(stockId, null, stockId, stockId, "stock", null, null, null),
                    identities.fruit(fruitId),
                    identities.composeLocation(locationId, normalizedLocationType, null)
            ));
        }
        return items;
    }

    private static InventorySummary summarize(List<StockItem> items) {
        int critical = 0;
        int low = 0;
        int normal = 0;
        for (StockItem item : items) {
            if ("critical".equals(item.level())) {
                critical++;
                continue;
            }
            if ("low".equals(item.level())) {
                low++;
                continue;
            }
            normal++;
        }
        return new InventorySummary(items.size(), critical, low, normal);
    }

    private static List<StockAlertItem> toAlerts(List<StockItem> items) {
        List<StockAlertItem> alerts = new ArrayList<>();
        for (StockItem item : items) {
            if (!"critical".equals(item.level()) && !"low".equals(item.level())) {
                continue;
            }
            alerts.add(new StockAlertItem(
                    item.stockId(),
                    item.fruitId(),
                    item.locationId(),
                    item.level(),
                    item.quantity(),
                    item.stock(),
                    item.fruit(),
                    item.location()
            ));
        }
        return alerts;
    }

    private static List<LocationSummaryItem> summarizeByLocation(List<StockItem> items, EntityIdentityDirectory identities) {
        Map<String, MutableLocationSummary> byLocation = new LinkedHashMap<>();
        for (StockItem item : items) {
            String key = item.locationType() + ":" + item.locationId();
            MutableLocationSummary summary = byLocation.computeIfAbsent(
                    key,
                    unused -> new MutableLocationSummary(item.locationType(), item.locationId())
            );
            summary.totalQuantity += item.quantity();
            if ("critical".equals(item.level())) {
                summary.criticalCount++;
            } else if ("low".equals(item.level())) {
                summary.lowCount++;
            } else {
                summary.normalCount++;
            }
        }

        List<LocationSummaryItem> locationSummaries = new ArrayList<>(byLocation.size());
        for (MutableLocationSummary value : byLocation.values()) {
            locationSummaries.add(new LocationSummaryItem(
                    value.locationId,
                    value.locationType,
                    value.totalQuantity,
                    value.criticalCount,
                    value.lowCount,
                    value.normalCount,
                    identities.composeLocation(value.locationId, normalizeLocationType(value.locationType), null)
            ));
        }
        return locationSummaries;
    }

    private static String normalizeLevel(String currentLevel, int quantity) {
        if (currentLevel != null && !currentLevel.isBlank()) {
            return currentLevel.toLowerCase();
        }
        if (quantity <= 10) {
            return "critical";
        }
        if (quantity <= 25) {
            return "low";
        }
        return "normal";
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private static String normalizeLocationType(String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.trim().toLowerCase();
        if ("shop".equals(normalized)) {
            return "shop";
        }
        if ("warehouse".equals(normalized)) {
            return "warehouse";
        }
        return normalized;
    }

    private EntityIdentityDirectory identityDirectory() {
        return new EntityIdentityDirectory(
                adminCountryService == null ? List.of() : adminCountryService.getAllCountries(),
                adminCityService == null ? List.of() : adminCityService.getAllCities(),
                adminShopService == null ? List.of() : adminShopService.getAllShops(),
                adminWarehouseService == null ? List.of() : adminWarehouseService.getAllWarehouses(),
                inventoryFruitService == null ? List.of() : inventoryFruitService.getAllFruits()
        );
    }

    private record InventoryPayload(
            String viewMode,
            List<String> allowedSections,
            InventoryCapabilities capabilities,
            InventorySummary summary,
            List<StockItem> items,
            List<StockAlertItem> alerts,
            List<LocationSummaryItem> locationSummary
    ) {
    }

    private record InventoryCapabilities(boolean canAddStock, boolean canUpdateStock, boolean canDeleteStock) {
    }

    private record InventorySummary(int totalRecords, int criticalCount, int lowCount, int normalCount) {
    }

    private record StockItem(
            String stockId,
            String fruitId,
            String locationType,
            String locationId,
            int quantity,
            String level,
            EntityIdentity stock,
            EntityIdentity fruit,
            EntityIdentity location
    ) {
    }

    private record StockAlertItem(
            String stockId,
            String fruitId,
            String locationId,
            String level,
            int quantity,
            EntityIdentity stock,
            EntityIdentity fruit,
            EntityIdentity location
    ) {
    }

    private record LocationSummaryItem(
            String locationId,
            String locationType,
            int totalQuantity,
            int criticalCount,
            int lowCount,
            int normalCount,
            EntityIdentity location
    ) {
    }

    private static final class MutableLocationSummary {
        private final String locationType;
        private final String locationId;
        private int totalQuantity;
        private int criticalCount;
        private int lowCount;
        private int normalCount;

        private MutableLocationSummary(String locationType, String locationId) {
            this.locationType = locationType;
            this.locationId = locationId;
        }
    }
}
