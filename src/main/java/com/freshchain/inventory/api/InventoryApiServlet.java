package com.freshchain.inventory.api;

import com.freshchain.bean.StockBean;
import com.freshchain.bean.UserBean;
import com.freshchain.inventory.service.InventoryStockService;
import com.freshchain.inventory.web.InventoryWebDependencies;
import com.freshchain.shared.web.ApiWeb;
import com.freshchain.shared.web.ApiServletSupport;
import com.freshchain.shared.web.DomainKeys;
import com.freshchain.shared.web.DomainValidation;
import com.freshchain.shared.web.DomainTypes;
import com.freshchain.shared.web.RolePolicy;
import com.freshchain.shared.web.docs.ApiEndpoint;
import com.freshchain.shared.web.api.InventoryActionRequest;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet(name = "InventoryApiServlet", urlPatterns = ApiWeb.Route.INVENTORY)
public class InventoryApiServlet extends ApiServletSupport {
    private InventoryStockService inventoryStockService;

    @Override
    public void init() {
        inventoryStockService = InventoryWebDependencies.from(getServletContext()).inventoryStockService();
    }

    @Override
    @ApiEndpoint(
            method = "GET",
            summary = "Inventory module payload",
            responseType = InventoryData.class,
            responseExample = "api-docs/examples/inventory-get-response.json",
            tags = {"inventory"}
    )
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (requireApiRole(req, resp, RolePolicy.INVENTORY_VIEWERS) == null) {
            return;
        }

        UserBean user = authenticatedUser(req);
        String locationId = resolveLocationId(user);
        if (locationId == null || locationId.isBlank()) {
            writeJson(req, resp, ApiWeb.unavailable(ApiWeb.Module.INVENTORY, ApiWeb.emptyListData()));
            return;
        }

        List<StockBean> stocks = inventoryStockService.getStocksByLocation(locationId);
        writeJson(req, resp, ApiWeb.ready(ApiWeb.Module.INVENTORY, new InventoryData(toStockItems(stocks))));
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

        String locationId = resolveLocationId(user);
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
                String stockId = body.stockId();
                try {
                    stockId = DomainValidation.requireId(stockId, DomainKeys.Param.STOCK_ID);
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

    private static String resolveLocationId(UserBean user) {
        if (user == null) {
            return null;
        }
        if (DomainTypes.Role.WAREHOUSE_STAFF.equals(user.getRole())) {
            return user.getWarehouse_id();
        }
        return user.getStore_id();
    }

    private static List<StockItem> toStockItems(List<StockBean> stocks) {
        List<StockItem> items = new java.util.ArrayList<>(stocks.size());
        for (StockBean stock : stocks) {
            items.add(new StockItem(
                    nullToEmpty(stock.getStockId()),
                    nullToEmpty(stock.getFruitId()),
                    nullToEmpty(stock.getLocationType()),
                    nullToEmpty(stock.getLocationId()),
                    stock.getQuantity(),
                    nullToEmpty(stock.getLevel())
            ));
        }
        return items;
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private record InventoryData(List<StockItem> items) {
    }

    private record StockItem(
            String stockId,
            String fruitId,
            String locationType,
            String locationId,
            int quantity,
            String level
    ) {
    }
}
