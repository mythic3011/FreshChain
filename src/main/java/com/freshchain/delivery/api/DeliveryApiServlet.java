package com.freshchain.delivery.api;

import com.freshchain.admin.service.AdminCityService;
import com.freshchain.admin.service.AdminCountryService;
import com.freshchain.admin.service.AdminShopService;
import com.freshchain.admin.service.AdminWarehouseService;
import com.freshchain.admin.web.AdminWebDependencies;
import com.freshchain.bean.BorrowRequestBean;
import com.freshchain.bean.DeliveryBean;
import com.freshchain.bean.ReserveBean;
import com.freshchain.bean.UserBean;
import com.freshchain.delivery.service.DeliveryWorkflowService;
import com.freshchain.delivery.web.DeliveryWebDependencies;
import com.freshchain.inventory.service.InventoryFruitService;
import com.freshchain.shared.web.ApiServletSupport;
import com.freshchain.shared.web.ApiWeb;
import com.freshchain.shared.web.DomainKeys;
import com.freshchain.shared.web.DomainTypes;
import com.freshchain.shared.web.DomainValidation;
import com.freshchain.shared.web.RoleNames;
import com.freshchain.shared.web.RolePolicy;
import com.freshchain.shared.web.docs.ApiEndpoint;
import com.freshchain.shared.web.api.DeliveryActionRequest;
import com.freshchain.shared.web.api.ApiDateFormatter;
import com.freshchain.shared.web.api.EntityIdentity;
import com.freshchain.shared.web.api.EntityIdentityDirectory;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@WebServlet(name = "DeliveryApiServlet", urlPatterns = ApiWeb.Route.DELIVERY)
public class DeliveryApiServlet extends ApiServletSupport {
    private DeliveryWorkflowService deliveryWorkflowService;
    private AdminCountryService adminCountryService;
    private AdminCityService adminCityService;
    private AdminShopService adminShopService;
    private AdminWarehouseService adminWarehouseService;
    private InventoryFruitService inventoryFruitService;

    @Override
    public void init() {
        deliveryWorkflowService = DeliveryWebDependencies.from(getServletContext()).deliveryWorkflowService();
        AdminWebDependencies adminDependencies = AdminWebDependencies.from(getServletContext());
        adminCountryService = adminDependencies.adminCountryService();
        adminCityService = adminDependencies.adminCityService();
        adminShopService = adminDependencies.adminShopService();
        adminWarehouseService = adminDependencies.adminWarehouseService();
        inventoryFruitService = adminDependencies.inventoryFruitService();
    }

    @Override
    @ApiEndpoint(
            method = "GET",
            summary = "Delivery module payload",
            responseType = DeliveryPayload.class,
            responseExample = "api-docs/examples/delivery-get-response.json",
            tags = {"delivery"}
    )
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        UserBean user = requireApiRole(req, resp, RolePolicy.DELIVERY_VIEWERS);
        if (user == null) {
            return;
        }

        String role = user.getRole();
        List<ReserveBean> reserveQueue = deliveryWorkflowService.getReservationsByStatuses(List.of("Pending", "Delivering"));
        List<BorrowRequestBean> borrowQueue = deliveryWorkflowService.getBorrowRequestsByStatuses(List.of("Approved", "Delivering"));
        List<DeliveryBean> deliveries = deliveryWorkflowService.getAllDeliveries();

        EntityIdentityDirectory identities = identityDirectory();

        Map<String, ReserveBean> reserveById = byReservationId(reserveQueue);
        Map<String, BorrowRequestBean> borrowById = byRequestId(borrowQueue);
        List<DeliveryQueueItem> queue = buildQueue(reserveQueue, borrowQueue, deliveries, identities, reserveById, borrowById);
        List<DeliveryQueueItem> recent = buildRecent(deliveries, identities, reserveById, borrowById);
        DeliverySummary summary = buildSummary(queue, recent);

        List<EntityIdentity> borrowOptions = borrowQueue.stream()
                .map(BorrowRequestBean::getRequestId)
                .distinct()
                .sorted()
                .map(referenceId -> identities.reference("borrow", referenceId))
                .toList();
        List<EntityIdentity> reserveOptions = reserveQueue.stream()
                .map(ReserveBean::getReservationId)
                .distinct()
                .sorted()
                .map(referenceId -> identities.reference("reserve", referenceId))
                .toList();

        writeJson(req, resp, ApiWeb.ready(ApiWeb.Module.DELIVERY, new DeliveryPayload(
                resolveViewMode(role),
                allowedSections(role),
                capabilities(role),
                summary,
                queue,
                recent,
                new ReferenceOptionsByType(borrowOptions, reserveOptions)
        )));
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

    private List<DeliveryQueueItem> buildQueue(
            List<ReserveBean> reserveQueue,
            List<BorrowRequestBean> borrowQueue,
            List<DeliveryBean> deliveries,
            EntityIdentityDirectory identities,
            Map<String, ReserveBean> reserveById,
            Map<String, BorrowRequestBean> borrowById
    ) {
        Map<String, DeliveryQueueItem> queue = new LinkedHashMap<>();

        for (ReserveBean reserve : reserveQueue) {
            String referenceId = normalize(reserve.getReservationId());
            String fruitId = normalize(reserve.getFruitId());
            String fromLocationId = deliveryWorkflowService.getCentralWarehouseByFruitId(fruitId);
            String toLocationId = normalize(reserve.getShopId());
            queue.put("reserve:" + referenceId, new DeliveryQueueItem(
                    "",
                    "reserve",
                    referenceId,
                    nullToEmpty(fruitId),
                    nullToEmpty(fromLocationId),
                    nullToEmpty(toLocationId),
                    normalizeStatus(reserve.getStatus()),
                    ApiDateFormatter.toApiString(reserve.getReserveDate()),
                    "",
                    identities.delivery(null, null),
                    identities.reference("reserve", referenceId),
                    identities.fruit(fruitId),
                    identities.composeLocation(fromLocationId, "warehouse", null),
                    identities.composeLocation(toLocationId, "shop", null)
            ));
        }

        for (BorrowRequestBean borrow : borrowQueue) {
            String referenceId = normalize(borrow.getRequestId());
            String fruitId = normalize(borrow.getFruitId());
            String fromLocationId = normalize(borrow.getFromShopId());
            String toLocationId = normalize(borrow.getToShopId());
            queue.put("borrow:" + referenceId, new DeliveryQueueItem(
                    "",
                    "borrow",
                    referenceId,
                    nullToEmpty(fruitId),
                    nullToEmpty(fromLocationId),
                    nullToEmpty(toLocationId),
                    normalizeStatus(borrow.getStatus()),
                    ApiDateFormatter.toApiString(borrow.getCreatedAt()),
                    "",
                    identities.delivery(null, null),
                    identities.reference("borrow", referenceId),
                    identities.fruit(fruitId),
                    identities.composeLocation(fromLocationId, "shop", null),
                    identities.composeLocation(toLocationId, "shop", null)
            ));
        }

        for (DeliveryBean delivery : deliveries) {
            if (delivery.getDeliveredTime() != null) {
                continue;
            }
            String type = normalizeDeliveryType(delivery.getType());
            String referenceId = normalize(delivery.getReferenceId());
            ResolvedDeliveryReference resolved = resolveDeliveryReference(type, referenceId, delivery, reserveById, borrowById);
            String fruitId = resolved.fruitId();
            String fromLocationId = resolved.fromLocationId();
            String toLocationId = resolved.toLocationId();
            queue.put(type + ":" + referenceId, new DeliveryQueueItem(
                    nullToEmpty(delivery.getDeliveryId()),
                    type,
                    nullToEmpty(referenceId),
                    nullToEmpty(fruitId),
                    nullToEmpty(fromLocationId),
                    nullToEmpty(toLocationId),
                    "Delivering",
                    ApiDateFormatter.toApiString(delivery.getDeliveredAt()),
                    "",
                    identities.delivery(delivery.getDeliveryId(), null),
                    identities.reference(type, referenceId),
                    identities.fruit(fruitId),
                    identities.composeLocation(fromLocationId, resolved.fromType(), null),
                    identities.composeLocation(toLocationId, resolved.toType(), null)
            ));
        }

        return new ArrayList<>(queue.values());
    }

    private List<DeliveryQueueItem> buildRecent(
            List<DeliveryBean> deliveries,
            EntityIdentityDirectory identities,
            Map<String, ReserveBean> reserveById,
            Map<String, BorrowRequestBean> borrowById
    ) {
        return deliveries.stream()
                .filter(delivery -> delivery.getDeliveredTime() != null)
                .limit(30)
                .map(delivery -> {
                    String type = normalizeDeliveryType(delivery.getType());
                    String referenceId = normalize(delivery.getReferenceId());
                    ResolvedDeliveryReference resolved = resolveDeliveryReference(type, referenceId, delivery, reserveById, borrowById);
                    String fruitId = resolved.fruitId();
                    String fromLocationId = resolved.fromLocationId();
                    String toLocationId = resolved.toLocationId();
                    return new DeliveryQueueItem(
                            nullToEmpty(delivery.getDeliveryId()),
                            type,
                            nullToEmpty(referenceId),
                            nullToEmpty(fruitId),
                            nullToEmpty(fromLocationId),
                            nullToEmpty(toLocationId),
                            "Completed",
                            ApiDateFormatter.toApiString(delivery.getDeliveredAt()),
                            ApiDateFormatter.toApiString(delivery.getDeliveredTime()),
                            identities.delivery(delivery.getDeliveryId(), null),
                            identities.reference(type, referenceId),
                            identities.fruit(fruitId),
                            identities.composeLocation(fromLocationId, resolved.fromType(), null),
                            identities.composeLocation(toLocationId, resolved.toType(), null)
                    );
                })
                .toList();
    }

    private ResolvedDeliveryReference resolveDeliveryReference(
            String type,
            String referenceId,
            DeliveryBean delivery,
            Map<String, ReserveBean> reserveById,
            Map<String, BorrowRequestBean> borrowById
    ) {
        String normalizedType = normalize(type);
        String fruitId = normalize(delivery.getFruitId());
        String fromLocationId = normalize(delivery.getFromLocation());
        String toLocationId = normalize(delivery.getToLocation());
        String fromType = null;
        String toType = null;

        if ("reserve".equals(normalizedType)) {
            ReserveBean reserve = referenceId == null ? null : reserveById.get(referenceId);
            if (fruitId == null) {
                fruitId = reserve != null ? normalize(reserve.getFruitId()) : (referenceId == null ? null : deliveryWorkflowService.getReservationFruitId(referenceId));
            }
            if (!looksLikeWarehouseId(fromLocationId)) {
                fromLocationId = deliveryWorkflowService.getCentralWarehouseByFruitId(fruitId);
            }
            if (!looksLikeShopId(toLocationId)) {
                toLocationId = reserve != null ? normalize(reserve.getShopId()) : (referenceId == null ? null : deliveryWorkflowService.getReservationShopId(referenceId));
            }
            fromType = "warehouse";
            toType = "shop";
        } else if ("borrow".equals(normalizedType)) {
            BorrowRequestBean borrow = referenceId == null ? null : borrowById.get(referenceId);
            if (fruitId == null) {
                fruitId = borrow != null ? normalize(borrow.getFruitId()) : (referenceId == null ? null : deliveryWorkflowService.getBorrowFruitId(referenceId));
            }
            String[] shops = referenceId == null ? null : deliveryWorkflowService.getBorrowShopIds(referenceId);
            if (!looksLikeShopId(fromLocationId)) {
                if (borrow != null) {
                    fromLocationId = normalize(borrow.getFromShopId());
                } else if (shops != null && shops.length > 0) {
                    fromLocationId = normalize(shops[0]);
                }
            }
            if (!looksLikeShopId(toLocationId)) {
                if (borrow != null) {
                    toLocationId = normalize(borrow.getToShopId());
                } else if (shops != null && shops.length > 1) {
                    toLocationId = normalize(shops[1]);
                }
            }
            fromType = "shop";
            toType = "shop";
        }

        return new ResolvedDeliveryReference(fruitId, fromLocationId, toLocationId, fromType, toType);
    }

    private static Map<String, ReserveBean> byReservationId(List<ReserveBean> reserveQueue) {
        Map<String, ReserveBean> byId = new LinkedHashMap<>();
        for (ReserveBean reserve : reserveQueue) {
            String id = normalize(reserve.getReservationId());
            if (id == null) {
                continue;
            }
            byId.put(id, reserve);
        }
        return byId;
    }

    private static Map<String, BorrowRequestBean> byRequestId(List<BorrowRequestBean> borrowQueue) {
        Map<String, BorrowRequestBean> byId = new LinkedHashMap<>();
        for (BorrowRequestBean borrow : borrowQueue) {
            String id = normalize(borrow.getRequestId());
            if (id == null) {
                continue;
            }
            byId.put(id, borrow);
        }
        return byId;
    }

    private static boolean looksLikeShopId(String value) {
        String normalized = normalize(value);
        return normalized != null && normalized.matches("^S\\d{3,}$");
    }

    private static boolean looksLikeWarehouseId(String value) {
        String normalized = normalize(value);
        return normalized != null && normalized.matches("^W\\d{3,}$");
    }

    private static DeliverySummary buildSummary(List<DeliveryQueueItem> queue, List<DeliveryQueueItem> recent) {
        int pending = 0;
        int active = 0;
        for (DeliveryQueueItem item : queue) {
            String status = item.status().toLowerCase();
            if ("delivering".equals(status)) {
                active++;
                continue;
            }
            pending++;
        }
        return new DeliverySummary(pending, active, recent.size());
    }

    private static String resolveViewMode(String role) {
        if (RoleNames.ADMIN.equals(role)) {
            return "admin-overview";
        }
        return "warehouse-operations";
    }

    private static List<String> allowedSections(String role) {
        if (RoleNames.ADMIN.equals(role)) {
            return List.of("overview", "queue", "recent");
        }
        return List.of("queue", "start", "finish");
    }

    private static DeliveryCapabilities capabilities(String role) {
        boolean warehouseRole = RoleNames.WAREHOUSE_STAFF.equals(role);
        return new DeliveryCapabilities(warehouseRole, warehouseRole);
    }

    private static String normalizeDeliveryType(String type) {
        if (type == null) {
            return "";
        }
        if ("Reservation".equalsIgnoreCase(type)) {
            return "reserve";
        }
        if ("Borrow".equalsIgnoreCase(type)) {
            return "borrow";
        }
        return type.toLowerCase();
    }

    private static String normalizeStatus(String status) {
        if (status == null) {
            return "";
        }
        if ("Approved".equalsIgnoreCase(status)) {
            return "Pending";
        }
        return status;
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private static String normalize(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private EntityIdentityDirectory identityDirectory() {
        return new EntityIdentityDirectory(
                adminCountryService == null ? List.of() : adminCountryService.getAllCountries(),
                adminCityService == null ? List.of() : adminCityService.getAllCities(),
                adminShopService == null ? List.of() : adminShopService.getAllShops(),
                adminWarehouseService == null ? List.of() : adminWarehouseService.getAllWarehouses(),
                inventoryFruitService == null ? List.of() : inventoryFruitService.getAllFruits()
        );
    }

    private record DeliveryPayload(
            String viewMode,
            List<String> allowedSections,
            DeliveryCapabilities capabilities,
            DeliverySummary summary,
            List<DeliveryQueueItem> queue,
            List<DeliveryQueueItem> recent,
            ReferenceOptionsByType referenceOptionsByType
    ) {
    }

    private record DeliveryCapabilities(boolean canStartDelivery, boolean canFinishDelivery) {
    }

    private record DeliverySummary(int pendingCount, int activeCount, int completedRecentCount) {
    }

    private record DeliveryQueueItem(
            String deliveryId,
            String type,
            String referenceId,
            String fruitId,
            String fromLocationId,
            String toLocationId,
            String status,
            String createdAt,
            String completedAt,
            EntityIdentity delivery,
            EntityIdentity reference,
            EntityIdentity fruit,
            EntityIdentity fromLocation,
            EntityIdentity toLocation
    ) {
    }

    private record ReferenceOptionsByType(List<EntityIdentity> borrow, List<EntityIdentity> reserve) {
    }

    private record ResolvedDeliveryReference(
            String fruitId,
            String fromLocationId,
            String toLocationId,
            String fromType,
            String toType
    ) {
    }
}
