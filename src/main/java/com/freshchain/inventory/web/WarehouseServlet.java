package com.freshchain.inventory.web;

import com.freshchain.shared.web.DomainTypes;
import com.freshchain.shared.web.DomainKeys;
import com.freshchain.bean.CountryFruitNeedBean;
import com.freshchain.bean.CountryFruitStockBean;
import com.freshchain.bean.StockBean;
import com.freshchain.inventory.service.InventoryWarehouseService;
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
import java.util.Map;
import java.util.List;

@WebServlet(WebRoutes.Endpoint.WAREHOUSE)
public class WarehouseServlet extends WebServletSupport {
    @FunctionalInterface
    private interface ActionHandler {
        void handle(HttpServletRequest request) throws IOException;
    }

    private InventoryWarehouseService inventoryWarehouseService;
    private Map<String, ActionHandler> postActions;

    @Override
    public void init() throws ServletException {
        InventoryWebDependencies deps = InventoryWebDependencies.from(getServletContext());
        inventoryWarehouseService = deps.inventoryWarehouseService();
        postActions = Map.of(DomainKeys.Action.CHECKIN, this::handleCheckin);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (ServletGuards.requireRoles(request, response, DomainTypes.Role.WAREHOUSE_STAFF) == null) {
            return;
        }

        loadDataAndForward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (ServletGuards.requireRoles(request, response, DomainTypes.Role.WAREHOUSE_STAFF) == null) {
            return;
        }

        String action = paramOrNull(request, DomainKeys.Param.ACTION);
        ActionHandler handler = postActions.get(action);
        if (handler != null) {
            handler.handle(request);
        }

        loadDataAndForward(request, response);
    }

    private void handleCheckin(HttpServletRequest request) {
        StockBean stock = new StockBean();
        stock.setStockId(DomainValidation.requireId(requiredParam(request, DomainKeys.Param.STOCK_ID), DomainKeys.Param.STOCK_ID));
        stock.setLocationType(requiredParam(request, DomainKeys.Param.LOCATION_TYPE));
        stock.setLocationId(DomainValidation.requireId(requiredParam(request, DomainKeys.Param.LOCATION_ID), DomainKeys.Param.LOCATION_ID));
        stock.setFruitId(DomainValidation.requireId(requiredParam(request, DomainKeys.Param.FRUIT_ID), DomainKeys.Param.FRUIT_ID));

        try {
            int quantity = requiredPositiveIntParam(request, DomainKeys.Param.QUANTITY);
            stock.setQuantity(quantity);

            inventoryWarehouseService.upsertStock(stock);
        } catch (IllegalArgumentException e) {
            reqAttr(request, DomainKeys.Attr.ERROR, e.getMessage());
        }
    }

    private void loadDataAndForward(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<StockBean> allStock = inventoryWarehouseService.getAllStock();
        List<CountryFruitNeedBean> needsByCountry = inventoryWarehouseService.getNeedsByCountry();
        List<CountryFruitStockBean> stockByCountry = inventoryWarehouseService.getStockByCountry();

        reqAttr(request, DomainKeys.Attr.ALL_STOCK, allStock);
        reqAttr(request, DomainKeys.Attr.NEEDS_BY_COUNTRY, needsByCountry);
        reqAttr(request, DomainKeys.Attr.STOCK_BY_COUNTRY, stockByCountry);

        forward(request, response, WebRoutes.Jsp.WAREHOUSE_MAIN);
    }
}
