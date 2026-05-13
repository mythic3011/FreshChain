package com.freshchain.delivery.api;

import com.freshchain.delivery.service.DeliveryWorkflowService;
import com.freshchain.delivery.web.DeliveryWebDependencies;
import com.freshchain.shared.web.ApiServletSupport;
import com.freshchain.shared.web.ApiWeb;
import com.freshchain.shared.web.DomainKeys;
import com.freshchain.shared.web.DomainTypes;
import com.freshchain.shared.web.DomainValidation;
import com.freshchain.shared.web.RolePolicy;
import com.freshchain.shared.web.docs.ApiEndpoint;
import com.freshchain.shared.web.api.DeliveryActionRequest;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Set;

@WebServlet(name = "DeliveryApiServlet", urlPatterns = ApiWeb.Route.DELIVERY)
public class DeliveryApiServlet extends ApiServletSupport {
    private DeliveryWorkflowService deliveryWorkflowService;

    @Override
    public void init() {
        deliveryWorkflowService = DeliveryWebDependencies.from(getServletContext()).deliveryWorkflowService();
    }

    @Override
    @ApiEndpoint(
            method = "GET",
            summary = "Delivery module payload",
            responseType = ApiWeb.NoData.class,
            responseExample = "api-docs/examples/delivery-get-response.json",
            tags = {"delivery"}
    )
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (requireApiRole(req, resp, RolePolicy.DELIVERY_VIEWERS) == null) {
            return;
        }
        writeJson(req, resp, ApiWeb.ready(ApiWeb.Module.DELIVERY, ApiWeb.noData()));
    }

    @Override
    @ApiEndpoint(
            method = "POST",
            summary = "Transitional action endpoint for delivery workflow",
            requestType = DeliveryActionRequest.class,
            responseType = ApiWeb.ActionDetail.class,
            requestExample = "api-docs/examples/delivery-post-request.json",
            responseExample = "api-docs/examples/delivery-post-response.json",
            tags = {"delivery", "transitional"},
            requiresCsrf = true
    )
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (requireApiRole(req, resp, RolePolicy.DELIVERY_MANAGERS) == null) {
            return;
        }

        DeliveryActionRequest body;
        try {
            body = readJsonBody(req, DeliveryActionRequest.class);
        } catch (IOException ex) {
            writeBadRequestProblem(req, resp, "Invalid JSON request body.");
            return;
        }
        String action = body.action();
        String type = body.type();
        String referenceId = body.referenceId();

        if (action == null || action.isBlank()) {
            writeBadRequestProblem(req, resp, "Missing required field: action");
            return;
        }

        try {
            type = DomainValidation.requireValueInSet(
                    type,
                    DomainKeys.Param.TYPE,
                    Set.of(DomainTypes.Delivery.RESERVE, DomainTypes.Delivery.BORROW)
            );
            referenceId = DomainValidation.requireId(referenceId, DomainKeys.Param.REFERENCE_ID);
        } catch (IllegalArgumentException ex) {
            writeBadRequestProblem(req, resp, ex.getMessage());
            return;
        }

        boolean success;
        if (DomainKeys.Action.START.equalsIgnoreCase(action)) {
            success = deliveryWorkflowService.startDelivery(type, referenceId);
        } else if (DomainKeys.Action.FINISH.equalsIgnoreCase(action)) {
            success = deliveryWorkflowService.finishDelivery(type, referenceId);
        } else {
            writeBadRequestProblem(req, resp, "Unsupported delivery action.");
            return;
        }

        writeJson(req, resp, ApiWeb.ready(ApiWeb.Module.DELIVERY, ApiWeb.actionDetail(success, action, type, referenceId)));
    }
}
