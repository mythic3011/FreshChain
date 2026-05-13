package com.freshchain.admin.web;

import com.freshchain.shared.web.DomainTypes;
import com.freshchain.shared.web.DomainKeys;
import com.freshchain.shared.web.AppMessages;
import com.freshchain.shared.web.RolePolicy;
import com.freshchain.bean.*;
import com.freshchain.admin.service.AdminUserService;
import com.freshchain.shared.web.ServletGuards;
import com.freshchain.shared.web.WebRoutes;
import com.freshchain.shared.web.ActionDispatcher;
import com.freshchain.admin.web.AdminWebDependencies;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import com.freshchain.shared.web.WebServletSupport;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

@WebServlet(name = "UserManagementServlet", urlPatterns = {WebRoutes.Endpoint.USER})
public class UserManagementServlet extends WebServletSupport {
    @FunctionalInterface
    private interface ActionHandler {
        void handle(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException;
    }

    private AdminUserService adminUserService;

    public void init() {
        AdminWebDependencies deps = AdminWebDependencies.from(getServletContext());
        adminUserService = deps.adminUserService();
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!ensureAdmin(request, response)) {
            return;
        }
        Map<String, ActionHandler> handlers = new LinkedHashMap<>();
        handlers.put(DomainKeys.Action.ADD, this::showAddUserPage);
        handlers.put(DomainKeys.Action.EDIT, this::showEditUserPage);
        dispatch(paramOrNull(request, DomainKeys.Param.ACTION), handlers, this::showUserList, request, response);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!ensureAdmin(request, response)) {
            return;
        }
        Map<String, ActionHandler> handlers = new LinkedHashMap<>();
        handlers.put(DomainKeys.Action.DELETE, this::deleteUser);
        handlers.put("selectRole", this::selectRoleForCreate);
        handlers.put(DomainKeys.Action.SELECT_COUNTRY, this::selectCountryForCreate);
        handlers.put("selectCity", this::selectCityForCreate);
        handlers.put("createUser", this::createUser);
        handlers.put("selectRole-edit", this::selectRoleForEdit);
        handlers.put(DomainKeys.Action.SELECT_COUNTRY_EDIT, this::selectCountryForEdit);
        handlers.put("selectCity-edit", this::selectCityForEdit);
        handlers.put("updateUser", this::updateUser);
        dispatch(paramOrNull(request, DomainKeys.Param.ACTION), handlers, null, request, response);
    }

    private boolean ensureAdmin(HttpServletRequest request, HttpServletResponse response) throws IOException {
        return ServletGuards.requireRoles(request, response, RolePolicy.ADMIN_ONLY) != null;
    }

    private void dispatch(String action, Map<String, ActionHandler> handlers, ActionHandler fallback,
                          HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        ActionHandler handler = action == null ? fallback : handlers.get(action);
        if (handler != null) {
            handler.handle(request, response);
            return;
        }
        response.sendError(HttpServletResponse.SC_BAD_REQUEST, AppMessages.UNSUPPORTED_ACTION_DOT);
    }

    private ArrayList<String> buildRoleOptions() {
        return new ArrayList<>(adminUserService.roleOptions());
    }

    private void showUserList(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        ArrayList<UserBean> users = new ArrayList<>(adminUserService.getAllUsersWithDetails());
        reqAttr(request, DomainKeys.Attr.USER_LIST, users);
        forward(request, response, WebRoutes.Jsp.USER_MANAGEMENT);
    }

    private void showAddUserPage(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        reqAttr(request, DomainKeys.Attr.ROLES, buildRoleOptions());
        forward(request, response, WebRoutes.Jsp.ADD_USER);
    }

    private void showEditUserPage(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String username = paramOrNull(request, DomainKeys.Param.USERNAME);
        UserBean user = adminUserService.findByUsername(username).orElse(null);
        if (user == null) {
            redirect(request, response, WebRoutes.Endpoint.USER);
            return;
        }
        reqAttr(request, DomainKeys.Attr.USER, user);
        reqAttr(request, DomainKeys.Attr.ROLES, buildRoleOptions());
        HttpSession session = request.getSession();
        sessionAttr(request, DomainKeys.Session.EDIT_USER_USERNAME, user.getUsername());
        sessionAttr(request, DomainKeys.Session.EDIT_USER_PASSWORD, user.getPassword());
        sessionAttr(request, DomainKeys.Session.EDIT_USER_ROLE, user.getRole());
        forward(request, response, WebRoutes.Jsp.EDIT_USER);
    }

    private void deleteUser(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String id = paramOrNull(request, DomainKeys.Param.ID);
        boolean success = adminUserService.deleteUser(id);
        if (success) {
            redirect(request, response, WebRoutes.Endpoint.USER);
        } else {
            reqAttr(request, DomainKeys.Attr.ERROR, AppMessages.USER_DELETE_FAILED);
            ArrayList<UserBean> users = new ArrayList<>(adminUserService.getAllUsers());
            reqAttr(request, DomainKeys.Attr.USER_LIST, users);
            forward(request, response, WebRoutes.Jsp.USER_MANAGEMENT);
        }
    }

    private void selectRoleForCreate(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String username = paramOrNull(request, DomainKeys.Param.USERNAME);
        String password = paramOrNull(request, DomainKeys.Param.PASSWORD);
        String role = paramOrNull(request, DomainKeys.Param.ROLE);
        HttpSession session = request.getSession();
        sessionAttr(request, DomainKeys.Session.NEW_USER_USERNAME, username);
        sessionAttr(request, DomainKeys.Session.NEW_USER_PASSWORD, password);
        sessionAttr(request, DomainKeys.Session.NEW_USER_ROLE, role);

        if (!DomainTypes.Role.ADMIN.equals(role)) {
            reqAttr(request, DomainKeys.Attr.COUNTRIES, adminUserService.getAllCountries());
            reqAttr(request, DomainKeys.Attr.STEP, DomainTypes.FlowStep.COUNTRY);
            forward(request, response, WebRoutes.Jsp.ADD_USER);
            return;
        }

        UserBean user = new UserBean();
        user.setUsername(username);
        user.setPassword(password);
        user.setRole(role);
        user.setStore_id(null);
        user.setWarehouse_id(null);

        boolean success = adminUserService.createUser(user);
        if (success) {
            redirect(request, response, WebRoutes.Endpoint.USER);
        } else {
            reqAttr(request, DomainKeys.Attr.ERROR, AppMessages.USER_CREATE_FAILED);
            reqAttr(request, DomainKeys.Attr.ROLES, buildRoleOptions());
            forward(request, response, WebRoutes.Jsp.ADD_USER);
        }
    }

    private void selectCountryForCreate(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String countryId = paramOrNull(request, DomainKeys.Param.COUNTRY_ID);
        HttpSession session = request.getSession();
        sessionAttr(request, DomainKeys.Session.NEW_USER_COUNTRY_ID, countryId);
        reqAttr(request, DomainKeys.Attr.CITIES, adminUserService.getCitiesByCountryId(countryId));
        reqAttr(request, DomainKeys.Attr.STEP, DomainTypes.FlowStep.CITY);
        forward(request, response, WebRoutes.Jsp.ADD_USER);
    }

    private void selectCityForCreate(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String cityId = paramOrNull(request, DomainKeys.Param.CITY_ID);
        HttpSession session = request.getSession();
        sessionAttr(request, DomainKeys.Session.NEW_USER_CITY_ID, cityId);
        String role = sessionAttr(request, DomainKeys.Session.NEW_USER_ROLE, String.class).orElse(null);

        if (DomainTypes.Role.STORE_STAFF.equals(role)) {
            reqAttr(request, DomainKeys.Attr.LOCATIONS, adminUserService.getShopsByCityId(cityId));
            reqAttr(request, DomainKeys.Attr.LOCATION_TYPE, DomainTypes.Location.SHOP);
        } else if (DomainTypes.Role.WAREHOUSE_STAFF.equals(role)) {
            reqAttr(request, DomainKeys.Attr.LOCATIONS, adminUserService.getWarehousesByCityId(cityId));
            reqAttr(request, DomainKeys.Attr.LOCATION_TYPE, DomainTypes.Location.WAREHOUSE);
        }

        reqAttr(request, DomainKeys.Attr.STEP, DomainTypes.FlowStep.LOCATION);
        forward(request, response, WebRoutes.Jsp.ADD_USER);
    }

    private void createUser(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession();
        String username = sessionAttr(request, DomainKeys.Session.NEW_USER_USERNAME, String.class).orElse(null);
        String password = sessionAttr(request, DomainKeys.Session.NEW_USER_PASSWORD, String.class).orElse(null);
        String role = sessionAttr(request, DomainKeys.Session.NEW_USER_ROLE, String.class).orElse(null);
        String locationId = paramOrNull(request, DomainKeys.Param.LOCATION_ID);

        UserBean user = new UserBean();
        user.setUsername(username);
        user.setPassword(password);
        user.setRole(role);
        if (DomainTypes.Role.STORE_STAFF.equals(role)) {
            user.setStore_id(locationId);
            user.setWarehouse_id(null);
        } else if (DomainTypes.Role.WAREHOUSE_STAFF.equals(role)) {
            user.setStore_id(null);
            user.setWarehouse_id(locationId);
        } else {
            user.setStore_id(null);
            user.setWarehouse_id(null);
        }

        boolean success = adminUserService.createUser(user);
        if (success) {
            removeSessionAttr(request, DomainKeys.Session.NEW_USER_USERNAME);
            removeSessionAttr(request, DomainKeys.Session.NEW_USER_PASSWORD);
            removeSessionAttr(request, DomainKeys.Session.NEW_USER_ROLE);
            removeSessionAttr(request, DomainKeys.Session.NEW_USER_COUNTRY_ID);
            removeSessionAttr(request, DomainKeys.Session.NEW_USER_CITY_ID);
            redirect(request, response, WebRoutes.Endpoint.USER);
            return;
        }

        reqAttr(request, DomainKeys.Attr.ERROR, AppMessages.USER_CREATE_FAILED);
        reqAttr(request, DomainKeys.Attr.STEP, DomainTypes.FlowStep.LOCATION);
        String cityId = sessionAttr(request, DomainKeys.Session.NEW_USER_CITY_ID, String.class).orElse(null);
        if (DomainTypes.Role.STORE_STAFF.equals(role)) {
            reqAttr(request, DomainKeys.Attr.LOCATIONS, adminUserService.getShopsByCityId(cityId));
            reqAttr(request, DomainKeys.Attr.LOCATION_TYPE, DomainTypes.Location.SHOP);
        } else if (DomainTypes.Role.WAREHOUSE_STAFF.equals(role)) {
            reqAttr(request, DomainKeys.Attr.LOCATIONS, adminUserService.getWarehousesByCityId(cityId));
            reqAttr(request, DomainKeys.Attr.LOCATION_TYPE, DomainTypes.Location.WAREHOUSE);
        }
        forward(request, response, WebRoutes.Jsp.ADD_USER);
    }

    private void selectRoleForEdit(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String username = paramOrNull(request, DomainKeys.Param.USERNAME);
        String password = paramOrNull(request, DomainKeys.Param.PASSWORD);
        String role = paramOrNull(request, DomainKeys.Param.ROLE);

        HttpSession session = request.getSession();
        sessionAttr(request, DomainKeys.Session.EDIT_USER_USERNAME, username);
        sessionAttr(request, DomainKeys.Session.EDIT_USER_PASSWORD, password);
        sessionAttr(request, DomainKeys.Session.EDIT_USER_ROLE, role);

        UserBean user = new UserBean();
        user.setUsername(username);
        user.setPassword(password);
        user.setRole(role);
        reqAttr(request, DomainKeys.Attr.USER, user);

        if (!DomainTypes.Role.ADMIN.equals(role)) {
            reqAttr(request, DomainKeys.Attr.COUNTRIES, adminUserService.getAllCountries());
            reqAttr(request, DomainKeys.Attr.STEP, DomainTypes.FlowStep.COUNTRY);
            forward(request, response, WebRoutes.Jsp.EDIT_USER);
            return;
        }

        user.setStore_id(null);
        user.setWarehouse_id(null);
        boolean success = adminUserService.updateUser(user);
        if (success) {
            redirect(request, response, WebRoutes.Endpoint.USER);
        } else {
            reqAttr(request, DomainKeys.Attr.ERROR, AppMessages.USER_UPDATE_FAILED);
            reqAttr(request, DomainKeys.Attr.USER, user);
            reqAttr(request, DomainKeys.Attr.ROLES, buildRoleOptions());
            forward(request, response, WebRoutes.Jsp.EDIT_USER);
        }
    }

    private void selectCountryForEdit(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String countryId = paramOrNull(request, DomainKeys.Param.COUNTRY_ID);
        HttpSession session = request.getSession();
        sessionAttr(request, DomainKeys.Session.EDIT_USER_COUNTRY_ID, countryId);

        UserBean user = new UserBean();
        user.setUsername(sessionAttr(request, DomainKeys.Session.EDIT_USER_USERNAME, String.class).orElse(null));
        user.setPassword(sessionAttr(request, DomainKeys.Session.EDIT_USER_PASSWORD, String.class).orElse(null));
        user.setRole(sessionAttr(request, DomainKeys.Session.EDIT_USER_ROLE, String.class).orElse(null));
        reqAttr(request, DomainKeys.Attr.USER, user);

        reqAttr(request, DomainKeys.Attr.CITIES, adminUserService.getCitiesByCountryId(countryId));
        reqAttr(request, DomainKeys.Attr.STEP, DomainTypes.FlowStep.CITY);
        forward(request, response, WebRoutes.Jsp.EDIT_USER);
    }

    private void selectCityForEdit(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String cityId = paramOrNull(request, DomainKeys.Param.CITY_ID);
        HttpSession session = request.getSession();
        sessionAttr(request, DomainKeys.Session.EDIT_USER_CITY_ID, cityId);

        UserBean user = new UserBean();
        user.setUsername(sessionAttr(request, DomainKeys.Session.EDIT_USER_USERNAME, String.class).orElse(null));
        user.setPassword(sessionAttr(request, DomainKeys.Session.EDIT_USER_PASSWORD, String.class).orElse(null));
        user.setRole(sessionAttr(request, DomainKeys.Session.EDIT_USER_ROLE, String.class).orElse(null));
        reqAttr(request, DomainKeys.Attr.USER, user);

        String role = sessionAttr(request, DomainKeys.Session.EDIT_USER_ROLE, String.class).orElse(null);
        if (DomainTypes.Role.STORE_STAFF.equals(role)) {
            reqAttr(request, DomainKeys.Attr.LOCATIONS, adminUserService.getShopsByCityId(cityId));
            reqAttr(request, DomainKeys.Attr.LOCATION_TYPE, DomainTypes.Location.SHOP);
        } else if (DomainTypes.Role.WAREHOUSE_STAFF.equals(role)) {
            reqAttr(request, DomainKeys.Attr.LOCATIONS, adminUserService.getWarehousesByCityId(cityId));
            reqAttr(request, DomainKeys.Attr.LOCATION_TYPE, DomainTypes.Location.WAREHOUSE);
        }
        reqAttr(request, DomainKeys.Attr.STEP, DomainTypes.FlowStep.LOCATION);
        forward(request, response, WebRoutes.Jsp.EDIT_USER);
    }

    private void updateUser(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession();
        String username = sessionAttr(request, DomainKeys.Session.EDIT_USER_USERNAME, String.class).orElse(null);
        String password = sessionAttr(request, DomainKeys.Session.EDIT_USER_PASSWORD, String.class).orElse(null);
        String role = sessionAttr(request, DomainKeys.Session.EDIT_USER_ROLE, String.class).orElse(null);
        String locationId = paramOrNull(request, DomainKeys.Param.LOCATION_ID);

        UserBean user = new UserBean();
        user.setUsername(username);
        user.setPassword(password);
        user.setRole(role);
        if (DomainTypes.Role.STORE_STAFF.equals(role)) {
            user.setStore_id(locationId);
            user.setWarehouse_id(null);
        } else if (DomainTypes.Role.WAREHOUSE_STAFF.equals(role)) {
            user.setStore_id(null);
            user.setWarehouse_id(locationId);
        } else {
            user.setStore_id(null);
            user.setWarehouse_id(null);
        }

        boolean success = adminUserService.updateUser(user);
        if (success) {
            removeSessionAttr(request, DomainKeys.Session.EDIT_USER_USERNAME);
            removeSessionAttr(request, DomainKeys.Session.EDIT_USER_PASSWORD);
            removeSessionAttr(request, DomainKeys.Session.EDIT_USER_ROLE);
            removeSessionAttr(request, DomainKeys.Session.EDIT_USER_COUNTRY_ID);
            removeSessionAttr(request, DomainKeys.Session.EDIT_USER_CITY_ID);
            redirect(request, response, WebRoutes.Endpoint.USER);
            return;
        }

        reqAttr(request, DomainKeys.Attr.ERROR, AppMessages.USER_UPDATE_FAILED);
        reqAttr(request, DomainKeys.Attr.STEP, DomainTypes.FlowStep.LOCATION);
        String cityId = sessionAttr(request, DomainKeys.Session.EDIT_USER_CITY_ID, String.class).orElse(null);
        if (DomainTypes.Role.STORE_STAFF.equals(role)) {
            reqAttr(request, DomainKeys.Attr.LOCATIONS, adminUserService.getShopsByCityId(cityId));
            reqAttr(request, DomainKeys.Attr.LOCATION_TYPE, DomainTypes.Location.SHOP);
        } else if (DomainTypes.Role.WAREHOUSE_STAFF.equals(role)) {
            reqAttr(request, DomainKeys.Attr.LOCATIONS, adminUserService.getWarehousesByCityId(cityId));
            reqAttr(request, DomainKeys.Attr.LOCATION_TYPE, DomainTypes.Location.WAREHOUSE);
        }
        reqAttr(request, DomainKeys.Attr.USER, user);
        reqAttr(request, DomainKeys.Attr.ROLES, buildRoleOptions());
        forward(request, response, WebRoutes.Jsp.EDIT_USER);
    }
}
