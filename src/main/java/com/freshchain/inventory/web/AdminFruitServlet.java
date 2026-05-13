/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.freshchain.inventory.web;

import com.freshchain.shared.web.DomainKeys;
import com.freshchain.shared.web.RolePolicy;
/**
 * @author denys
 */

import com.freshchain.bean.CityBean;
import com.freshchain.bean.CountryBean;
import com.freshchain.bean.FruitBean;
import com.freshchain.inventory.service.InventoryFruitService;
import com.freshchain.shared.web.AppMessages;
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
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

@WebServlet(name = "AdminFruitServlet", urlPatterns = {WebRoutes.Endpoint.ADMIN_FRUIT})
public class AdminFruitServlet extends WebServletSupport {
    @FunctionalInterface
    private interface ActionHandler {
        void handle(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException;
    }

    private InventoryFruitService inventoryFruitService;

    @Override
    public void init() {
        InventoryWebDependencies deps = InventoryWebDependencies.from(getServletContext());
        inventoryFruitService = deps.inventoryFruitService();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if (!ensureAdmin(req, res)) {
            return;
        }
        Map<String, ActionHandler> handlers = new LinkedHashMap<>();
        handlers.put(DomainKeys.Action.SELECT_COUNTRY, this::handleSelectCountry);
        handlers.put(DomainKeys.Action.EDIT, this::handleEdit);
        handlers.put(DomainKeys.Action.DELETE, this::rejectDeleteOnGet);
        handlers.put(DomainKeys.Action.FILTER, this::handleFilter);
        dispatch(paramOrNull(req, DomainKeys.Param.ACTION), handlers, this::handleList, req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if (!ensureAdmin(req, res)) {
            return;
        }
        Map<String, ActionHandler> handlers = new LinkedHashMap<>();
        handlers.put(DomainKeys.Action.DELETE, this::handleDeletePost);
        dispatch(paramOrNull(req, DomainKeys.Param.ACTION), handlers, this::handleCreateOrUpdateFruit, req, res);
    }

    private boolean ensureAdmin(HttpServletRequest req, HttpServletResponse res) throws IOException {
        return ServletGuards.requireRoles(req, res, RolePolicy.ADMIN_ONLY) != null;
    }

    private void dispatch(String action, Map<String, ActionHandler> handlers, ActionHandler fallback, HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        ActionHandler handler = action == null ? fallback : handlers.get(action);
        if (handler != null) {
            handler.handle(req, res);
            return;
        }
        res.sendError(HttpServletResponse.SC_BAD_REQUEST, AppMessages.UNSUPPORTED_ACTION_DOT);
    }

    private void handleList(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        listFruits(req, res, paramOrNull(req, DomainKeys.Param.FILTER_COUNTRY_ID));
    }

    private void handleSelectCountry(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String sourceCountryId = paramOrNull(req, DomainKeys.Param.SOURCE_COUNTRY_ID);
        if (sourceCountryId != null && !sourceCountryId.isEmpty()) {
            ArrayList<CityBean> cic = new ArrayList<>(inventoryFruitService.getCitiesByCountryId(sourceCountryId));
            reqAttr(req, DomainKeys.Attr.CITIES_IN_COUNTRY, cic);
        }

        FruitBean cFruit = new FruitBean();
        String fruitId = paramOrNull(req, DomainKeys.Param.FRUIT_ID);
        if (fruitId != null && !fruitId.isEmpty()) {
            ArrayList<FruitBean> fruitList = new ArrayList<>(inventoryFruitService.getAllFruits());
            for (FruitBean f : fruitList) {
                if (f.getFruitId().equals(fruitId)) {
                    cFruit = f;
                    break;
                }
            }
        }

        String fruitName = paramOrNull(req, DomainKeys.Param.FRUIT_NAME);
        if (fruitName != null && !fruitName.isEmpty()) {
            cFruit.setFruitName(fruitName);
        }

        if (sourceCountryId != null && !sourceCountryId.isEmpty()) {
            ArrayList<CityBean> citiesInCountry = new ArrayList<>(inventoryFruitService.getCitiesByCountryId(sourceCountryId));
            if (!citiesInCountry.isEmpty()) {
                cFruit.setSourceCityId(citiesInCountry.get(0).getCityId());
            }
        }

        reqAttr(req, DomainKeys.Attr.EDIT_FRUIT, cFruit);
        reqAttr(req, DomainKeys.Attr.SELECTED_COUNTRY_ID, sourceCountryId);
        listFruits(req, res, paramOrNull(req, DomainKeys.Param.FILTER_COUNTRY_ID));
    }

    private void handleEdit(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String fruitId = paramOrNull(req, DomainKeys.Param.ID);
        String filterCountryId = paramOrNull(req, DomainKeys.Param.FILTER_COUNTRY_ID);
        FruitBean fruit = inventoryFruitService.findFruitById(fruitId).orElse(null);
        reqAttr(req, DomainKeys.Attr.EDIT_FRUIT, fruit);

        if (fruit != null && fruit.getSourceCityId() != null) {
            Map<String, String> cityCountryMap = new HashMap<>();
            ArrayList<CityBean> cities = new ArrayList<>(inventoryFruitService.getAllCities());
            for (CityBean city : cities) {
                cityCountryMap.put(city.getCityId(), city.getCountryId());
            }

            if (cityCountryMap.containsKey(fruit.getSourceCityId())) {
                String countryId = cityCountryMap.get(fruit.getSourceCityId());
                ArrayList<CityBean> citiesInCountry = new ArrayList<>(inventoryFruitService.getCitiesByCountryId(countryId));
                reqAttr(req, DomainKeys.Attr.CITIES_IN_COUNTRY, citiesInCountry);
            }
        }

        listFruits(req, res, filterCountryId);
    }

    private void rejectDeleteOnGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED, AppMessages.UNSUPPORTED_ACTION_POST_DELETE);
    }

    private void handleFilter(HttpServletRequest req, HttpServletResponse res) throws IOException {
        String filterCountryId = paramOrNull(req, DomainKeys.Param.COUNTRY_ID);
        String searchQuery = paramOrNull(req, DomainKeys.Param.SEARCH_QUERY);
        redirect(req, res, buildRedirectUrl(filterCountryId, searchQuery));
    }

    private void handleDeletePost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        String fruitId = paramOrNull(req, DomainKeys.Param.ID);
        inventoryFruitService.deleteFruit(fruitId);
        redirect(req, res, buildRedirectUrl(paramOrNull(req, DomainKeys.Param.FILTER_COUNTRY_ID), paramOrNull(req, DomainKeys.Param.SEARCH_QUERY)));
    }

    private void handleCreateOrUpdateFruit(HttpServletRequest req, HttpServletResponse res) throws IOException {
        String fruitName = paramOrNull(req, DomainKeys.Param.FRUIT_NAME);
        String sourceCityId = paramOrNull(req, DomainKeys.Param.SOURCE_CITY_ID);

        if (sourceCityId == null || sourceCityId.isEmpty()) {
            String sourceCountryId = paramOrNull(req, DomainKeys.Param.SOURCE_COUNTRY_ID);
            ArrayList<CityBean> citiesInCountry = new ArrayList<>(inventoryFruitService.getCitiesByCountryId(sourceCountryId));
            if (!citiesInCountry.isEmpty()) {
                sourceCityId = citiesInCountry.get(0).getCityId();
            }
        }

        if (paramOrNull(req, DomainKeys.Param.IS_EDIT) == null) {
            inventoryFruitService.createFruit(fruitName, sourceCityId);
        } else {
            inventoryFruitService.updateFruit(paramOrNull(req, DomainKeys.Param.FRUIT_ID), fruitName, sourceCityId);
        }

        redirect(req, res, buildRedirectUrl(paramOrNull(req, DomainKeys.Param.FILTER_COUNTRY_ID), paramOrNull(req, DomainKeys.Param.SEARCH_QUERY)));
    }

    private void listFruits(HttpServletRequest req, HttpServletResponse res, String filterCountryId) throws ServletException, IOException {
        ArrayList<FruitBean> allFruits = new ArrayList<>(inventoryFruitService.getAllFruits());
        ArrayList<CountryBean> countries = new ArrayList<>(inventoryFruitService.getAllCountries());
        ArrayList<CityBean> cities = new ArrayList<>(inventoryFruitService.getAllCities());

        String query = paramOrNull(req, DomainKeys.Param.SEARCH_QUERY);

        Map<String, String> countryMap = new HashMap<>();
        for (int i = 0; i < countries.size(); i++) {
            CountryBean country = countries.get(i);
            countryMap.put(country.getCountryId(), country.getCountryName());
        }

        Map<String, String> cityMap = new HashMap<>();
        Map<String, String> cityCountryMap = new HashMap<>();
        for (CityBean city : cities) {
            cityMap.put(city.getCityId(), city.getCityName());
            cityCountryMap.put(city.getCityId(), city.getCountryId());
        }

        ArrayList<FruitBean> list = new ArrayList<>();

        for (int i = 0; i < allFruits.size(); i++) {
            FruitBean fruit = allFruits.get(i);
            boolean matchesCountry = true;
            boolean matcheQury = true;

            if (filterCountryId != null && !filterCountryId.isEmpty()) {
                String cityId = fruit.getSourceCityId();
                if (cityId != null && cityCountryMap.containsKey(cityId)) {
                    String fruitCountryId = cityCountryMap.get(cityId);
                    matchesCountry = fruitCountryId.equals(filterCountryId);
                } else {
                    matchesCountry = false;
                }
            }

            if (query != null && !query.isEmpty()) {
                query = query.toLowerCase();
                String fruitId = fruit.getFruitId().toLowerCase();
                String fruitName = fruit.getFruitName().toLowerCase();
                String cityName = cityMap.getOrDefault(fruit.getSourceCityId(), "").toLowerCase();
                String countryId = cityCountryMap.getOrDefault(fruit.getSourceCityId(), "");
                String countryName = countryMap.getOrDefault(countryId, "").toLowerCase();

                matcheQury = fruitId.contains(query) || fruitName.contains(query) || cityName.contains(query) || countryName.contains(query);
            }

            if (matchesCountry && matcheQury) {
                list.add(fruit);
            }
        }
        if (filterCountryId != null && !filterCountryId.isEmpty()) {
            reqAttr(req, DomainKeys.Attr.FILTER_COUNTRY_ID, filterCountryId);
        }

        reqAttr(req, DomainKeys.Attr.FRUITS, list);
        reqAttr(req, DomainKeys.Attr.COUNTRY_MAP, countryMap);
        reqAttr(req, DomainKeys.Attr.CITY_MAP, cityMap);
        reqAttr(req, DomainKeys.Attr.CITY_COUNTRY_MAP, cityCountryMap);
        String sCId = paramOrNull(req, DomainKeys.Param.SOURCE_COUNTRY_ID);
        if (sCId != null && !sCId.isEmpty()) {
            reqAttr(req, DomainKeys.Attr.SELECTED_COUNTRY_ID, sCId);
            if (reqAttr(req, DomainKeys.Attr.CITIES_IN_COUNTRY, Object.class).orElse(null) == null) {
                ArrayList<CityBean> citiesInCountry = new ArrayList<>(inventoryFruitService.getCitiesByCountryId(sCId));
                reqAttr(req, DomainKeys.Attr.CITIES_IN_COUNTRY, citiesInCountry);
                if (reqAttr(req, DomainKeys.Attr.EDIT_FRUIT, Object.class).orElse(null) == null) {
                    FruitBean tF = new FruitBean();
                    String fruitName = paramOrNull(req, DomainKeys.Param.FRUIT_NAME);
                    if (fruitName != null && !fruitName.isEmpty()) {
                        tF.setFruitName(fruitName);
                    }
                    if (citiesInCountry != null && !citiesInCountry.isEmpty()) {
                        tF.setSourceCityId(citiesInCountry.get(0).getCityId());
                    }

                    reqAttr(req, DomainKeys.Attr.EDIT_FRUIT, tF);
                }
            }
        }

        reqAttr(req, DomainKeys.Attr.TOTAL_FILTERED_FRUITS, list.size());
        forward(req, res, WebRoutes.Jsp.ADMIN_FRUIT);
    }

    private String buildRedirectUrl(String countryId, String query) {
        StringBuilder redirectUrl = new StringBuilder(WebRoutes.Endpoint.ADMIN_FRUIT);
        boolean hasQuery = false;

        if (countryId != null && !countryId.isEmpty()) {
            try {
                redirectUrl.append("?filterCountryId=").append(java.net.URLEncoder.encode(countryId, "UTF-8"));
            } catch (java.io.UnsupportedEncodingException e) {
                redirectUrl.append("?filterCountryId=").append(countryId);
            }
            hasQuery = true;
        }

        if (query != null && !query.isEmpty()) {
            try {
                redirectUrl.append(hasQuery ? "&" : "?").append("searchQuery=").append(java.net.URLEncoder.encode(query, "UTF-8"));
            } catch (java.io.UnsupportedEncodingException e) {
                redirectUrl.append(hasQuery ? "&" : "?").append("searchQuery=").append(query);
            }
        }
        return redirectUrl.toString();
    }
}
