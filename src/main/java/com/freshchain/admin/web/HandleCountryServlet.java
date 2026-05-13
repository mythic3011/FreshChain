package com.freshchain.admin.web;

import com.freshchain.shared.web.DomainKeys;
import com.freshchain.shared.web.AppMessages;
import com.freshchain.shared.web.RolePolicy;
import com.freshchain.bean.CountryBean;
import com.freshchain.admin.service.AdminCountryService;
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
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

@WebServlet(name = "HandleCountryServlet", urlPatterns = {WebRoutes.Endpoint.COUNTRY})
public class HandleCountryServlet extends WebServletSupport {
    @FunctionalInterface
    private interface ActionHandler {
        void handle(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException;
    }

    private AdminCountryService adminCountryService;

    @Override
    public void init() {
        AdminWebDependencies deps = AdminWebDependencies.from(getServletContext());
        adminCountryService = deps.adminCountryService();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if (!ensureAdmin(req, res)) {
            return;
        }
        Map<String, ActionHandler> handlers = new LinkedHashMap<>();
        handlers.put(DomainKeys.Action.ADD, this::showAddPage);
        handlers.put(DomainKeys.Action.EDIT, this::showEditPage);
        dispatch(paramOrNull(req, DomainKeys.Param.ACTION), handlers, this::listCountries, req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if (!ensureAdmin(req, res)) {
            return;
        }
        Map<String, ActionHandler> handlers = new LinkedHashMap<>();
        handlers.put(DomainKeys.Action.CREATE, this::createCountry);
        handlers.put(DomainKeys.Action.UPDATE, this::updateCountry);
        handlers.put(DomainKeys.Action.DELETE, this::deleteCountry);
        dispatch(paramOrNull(req, DomainKeys.Param.ACTION), handlers, null, req, res);
        redirect(req, res, WebRoutes.Endpoint.COUNTRY);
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

    private void showAddPage(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        forward(req, res, WebRoutes.Jsp.ADD_COUNTRY);
    }

    private void showEditPage(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String countryId = paramOrNull(req, DomainKeys.Param.ID);
        CountryBean country = adminCountryService.findCountryById(countryId);
        reqAttr(req, "editCountry", country);
        forward(req, res, WebRoutes.Jsp.EDIT_COUNTRY);
    }

    private void createCountry(HttpServletRequest req, HttpServletResponse res) {
        String countryName = paramOrNull(req, DomainKeys.Param.COUNTRY_NAME);
        adminCountryService.createCountry(countryName);
    }

    private void updateCountry(HttpServletRequest req, HttpServletResponse res) {
        String countryName = paramOrNull(req, DomainKeys.Param.COUNTRY_NAME);
        String countryId = paramOrNull(req, DomainKeys.Param.COUNTRY_ID);
        adminCountryService.updateCountry(countryId, countryName);
    }

    private void deleteCountry(HttpServletRequest req, HttpServletResponse res) {
        String countryId = paramOrNull(req, DomainKeys.Param.ID);
        adminCountryService.deleteCountry(countryId);
    }

    private void listCountries(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        ArrayList<CountryBean> countries = new ArrayList<>(adminCountryService.getAllCountries());
        String search = paramOrNull(req, DomainKeys.Param.SEARCH);
        if (search != null && !search.isEmpty()) {
            countries = countries.stream().filter(c -> c.getCountryId().toLowerCase().contains(search.toLowerCase()) || c.getCountryName().toLowerCase().contains(search.toLowerCase())).collect(Collectors.toCollection(ArrayList::new));
        }
        reqAttr(req, DomainKeys.Attr.COUNTRIES, countries);
        forward(req, res, WebRoutes.Jsp.COUNTRY_MANAGEMENT);
    }
}
