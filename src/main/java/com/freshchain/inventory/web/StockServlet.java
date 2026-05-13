package com.freshchain.inventory.web;

import com.freshchain.shared.web.DomainTypes;
import com.freshchain.shared.web.DomainKeys;
import com.freshchain.bean.StockBean;
import com.freshchain.bean.UserBean;
import com.freshchain.inventory.service.InventoryStockService;
import com.freshchain.shared.web.DomainValidation;
import com.freshchain.shared.web.ServletGuards;
import com.freshchain.shared.web.WebRoutes;
import com.freshchain.inventory.web.InventoryWebDependencies;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import com.freshchain.shared.web.WebServletSupport;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Map;


@WebServlet(WebRoutes.Endpoint.STOCK)
public class StockServlet extends WebServletSupport {
    private InventoryStockService inventoryStockService;
    private transient Map<String, StockActionHandler> getActionHandlers;

    @FunctionalInterface
    private interface StockActionHandler {
        void handle(HttpServletRequest req, String locationId) throws ServletException, IOException;
    }

    public void init() {
        InventoryWebDependencies deps = InventoryWebDependencies.from(getServletContext());
        inventoryStockService = deps.inventoryStockService();
        getActionHandlers = Map.of(
                DomainKeys.Action.EDIT, this::handleEditAction
        );
    }

    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        UserBean user = ServletGuards.requireRoles(req, res, DomainTypes.Role.STORE_STAFF);
        if (user == null) {
            return;
        }
        String locationId = user.getStore_id();
        sessionAttr(req, DomainKeys.Session.SHOP_ID, locationId);

        String action = paramOrNull(req, DomainKeys.Param.ACTION);
        if (action != null) {
            StockActionHandler handler = getActionHandlers.get(action);
            if (handler != null) {
                handler.handle(req, locationId);
            }
        }

        ArrayList<StockBean> stocks = new ArrayList<>(inventoryStockService.getStocksByLocation(locationId));
        reqAttr(req, DomainKeys.Attr.STOCKS, stocks);

        forward(req, res, WebRoutes.Jsp.STORE_STOCK);
    }

    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        UserBean user = ServletGuards.requireRoles(req, res, DomainTypes.Role.STORE_STAFF);
        if (user == null) {
            return;
        }
        String locationId = user.getStore_id();
        sessionAttr(req, DomainKeys.Session.SHOP_ID, locationId);

        String action = paramOrNull(req, DomainKeys.Param.ACTION);
        if (DomainKeys.Action.DELETE.equals(action)) {
            handleDeleteAction(req, locationId);
            redirect(req, res, WebRoutes.Endpoint.STOCK);
            return;
        }

        String stockId;
        String fruitId;
        int quantity;
        try {
            stockId = DomainValidation.requireId(requiredParam(req, DomainKeys.Param.STOCK_ID), DomainKeys.Param.STOCK_ID);
            fruitId = DomainValidation.requireId(requiredParam(req, DomainKeys.Param.FRUIT_ID), DomainKeys.Param.FRUIT_ID);
            quantity = requiredPositiveIntParam(req, DomainKeys.Param.QUANTITY);
        } catch (IllegalArgumentException ex) {
            badRequest(res, ex.getMessage());
            return;
        }

        StockBean stock = new StockBean();
        stock.setStockId(stockId);
        stock.setFruitId(fruitId);
        stock.setQuantity(quantity);
        stock.setLocationId(locationId);
        stock.setLocationType(DomainTypes.Location.SHOP);

        inventoryStockService.saveStock(locationId, stockId, fruitId, quantity, hasParam(req, DomainKeys.Param.IS_EDIT));

        redirect(req, res, WebRoutes.Endpoint.STOCK);
    }

    private void handleEditAction(HttpServletRequest req, String locationId) {
        String stockId = paramOrNull(req, DomainKeys.Param.STOCK_ID);
        StockBean stock = inventoryStockService.getEditableStock(locationId, stockId);
        if (stock != null) {
            reqAttr(req, DomainKeys.Attr.EDIT_STOCK, stock);
        }
    }

    private void handleDeleteAction(HttpServletRequest req, String locationId) {
        String stockId = paramOrNull(req, DomainKeys.Param.STOCK_ID);
        inventoryStockService.deleteStockIfOwned(locationId, stockId);
    }
}
