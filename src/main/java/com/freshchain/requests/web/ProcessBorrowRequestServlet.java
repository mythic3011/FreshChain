/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package com.freshchain.requests.web;

import com.freshchain.shared.web.DomainKeys;
import com.freshchain.shared.web.RolePolicy;
import com.freshchain.bean.UserBean;
import com.freshchain.requests.service.BorrowRequestService;
import com.freshchain.shared.web.ServletGuards;
import com.freshchain.shared.web.WebRoutes;
import com.freshchain.requests.web.RequestsWebDependencies;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import com.freshchain.shared.web.WebServletSupport;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * @author denys
 */
@WebServlet(WebRoutes.Endpoint.PROCESS_BORROW_REQUEST)
public class ProcessBorrowRequestServlet extends WebServletSupport {
    private BorrowRequestService borrowRequestService;

    public void init() {
        RequestsWebDependencies deps = RequestsWebDependencies.from(getServletContext());
        borrowRequestService = deps.borrowRequestService();
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        UserBean user = ServletGuards.requireRoles(request, response, RolePolicy.STORE_ONLY);
        if (user == null) {
            return;
        }

        String requestId = paramOrNull(request, DomainKeys.Param.REQUEST_ID);
        String action = paramOrNull(request, DomainKeys.Param.ACTION);
        String shopId = user.getStore_id();
        sessionAttr(request, DomainKeys.Session.SHOP_ID, shopId);

        boolean approve = DomainKeys.Action.APPROVE.equals(action);
        borrowRequestService.processBorrowRequest(requestId, shopId, approve);
        redirect(request, response, WebRoutes.Endpoint.VIEW_ALL_BORROW_REQUESTS);
    }

}
