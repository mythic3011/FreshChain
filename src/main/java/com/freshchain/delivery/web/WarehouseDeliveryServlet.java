package com.freshchain.delivery.web;

import com.freshchain.shared.web.DomainKeys;
import com.freshchain.shared.web.RolePolicy;
import com.freshchain.bean.BorrowRequestBean;
import com.freshchain.bean.ReserveBean;
import com.freshchain.delivery.service.DeliveryWorkflowService;
import com.freshchain.shared.web.ServletGuards;
import com.freshchain.shared.web.WebRoutes;
import com.freshchain.delivery.web.DeliveryWebDependencies;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import com.freshchain.shared.web.WebServletSupport;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet(WebRoutes.Endpoint.WAREHOUSE_DELIVERY)
public class WarehouseDeliveryServlet extends WebServletSupport {
    private DeliveryWorkflowService deliveryWorkflowService;

    @Override
    public void init() {
        DeliveryWebDependencies deps = DeliveryWebDependencies.from(getServletContext());
        deliveryWorkflowService = deps.deliveryWorkflowService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (ServletGuards.requireRoles(request, response, RolePolicy.WAREHOUSE_ONLY) == null) {
            return;
        }

        List<ReserveBean> reservations = deliveryWorkflowService.getPendingReservations();
        List<BorrowRequestBean> borrowRequests = deliveryWorkflowService.getApprovedBorrowRequests();

        reqAttr(request, DomainKeys.Attr.RESERVATIONS, reservations);
        reqAttr(request, DomainKeys.Attr.BORROW_REQUESTS, borrowRequests);

        forward(request, response, WebRoutes.Jsp.WAREHOUSE_DELIVERY);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (ServletGuards.requireRoles(request, response, RolePolicy.WAREHOUSE_ONLY) == null) {
            return;
        }

        String type = paramOrNull(request, DomainKeys.Param.TYPE);
        String id = paramOrNull(request, DomainKeys.Param.ID);

        boolean success = deliveryWorkflowService.markDeliveryComplete(type, id);

        redirect(request, response, WebRoutes.Endpoint.WAREHOUSE_DELIVERY + "?delivery=" + (success ? "success" : "fail"));
    }
}
