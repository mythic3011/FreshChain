package com.freshchain.admin.web;

import com.freshchain.shared.web.DomainKeys;
import com.freshchain.shared.web.AppMessages;
import com.freshchain.bean.CityBean;
import com.freshchain.bean.CountryBean;
import com.freshchain.bean.WarehouseBean;
import com.freshchain.admin.service.AdminWarehouseService;
import com.freshchain.admin.web.AdminWebDependencies;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import com.freshchain.shared.web.WebServletSupport;
import com.freshchain.shared.web.WebRoutes;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;

@WebServlet(name = "HandleWarehouseServlet", urlPatterns = {WebRoutes.Endpoint.WAREHOUSE})
public class HandleWarehouseServlet extends WebServletSupport {
    private AdminWarehouseService adminWarehouseService;

    @Override
    public void init() {
        AdminWebDependencies deps = AdminWebDependencies.from(getServletContext());
        adminWarehouseService = deps.adminWarehouseService();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String action = paramOrNull(req, DomainKeys.Param.ACTION);
        String isCentralParam = paramOrNull(req, "isCentral");

        if (action == null) {
            ArrayList<WarehouseBean> warehouses = new ArrayList<>(adminWarehouseService.getAllWarehouses());
            ArrayList<CityBean> cities = new ArrayList<>(adminWarehouseService.getAllCities());
            ArrayList<CountryBean> countries = new ArrayList<>(adminWarehouseService.getAllCountries());
            HashMap<String, String> cityMap = new HashMap<>();
            HashMap<String, String> countryMap = new HashMap<>();
            HashMap<String, String> cityToCountryMap = new HashMap<>();
            for (CityBean city : cities) {
                cityMap.put(city.getCityId(), city.getCityName());
                if (city.getCountryId() != null) {
                    cityToCountryMap.put(city.getCityId(), city.getCountryId());
                }
            }
            for (CountryBean country : countries) {
                countryMap.put(country.getCountryId(), country.getCountryName());
            }
            for (WarehouseBean w : warehouses) {
                if (w.getCountryId() == null || w.getCountryId().isEmpty()) {
                    String cityId = w.getCityId();
                    if (cityId != null && cityToCountryMap.containsKey(cityId)) {
                        w.setCountryId(cityToCountryMap.get(cityId));
                    }
                }
            }
            if (isCentralParam != null && !isCentralParam.isEmpty()) {
                boolean isCentral = Boolean.parseBoolean(isCentralParam);
                ArrayList<WarehouseBean> filteredWarehouses = new ArrayList<>();
                for (WarehouseBean w : warehouses) {
                    if (w.isCentral() == isCentral) {
                        filteredWarehouses.add(w);
                    }
                }
                warehouses = filteredWarehouses;
            }

            String search = paramOrNull(req, DomainKeys.Param.SEARCH);
            if (search != null && !search.isEmpty()) {
                ArrayList<WarehouseBean> filtered = new ArrayList<>();
                String searchLower = search.toLowerCase();
                for (WarehouseBean w : warehouses) {
                    if (w.getWarehouseId().toLowerCase().contains(searchLower) ||
                            w.getWarehouseName().toLowerCase().contains(searchLower)) {
                        filtered.add(w);
                    }
                }
                warehouses = filtered;
            }

            reqAttr(req, "warehouses", warehouses);
            reqAttr(req, DomainKeys.Attr.CITY_MAP, cityMap);
            reqAttr(req, DomainKeys.Attr.COUNTRY_MAP, countryMap);
            forward(req, res, WebRoutes.Jsp.WAREHOUSE_MANAGEMENT);
        } else if (action.equals("add")) {
            ArrayList<CountryBean> countries = new ArrayList<>(adminWarehouseService.getAllCountries());
            reqAttr(req, DomainKeys.Attr.COUNTRIES, countries);
            String countryId = paramOrNull(req, DomainKeys.Param.COUNTRY_ID);
            if (countryId != null && !countryId.isEmpty()) {
                ArrayList<CityBean> cities = new ArrayList<>(adminWarehouseService.getCitiesByCountryId(countryId));
                reqAttr(req, DomainKeys.Attr.CITIES, cities);
                String warehouseName = paramOrNull(req, "warehouseName");
                if (warehouseName != null && !warehouseName.isEmpty()) {
                    reqAttr(req, "warehouseName", warehouseName);
                }
            }
            forward(req, res, WebRoutes.Jsp.ADD_WAREHOUSE);
        } else if (action.equals("create")) {
            reqAttr(req, DomainKeys.Attr.ERROR, "Invalid request method for creating a warehouse. Please use the form to submit.");
            ArrayList<CountryBean> countries = new ArrayList<>(adminWarehouseService.getAllCountries());
            reqAttr(req, DomainKeys.Attr.COUNTRIES, countries);
            forward(req, res, WebRoutes.Jsp.ADD_WAREHOUSE);
        } else if (action.equals("edit")) {
            String warehouseId = paramOrNull(req, DomainKeys.Param.ID);
            WarehouseBean warehouse = adminWarehouseService.findWarehouseById(warehouseId).orElse(null);
            reqAttr(req, "editWarehouse", warehouse);
            ArrayList<CountryBean> countries = new ArrayList<>(adminWarehouseService.getAllCountries());
            reqAttr(req, DomainKeys.Attr.COUNTRIES, countries);
            ArrayList<CityBean> cities = new ArrayList<>(adminWarehouseService.getAllCities());
            reqAttr(req, DomainKeys.Attr.CITIES, cities);
            forward(req, res, WebRoutes.Jsp.EDIT_WAREHOUSE);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String action = paramOrNull(req, DomainKeys.Param.ACTION);

        if (action.equals("create")) {
            String warehouseName = paramOrNull(req, "warehouseName");
            String countryId = paramOrNull(req, DomainKeys.Param.COUNTRY_ID);
            String cityId = paramOrNull(req, DomainKeys.Param.CITY_ID);
            String isCentralParam = paramOrNull(req, "isCentral");

            if (warehouseName != null && countryId != null && cityId != null && isCentralParam != null) {
                adminWarehouseService.createWarehouse(warehouseName, countryId, cityId, Boolean.parseBoolean(isCentralParam));
                redirect(req, res, "/warehouse");
            } else {
                reqAttr(req, DomainKeys.Attr.ERROR, AppMessages.MISSING_WAREHOUSE_CREATE_INFO);
                ArrayList<CountryBean> countries = new ArrayList<>(adminWarehouseService.getAllCountries());
                reqAttr(req, DomainKeys.Attr.COUNTRIES, countries);
                if (countryId != null && !countryId.isEmpty()) {
                    ArrayList<CityBean> cities = new ArrayList<>(adminWarehouseService.getCitiesByCountryId(countryId));
                    reqAttr(req, DomainKeys.Attr.CITIES, cities);
                }
                forward(req, res, WebRoutes.Jsp.ADD_WAREHOUSE);
            }
        } else if (action.equals("update")) {
            String warehouseId = paramOrNull(req, "warehouseId");
            String warehouseName = paramOrNull(req, "warehouseName");
            String countryId = paramOrNull(req, DomainKeys.Param.COUNTRY_ID);
            String cityId = paramOrNull(req, DomainKeys.Param.CITY_ID);
            String isCentralParam = paramOrNull(req, "isCentral");

            if (warehouseId != null && warehouseName != null && countryId != null && cityId != null && isCentralParam != null) {
                adminWarehouseService.updateWarehouse(warehouseId, warehouseName, countryId, cityId, Boolean.parseBoolean(isCentralParam));
                redirect(req, res, "/warehouse");
            } else {
                reqAttr(req, DomainKeys.Attr.ERROR, AppMessages.MISSING_WAREHOUSE_UPDATE_INFO);
                WarehouseBean warehouse = adminWarehouseService.findWarehouseById(warehouseId).orElse(null);
                reqAttr(req, "editWarehouse", warehouse);
                ArrayList<CountryBean> countries = new ArrayList<>(adminWarehouseService.getAllCountries());
                reqAttr(req, DomainKeys.Attr.COUNTRIES, countries);
                ArrayList<CityBean> cities = new ArrayList<>(adminWarehouseService.getAllCities());
                reqAttr(req, DomainKeys.Attr.CITIES, cities);
                forward(req, res, WebRoutes.Jsp.EDIT_WAREHOUSE);
            }
        } else if (action.equals("delete")) {
            String warehouseId = paramOrNull(req, DomainKeys.Param.ID);
            adminWarehouseService.deleteWarehouse(warehouseId);
            redirect(req, res, "/warehouse");
        }
    }
}
