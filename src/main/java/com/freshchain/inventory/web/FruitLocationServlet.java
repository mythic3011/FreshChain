/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.freshchain.inventory.web;

import com.freshchain.bean.FruitLocationBean;
import com.freshchain.inventory.service.InventoryFruitService;
import com.freshchain.inventory.web.InventoryWebDependencies;
import com.freshchain.shared.web.DomainKeys;
import com.freshchain.shared.web.WebRoutes;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import com.freshchain.shared.web.WebServletSupport;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.ArrayList;

@WebServlet(WebRoutes.Endpoint.FRUIT_LOCATION)
public class FruitLocationServlet extends WebServletSupport {
    private InventoryFruitService inventoryFruitService;

    public void init() {
        InventoryWebDependencies deps = InventoryWebDependencies.from(getServletContext());
        inventoryFruitService = deps.inventoryFruitService();
    }

    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        ArrayList<FruitLocationBean> fruits = new ArrayList<>(inventoryFruitService.getFruitLocations());
        reqAttr(req, DomainKeys.Attr.FRUIT_LOCATIONS, fruits);
        forward(req, res, WebRoutes.Jsp.FRUIT_LOCATION);
    }
}
