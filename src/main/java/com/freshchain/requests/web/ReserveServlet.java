/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.freshchain.requests.web;

import com.freshchain.shared.web.DomainTypes;
import com.freshchain.shared.web.DomainKeys;
import com.freshchain.shared.web.AppMessages;
import com.freshchain.shared.web.RolePolicy;
import com.freshchain.shared.web.WebRoutes;
/**
 * @author denys
 */

import com.freshchain.bean.ReserveBean;
import com.freshchain.requests.service.ReservationService;
import com.freshchain.shared.web.ActionDispatcher;
import com.freshchain.shared.web.ServletGuards;
import com.freshchain.requests.web.RequestsWebDependencies;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import com.freshchain.shared.web.WebServletSupport;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

@WebServlet(WebRoutes.Endpoint.RESERVE)
public class ReserveServlet extends WebServletSupport {
    @FunctionalInterface
    private interface ReserveActionHandler {
        void handle(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException;
    }

    private ReservationService reservationService;
    private Map<String, ReserveActionHandler> postActions;

    public void init() {
        RequestsWebDependencies deps = RequestsWebDependencies.from(getServletContext());
        reservationService = deps.reservationService();
        reservationService.initialize();
        postActions = Map.of(DomainKeys.Action.ADD, this::handleAddReservation);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (ServletGuards.requireRoles(request, response, RolePolicy.STORE_ONLY) == null) {
            return;
        }

        String action = paramOrNull(request, DomainKeys.Param.ACTION);
        Map<String, ActionDispatcher.Handler> handlers = Map.of(
                DomainKeys.Action.ADD, () -> handleAddReservation(request, response)
        );
        ActionDispatcher.dispatchOrBadRequest(action, handlers, null, response);
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (ServletGuards.requireRoles(request, response, RolePolicy.STORE_ONLY) == null) {
            return;
        }

        if (!hasSession(request)) {
            redirect(request, response, WebRoutes.Jsp.LOGIN);
            return;
        }
        String shopId = sessionAttr(request, DomainKeys.Session.SHOP_ID, String.class).orElse(null);

        if (shopId == null) {
            com.freshchain.bean.UserBean user = authenticatedUser(request);
            if (user != null && DomainTypes.Role.STORE_STAFF.equals(user.getRole())) {
                shopId = user.getStore_id();
                sessionAttr(request, DomainKeys.Session.SHOP_ID, shopId);
            } else {
                redirect(request, response, WebRoutes.Jsp.LOGIN);
                return;
            }
        }

        java.util.List<ReserveBean> reservations = reservationService.getReservationsByShopId(shopId);
        reqAttr(request, DomainKeys.Attr.RESERVATIONS, reservations);


        forward(request, response, WebRoutes.Jsp.RESERVATION_VIEW);
    }

    private void handleAddReservation(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!hasSession(request)) {
            redirect(request, response, WebRoutes.Jsp.LOGIN);
            return;
        }
        String shopId = sessionAttr(request, DomainKeys.Session.SHOP_ID, String.class).orElse(null);

        if (shopId == null) {
            redirect(request, response, WebRoutes.Jsp.LOGIN);
            return;
        }

        String reservationId = paramOrNull(request, DomainKeys.Param.RESERVATION_ID);
        String fruitId = paramOrNull(request, DomainKeys.Param.FRUIT_ID);
        String quantity = paramOrNull(request, DomainKeys.Param.QUANTITY);
        String reserveDateStr = paramOrNull(request, DomainKeys.Param.RESERVE_DATE);
        String status = paramOrNull(request, DomainKeys.Param.STATUS);

        try {
            Date reserveDate = new SimpleDateFormat("yyyy-MM-dd").parse(reserveDateStr);

            boolean success = reservationService.createReservation(
                    reservationId, fruitId, shopId, quantity, reserveDate, status);
            reqAttr(request, DomainKeys.Attr.MESSAGE, success ? AppMessages.RESERVATION_CREATED : AppMessages.RESERVATION_CREATE_FAILED);
        } catch (Exception e) {
            reqAttr(request, DomainKeys.Attr.MESSAGE, AppMessages.prefixedError(e.getMessage()));
        }

        forward(request, response, WebRoutes.Jsp.RESERVATION_CREATE);
    }
}
