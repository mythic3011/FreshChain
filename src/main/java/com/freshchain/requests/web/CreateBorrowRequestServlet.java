/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package com.freshchain.requests.web;

import com.freshchain.shared.web.DomainTypes;
import com.freshchain.shared.web.DomainKeys;
import com.freshchain.bean.UserBean;
import com.freshchain.requests.service.BorrowRequestService;
import com.freshchain.shared.web.DomainValidation;
import com.freshchain.shared.web.AppMessages;
import com.freshchain.shared.web.ServletGuards;
import com.freshchain.shared.web.WebRoutes;
import com.freshchain.requests.web.RequestsWebDependencies;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import com.freshchain.shared.web.WebServletSupport;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

/**
 * @author denys
 */

@WebServlet(WebRoutes.Endpoint.CREATE_BORROW_REQUEST)
public class CreateBorrowRequestServlet extends WebServletSupport {
    private BorrowRequestService borrowRequestService;

    @Override
    public void init() {
        RequestsWebDependencies deps = RequestsWebDependencies.from(getServletContext());
        borrowRequestService = deps.borrowRequestService();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        UserBean user = ServletGuards.requireRoles(request, response, DomainTypes.Role.STORE_STAFF);
        if (user == null) {
            return;
        }

        try {
            String fromShopId = user.getStore_id();
            sessionAttr(request, DomainKeys.Session.SHOP_ID, fromShopId);
            String toShopId = DomainValidation.requireId(requiredParam(request, DomainKeys.Param.FROM_SHOP_ID), DomainKeys.Param.FROM_SHOP_ID);
            String fruitId = DomainValidation.requireId(requiredParam(request, DomainKeys.Param.FRUIT_ID), DomainKeys.Param.FRUIT_ID);
            int quantity = requiredPositiveIntParam(request, DomainKeys.Param.QUANTITY);

            boolean success = borrowRequestService.createBorrowRequest(fromShopId, toShopId, fruitId, quantity);
            redirect(request, response, WebRoutes.Endpoint.OTHER_SHOP_STOCKS + "?borrowRequest=" + (success ? "success" : "fail"));
        } catch (IllegalArgumentException ex) {
            badRequest(response, ex.getMessage());
        } catch (SQLException ex) {
            serverError(response, AppMessages.BORROW_REQUEST_CREATE_FAILED);
        }
    }
}
