/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package com.freshchain.requests.web;

import com.freshchain.shared.web.DomainKeys;
import com.freshchain.shared.web.RolePolicy;
import com.freshchain.bean.BorrowRequestBean;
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
import java.util.ArrayList;
import java.util.List;

@WebServlet(WebRoutes.Endpoint.VIEW_ALL_BORROW_REQUESTS)
public class ViewAllBorrowRequestsServlet extends WebServletSupport {
    private BorrowRequestService borrowRequestService;

    public void init() {
        RequestsWebDependencies deps = RequestsWebDependencies.from(getServletContext());
        borrowRequestService = deps.borrowRequestService();
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        UserBean user = ServletGuards.requireRoles(request, response, RolePolicy.STORE_ONLY);
        if (user == null) {
            return;
        }

        String shopId = sessionAttr(request, DomainKeys.Session.SHOP_ID, String.class).orElse(null);
        if (shopId == null) {
            shopId = user.getStore_id();
            if (shopId == null || shopId.isBlank()) {
                redirect(request, response, WebRoutes.Jsp.LOGIN);
                return;
            }
            sessionAttr(request, DomainKeys.Session.SHOP_ID, shopId);
        }

        BorrowRequestService.BorrowRequestView view = borrowRequestService.getBorrowRequestsForShop(shopId);
        List<BorrowRequestBean> sent = new ArrayList<>(view.sent());
        List<BorrowRequestBean> received = new ArrayList<>(view.received());

        reqAttr(request, DomainKeys.Attr.SENT_REQUESTS, sent);
        reqAttr(request, DomainKeys.Attr.RECEIVED_REQUESTS, received);
        reqAttr(request, DomainKeys.Attr.CURRENT_SHOP_ID, shopId);

        forward(request, response, WebRoutes.Jsp.BORROW_REQUESTS_MANAGE);
    }
}
