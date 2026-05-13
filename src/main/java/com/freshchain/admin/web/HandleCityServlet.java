package com.freshchain.admin.web;

import com.freshchain.shared.web.DomainTypes;
import com.freshchain.shared.web.DomainKeys;
import com.freshchain.shared.web.AppMessages;
import com.freshchain.shared.web.RolePolicy;
import com.freshchain.bean.CityBean;
import com.freshchain.bean.CountryBean;
import com.freshchain.admin.service.AdminCityService;
import com.freshchain.shared.web.ServletGuards;
import com.freshchain.shared.web.WebRoutes;
import com.freshchain.shared.web.ActionDispatcher;
import com.freshchain.admin.web.AdminWebDependencies;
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
import java.util.stream.Collectors;

@WebServlet(name = "HandleCityServlet", urlPatterns = {WebRoutes.Endpoint.CITY})
public class HandleCityServlet extends WebServletSupport {
    @FunctionalInterface
    private interface ActionHandler {
        void handle(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException;
    }

    private AdminCityService adminCityService;

    @Override
    public void init() {
        AdminWebDependencies deps = AdminWebDependencies.from(getServletContext());
        adminCityService = deps.adminCityService();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if (!ensureAdmin(req, res)) {
            return;
        }
        Map<String, ActionHandler> handlers = new LinkedHashMap<>();
        handlers.put(DomainKeys.Action.ADD, this::showAddPage);
        handlers.put(DomainKeys.Action.EDIT, this::showEditPage);
        dispatch(paramOrNull(req, DomainKeys.Param.ACTION), handlers, this::listCities, req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if (!ensureAdmin(req, res)) {
            return;
        }
        Map<String, ActionHandler> handlers = new LinkedHashMap<>();
        handlers.put(DomainKeys.Action.SELECT_COUNTRY, this::selectCountryForCreate);
        handlers.put(DomainKeys.Action.CREATE_CITY, this::createCity);
        handlers.put(DomainKeys.Action.SELECT_COUNTRY_EDIT, this::selectCountryForEdit);
        handlers.put(DomainKeys.Action.UPDATE_CITY, this::updateCity);
        handlers.put(DomainKeys.Action.DELETE, this::deleteCity);
        dispatch(paramOrNull(req, DomainKeys.Param.ACTION), handlers, null, req, res);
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

    private void listCities(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String countryId = paramOrNull(req, DomainKeys.Param.COUNTRY_ID);
        ArrayList<CountryBean> countries = new ArrayList<>(adminCityService.getAllCountries());
        ArrayList<CityBean> cities;

        if (countryId != null && !countryId.isEmpty()) {
            cities = new ArrayList<>(adminCityService.getCitiesByCountryId(countryId));
        reqAttr(req, DomainKeys.Attr.FILTER_COUNTRY_ID, countryId);
        } else {
            cities = new ArrayList<>(adminCityService.getAllCities());
        }

        String search = paramOrNull(req, DomainKeys.Param.SEARCH);
        if (search != null && !search.isEmpty()) {
            final String searchLower = search.toLowerCase();
            cities = cities.stream().filter(c -> c.getCityId().toLowerCase().contains(searchLower) || c.getCityName().toLowerCase().contains(searchLower)).collect(Collectors.toCollection(ArrayList::new));
        }

        HashMap<String, String> countryMap = new HashMap<>();
        for (CountryBean country : countries) {
            countryMap.put(country.getCountryId(), country.getCountryName());
        }

        reqAttr(req, DomainKeys.Attr.CITIES, cities);
        reqAttr(req, DomainKeys.Attr.COUNTRY_MAP, countryMap);
        forward(req, res, WebRoutes.Jsp.CITY_MANAGEMENT);
    }

    private void showAddPage(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        ArrayList<CountryBean> countries = new ArrayList<>(adminCityService.getAllCountries());
        reqAttr(req, DomainKeys.Attr.COUNTRIES, countries);
        forward(req, res, WebRoutes.Jsp.ADD_CITY);
    }

    private void showEditPage(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String cityId = paramOrNull(req, DomainKeys.Param.ID);
        CityBean city = adminCityService.findCityById(cityId).orElse(null);
        reqAttr(req, DomainKeys.Attr.EDIT_CITY, city);
        ArrayList<CountryBean> countries = new ArrayList<>(adminCityService.getAllCountries());
        reqAttr(req, DomainKeys.Attr.COUNTRIES, countries);
        forward(req, res, WebRoutes.Jsp.EDIT_CITY);
    }

    private void selectCountryForCreate(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String countryId = paramOrNull(req, DomainKeys.Param.COUNTRY_ID);
        sessionAttr(req, DomainKeys.Session.NEW_CITY_COUNTRY_ID, countryId);
        reqAttr(req, DomainKeys.Attr.STEP, DomainTypes.FlowStep.CITY_DETAILS);
        forward(req, res, WebRoutes.Jsp.ADD_CITY);
    }

    private void createCity(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String countryId = paramOrNull(req, DomainKeys.Param.COUNTRY_ID);
        if (countryId == null || countryId.isEmpty()) {
            countryId = sessionAttr(req, DomainKeys.Session.NEW_CITY_COUNTRY_ID, String.class).orElse(null);
        }
        String cityName = paramOrNull(req, DomainKeys.Param.CITY_NAME);

        if (countryId != null && cityName != null) {
            String baseId = cityName.length() >= 3 ? cityName.substring(0, 3).toUpperCase() : cityName.toUpperCase();
            adminCityService.createCity(cityName, countryId);
            removeSessionAttr(req, DomainKeys.Session.NEW_CITY_COUNTRY_ID);
            redirect(req, res, WebRoutes.Endpoint.CITY);
        } else {
            reqAttr(req, DomainKeys.Attr.ERROR, AppMessages.MISSING_CITY_CREATE_INFO);
            reqAttr(req, DomainKeys.Attr.STEP, DomainTypes.FlowStep.CITY_DETAILS);
            forward(req, res, WebRoutes.Jsp.ADD_CITY);
        }
    }

    private void selectCountryForEdit(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String cityId = paramOrNull(req, DomainKeys.Param.CITY_ID);
        String cityName = paramOrNull(req, DomainKeys.Param.CITY_NAME);
        String countryId = paramOrNull(req, DomainKeys.Param.COUNTRY_ID);
        sessionAttr(req, DomainKeys.Session.EDIT_CITY_ID, cityId);
        sessionAttr(req, DomainKeys.Session.EDIT_CITY_NAME, cityName);
        sessionAttr(req, DomainKeys.Session.EDIT_CITY_COUNTRY_ID, countryId);
        reqAttr(req, DomainKeys.Attr.STEP, DomainTypes.FlowStep.CITY_DETAILS);
        forward(req, res, WebRoutes.Jsp.EDIT_CITY);
    }

    private void updateCity(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String cityId = paramOrNull(req, DomainKeys.Param.CITY_ID);
        if (cityId == null || cityId.isEmpty()) {
            cityId = sessionAttr(req, DomainKeys.Session.EDIT_CITY_ID, String.class).orElse(null);
        }
        String cityName = paramOrNull(req, DomainKeys.Param.CITY_NAME);
        String countryId = paramOrNull(req, DomainKeys.Param.COUNTRY_ID);
        if (countryId == null || countryId.isEmpty()) {
            countryId = sessionAttr(req, DomainKeys.Session.EDIT_CITY_COUNTRY_ID, String.class).orElse(null);
        }

        if (cityId != null && cityName != null && countryId != null) {
            adminCityService.updateCity(cityId, cityName, countryId);
            removeSessionAttr(req, DomainKeys.Session.EDIT_CITY_ID);
            removeSessionAttr(req, DomainKeys.Session.EDIT_CITY_NAME);
            removeSessionAttr(req, DomainKeys.Session.EDIT_CITY_COUNTRY_ID);
            redirect(req, res, WebRoutes.Endpoint.CITY);
        } else {
            reqAttr(req, DomainKeys.Attr.ERROR, AppMessages.MISSING_CITY_UPDATE_INFO);
            reqAttr(req, DomainKeys.Attr.STEP, DomainTypes.FlowStep.CITY_DETAILS);
            forward(req, res, WebRoutes.Jsp.EDIT_CITY);
        }
    }

    private void deleteCity(HttpServletRequest req, HttpServletResponse res) throws IOException {
        String cityId = paramOrNull(req, DomainKeys.Param.ID);
        adminCityService.deleteCity(cityId);
        redirect(req, res, WebRoutes.Endpoint.CITY);
    }
}
