/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package com.freshchain.inventory.web;

import com.freshchain.shared.web.DomainKeys;
import com.freshchain.shared.web.RolePolicy;
import com.freshchain.bean.StockBean;
import com.freshchain.bean.UserBean;
import com.freshchain.inventory.service.InventoryStockService;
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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.HashSet;

@WebServlet(WebRoutes.Endpoint.OTHER_SHOP_STOCKS)
public class OtherShopStockServlet extends WebServletSupport {
    private InventoryStockService inventoryStockService;

    public void init() throws ServletException {
        InventoryWebDependencies deps = InventoryWebDependencies.from(getServletContext());
        inventoryStockService = deps.inventoryStockService();
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        UserBean user = ServletGuards.requireRoles(request, response, RolePolicy.STORE_ONLY);
        if (user == null) {
            return;
        }
        sessionAttr(request, DomainKeys.Session.SHOP_ID, user.getStore_id());

        String currentShopId = user.getStore_id();

        String cityId = inventoryStockService.getCityIdByShopId(currentShopId);

        ArrayList<StockBean> stockList = new ArrayList<>(
                inventoryStockService.getStocksFromOtherShopsInCity(cityId, currentShopId)
        );

        Map<String, List<StockBean>> groupedByShop = new LinkedHashMap<>(inventoryStockService.groupByShop(stockList));

        int totalShops = groupedByShop.size();
        int totalItems = stockList.size();
        HashSet<String> uniqueFruits = new HashSet<>();
        for (StockBean stock : stockList) {
            uniqueFruits.add(stock.getFruitId());
        }

        reqAttr(request, DomainKeys.Attr.STOCK_LIST, stockList);
        reqAttr(request, DomainKeys.Attr.GROUPED_BY_SHOP, groupedByShop);
        reqAttr(request, DomainKeys.Attr.TOTAL_SHOPS, totalShops);
        reqAttr(request, DomainKeys.Attr.TOTAL_ITEMS, totalItems);
        reqAttr(request, DomainKeys.Attr.TOTAL_FRUITS, uniqueFruits.size());
        reqAttr(request, DomainKeys.Attr.CITY_ID, cityId);
        forward(request, response, WebRoutes.Jsp.VIEW_OTHER_SHOP_STOCKS);
    }
}
