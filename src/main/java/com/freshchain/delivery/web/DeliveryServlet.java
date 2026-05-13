package com.freshchain.delivery.web;

import com.freshchain.shared.web.DomainTypes;
import com.freshchain.shared.web.DomainKeys;
import com.freshchain.delivery.service.DeliveryWorkflowService;
import com.freshchain.shared.web.DomainValidation;
import com.freshchain.shared.web.ServletGuards;
import com.freshchain.shared.web.WebRoutes;
import com.freshchain.delivery.web.DeliveryWebDependencies;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import com.freshchain.shared.web.WebServletSupport;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;
import java.util.Set;


@WebServlet(WebRoutes.Endpoint.DELIVERY)
public class DeliveryServlet extends WebServletSupport {
    @FunctionalInterface
    private interface ActionHandler {
        boolean handle(String type, String referenceId) throws IOException;
    }

    private Map<String, ActionHandler> actionHandlers;
    private DeliveryWorkflowService deliveryWorkflowService;

    @Override
    public void init() {
        DeliveryWebDependencies deps = DeliveryWebDependencies.from(getServletContext());
        deliveryWorkflowService = deps.deliveryWorkflowService();
        actionHandlers = Map.of(
                DomainKeys.Action.START, this::handleStart,
                DomainKeys.Action.FINISH, this::handleFinish
        );
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (ServletGuards.requireRoles(request, response, DomainTypes.Role.WAREHOUSE_STAFF) == null) {
            return;
        }

        String action = paramOrNull(request, DomainKeys.Param.ACTION);
        String type = paramOrNull(request, DomainKeys.Param.TYPE);
        String referenceId = paramOrNull(request, DomainKeys.Param.REFERENCE_ID);

        ActionHandler handler = action == null ? null : actionHandlers.get(action.toLowerCase());
        if (handler == null) {
            redirect(request, response, WebRoutes.Endpoint.WAREHOUSE_DELIVERY + "?delivery=fail");
            return;
        }

        try {
            type = DomainValidation.requireValueInSet(type, DomainKeys.Param.TYPE, Set.of(DomainTypes.Delivery.RESERVE, DomainTypes.Delivery.BORROW));
            referenceId = DomainValidation.requireId(referenceId, DomainKeys.Param.REFERENCE_ID);
        } catch (IllegalArgumentException ex) {
            badRequest(response, ex.getMessage());
            return;
        }

        boolean success = handler.handle(type, referenceId);
        String redirectKey = DomainKeys.Action.START.equalsIgnoreCase(action) ? "delivery" : DomainKeys.Action.FINISH;
        redirect(request, response, WebRoutes.Endpoint.WAREHOUSE_DELIVERY + "?" + redirectKey + "=" + (success ? "success" : "fail"));
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (ServletGuards.requireRoles(request, response, DomainTypes.Role.WAREHOUSE_STAFF) == null) {
            return;
        }

        String action = paramOrNull(request, DomainKeys.Param.ACTION);
        if (DomainKeys.Action.VIEW.equalsIgnoreCase(action)) {
            forward(request, response, WebRoutes.Jsp.DELIVERY_VIEW);
            return;
        }

        doPost(request, response);
    }

    private boolean handleStart(String type, String referenceId) throws IOException {
        return deliveryWorkflowService.startDelivery(type, referenceId);
    }

    private boolean handleFinish(String type, String referenceId) {
        return deliveryWorkflowService.finishDelivery(type, referenceId);
    }
}
