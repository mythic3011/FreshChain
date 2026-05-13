package com.freshchain.admin.web;

import com.freshchain.shared.web.DomainKeys;
import com.freshchain.shared.web.RolePolicy;
import com.freshchain.bean.CityBean;
import com.freshchain.bean.CountryBean;
import com.freshchain.bean.ShopBean;
import com.freshchain.bean.UserBean;
import com.freshchain.admin.service.AdminShopService;
import com.freshchain.shared.web.AppMessages;
import com.freshchain.shared.web.ServletGuards;
import com.freshchain.shared.web.WebRoutes;
import com.freshchain.admin.web.AdminWebDependencies;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import com.freshchain.shared.web.WebServletSupport;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

@WebServlet(name = "HandleShopServlet", urlPatterns = {WebRoutes.Endpoint.SHOP})
public class HandleShopServlet extends WebServletSupport {
    private AdminShopService adminShopService;
    private transient Map<String, ShopActionHandler> getActionHandlers;
    private transient Map<String, ShopActionHandler> postActionHandlers;

    @FunctionalInterface
    private interface ShopActionHandler {
        void handle(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException;
    }

    @Override
    public void init() {
        AdminWebDependencies deps = AdminWebDependencies.from(getServletContext());
        adminShopService = deps.adminShopService();
        getActionHandlers = Map.of(
                DomainKeys.Action.DEFAULT, this::handleListView,
                DomainKeys.Action.ADD, this::handleAddView,
                DomainKeys.Action.EDIT, this::handleEditView
        );
        postActionHandlers = Map.of(
                DomainKeys.Action.CREATE, this::handleCreate,
                DomainKeys.Action.UPDATE, this::handleUpdate,
                DomainKeys.Action.DELETE, this::handleDelete
        );
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if (!requireAdmin(req, res)) {
            return;
        }
        String action = paramOrNull(req, DomainKeys.Param.ACTION);
        ShopActionHandler handler = getActionHandlers.getOrDefault(action == null ? DomainKeys.Action.DEFAULT : action, getActionHandlers.get(DomainKeys.Action.DEFAULT));
        handler.handle(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if (!requireAdmin(req, res)) {
            return;
        }
        String action = paramOrNull(req, DomainKeys.Param.ACTION);
        ShopActionHandler handler = postActionHandlers.get(action);
        if (handler == null) {
            res.sendError(HttpServletResponse.SC_BAD_REQUEST, AppMessages.UNSUPPORTED_ACTION);
            return;
        }
        handler.handle(req, res);
    }

    private boolean requireAdmin(HttpServletRequest req, HttpServletResponse res) throws IOException {
        UserBean user = ServletGuards.requireRoles(req, res, RolePolicy.ADMIN_ONLY);
        return user != null;
    }

    private void handleListView(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        ArrayList<ShopBean> shops = new ArrayList<>(adminShopService.getAllShops());
        String search = paramOrNull(req, DomainKeys.Param.SEARCH);
        if (search != null && !search.isEmpty()) {
            ArrayList<ShopBean> filtered = new ArrayList<>();
            String searchLower = search.toLowerCase();
            for (ShopBean s : shops) {
                if (s.getShopId().toLowerCase().contains(searchLower) ||
                        s.getShopName().toLowerCase().contains(searchLower)) {
                    filtered.add(s);
                }
            }
            shops = filtered;
        }

        ArrayList<CityBean> cities = new ArrayList<>(adminShopService.getAllCities());
        ArrayList<CountryBean> countries = new ArrayList<>(adminShopService.getAllCountries());
        HashMap<String, String> cityMap = new HashMap<>();
        HashMap<String, String> countryMap = new HashMap<>();
        HashMap<String, String> cityCountryMap = new HashMap<>();

        for (CityBean city : cities) {
            cityMap.put(city.getCityId(), city.getCityName());
            cityCountryMap.put(city.getCityId(), city.getCountryId());
        }
        for (CountryBean country : countries) {
            countryMap.put(country.getCountryId(), country.getCountryName());
        }

        reqAttr(req, DomainKeys.Attr.SHOPS, shops);
        reqAttr(req, DomainKeys.Attr.CITY_MAP, cityMap);
        reqAttr(req, DomainKeys.Attr.COUNTRY_MAP, countryMap);
        reqAttr(req, DomainKeys.Attr.CITY_COUNTRY_MAP, cityCountryMap);
        forward(req, res, WebRoutes.Jsp.SHOP_MANAGEMENT);
    }

    private void handleAddView(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        ArrayList<CountryBean> countries = new ArrayList<>(adminShopService.getAllCountries());
        reqAttr(req, DomainKeys.Attr.COUNTRIES, countries);
        String countryId = paramOrNull(req, DomainKeys.Param.COUNTRY_ID);
        if (countryId != null && !countryId.isEmpty()) {
            ArrayList<CityBean> cities = new ArrayList<>(adminShopService.getCitiesByCountryId(countryId));
            reqAttr(req, DomainKeys.Attr.CITIES, cities);
            String shopName = paramOrNull(req, DomainKeys.Param.SHOP_NAME);
            if (shopName != null && !shopName.isEmpty()) {
                reqAttr(req, DomainKeys.Attr.SHOP_NAME, shopName);
            }
        }
        forward(req, res, WebRoutes.Jsp.ADD_SHOP);
    }

    private void handleEditView(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String shopId = paramOrNull(req, DomainKeys.Param.ID);
        ShopBean editShop = findShopById(shopId);
        reqAttr(req, DomainKeys.Attr.EDIT_SHOP, editShop);
        reqAttr(req, DomainKeys.Attr.COUNTRIES, adminShopService.getAllCountries());

        String selectedCountryId = paramOrNull(req, DomainKeys.Param.COUNTRY_ID);
        if ((selectedCountryId == null || selectedCountryId.isBlank()) && editShop != null) {
            for (CityBean city : adminShopService.getAllCities()) {
                if (city.getCityId().equals(editShop.getCityId())) {
                    selectedCountryId = city.getCountryId();
                    break;
                }
            }
        }

        reqAttr(req, DomainKeys.Attr.SELECTED_COUNTRY_ID, selectedCountryId);
        reqAttr(req, DomainKeys.Attr.CITIES, adminShopService.getAllCities());
        forward(req, res, WebRoutes.Jsp.EDIT_SHOP);
    }

    private void handleCreate(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String shopName = paramOrNull(req, DomainKeys.Param.SHOP_NAME);
        String countryId = paramOrNull(req, DomainKeys.Param.COUNTRY_ID);
        String cityId = paramOrNull(req, DomainKeys.Param.CITY_ID);

        if (shopName != null && countryId != null && cityId != null) {
            adminShopService.createShop(shopName, cityId);
            redirect(req, res, WebRoutes.Endpoint.SHOP);
            return;
        }

        reqAttr(req, DomainKeys.Attr.ERROR, AppMessages.MISSING_SHOP_CREATE_INFO);
        reqAttr(req, DomainKeys.Attr.COUNTRIES, adminShopService.getAllCountries());
        if (countryId != null && !countryId.isEmpty()) {
            reqAttr(req, DomainKeys.Attr.CITIES, adminShopService.getCitiesByCountryId(countryId));
        }
        forward(req, res, WebRoutes.Jsp.ADD_SHOP);
    }

    private void handleUpdate(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String shopId = paramOrNull(req, DomainKeys.Session.SHOP_ID);
        String shopName = paramOrNull(req, DomainKeys.Param.SHOP_NAME);
        String countryId = paramOrNull(req, DomainKeys.Param.COUNTRY_ID);
        String cityId = paramOrNull(req, DomainKeys.Param.CITY_ID);

        if (shopId != null && shopName != null && countryId != null && cityId != null) {
            adminShopService.updateShop(shopId, shopName, cityId);
            redirect(req, res, WebRoutes.Endpoint.SHOP);
            return;
        }

        reqAttr(req, DomainKeys.Attr.ERROR, AppMessages.MISSING_SHOP_UPDATE_INFO);
        reqAttr(req, DomainKeys.Attr.EDIT_SHOP, findShopById(shopId));
        reqAttr(req, DomainKeys.Attr.COUNTRIES, adminShopService.getAllCountries());
        reqAttr(req, DomainKeys.Attr.CITIES, adminShopService.getAllCities());
        forward(req, res, WebRoutes.Jsp.EDIT_SHOP);
    }

    private void handleDelete(HttpServletRequest req, HttpServletResponse res) throws IOException {
        String shopId = paramOrNull(req, DomainKeys.Param.ID);
        adminShopService.deleteShop(shopId);
        redirect(req, res, WebRoutes.Endpoint.SHOP);
    }

    private ShopBean findShopById(String shopId) {
        return adminShopService.findShopById(shopId).orElse(null);
    }
}
