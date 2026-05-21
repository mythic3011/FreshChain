package com.freshchain.requests.api;

import com.freshchain.admin.service.AdminCityService;
import com.freshchain.admin.service.AdminCountryService;
import com.freshchain.admin.service.AdminShopService;
import com.freshchain.admin.service.AdminWarehouseService;
import com.freshchain.admin.web.AdminWebDependencies;
import com.freshchain.bean.BorrowRequestBean;
import com.freshchain.bean.ReserveBean;
import com.freshchain.bean.UserBean;
import com.freshchain.inventory.service.InventoryFruitService;
import com.freshchain.requests.service.BorrowRequestService;
import com.freshchain.requests.service.ReservationService;
import com.freshchain.requests.web.RequestsWebDependencies;
import com.freshchain.shared.web.ApiServletSupport;
import com.freshchain.shared.web.ApiWeb;
import com.freshchain.shared.web.DomainKeys;
import com.freshchain.shared.web.DomainTypes;
import com.freshchain.shared.web.DomainValidation;
import com.freshchain.shared.web.RoleNames;
import com.freshchain.shared.web.RolePolicy;
import com.freshchain.shared.web.api.ApiDateFormatter;
import com.freshchain.shared.web.api.EntityIdentity;
import com.freshchain.shared.web.api.EntityIdentityDirectory;
import com.freshchain.shared.web.api.RequestsActionRequest;
import com.freshchain.shared.web.docs.ApiEndpoint;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@WebServlet(name = "RequestsApiServlet", urlPatterns = ApiWeb.Route.REQUESTS)
public class RequestsApiServlet extends ApiServletSupport {
    private BorrowRequestService borrowRequestService;
    private ReservationService reservationService;
    private AdminCountryService adminCountryService;
    private AdminCityService adminCityService;
    private AdminShopService adminShopService;
    private AdminWarehouseService adminWarehouseService;
    private InventoryFruitService inventoryFruitService;

    @Override
    public void init() {
        RequestsWebDependencies deps = RequestsWebDependencies.from(getServletContext());
        borrowRequestService = deps.borrowRequestService();
        reservationService = deps.reservationService();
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
            summary = "Requests module payload",
            responseType = RequestsPayload.class,
            responseExample = "api-docs/examples/requests-get-response.json",
            tags = {"requests"}
    )
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        UserBean user = requireApiRole(req, resp, RolePolicy.REQUESTS_VIEWERS);
        if (user == null) {
            return;
        }

        String role = user.getRole();
        EntityIdentityDirectory identities = identityDirectory();

        if (RoleNames.ADMIN.equals(role)) {
            List<BorrowItem> borrowNetwork = toBorrowItems(borrowRequestService.getAllBorrowRequests(), identities);
            List<ReservationItem> reservationNetwork = toReservationItems(reservationService.getAllReservations(), identities);
            RequestsSummary summary = summarize(List.of(), List.of(), reservationNetwork);

            writeJson(req, resp, ApiWeb.ready(ApiWeb.Module.REQUESTS, new RequestsPayload(
                    "admin-overview",
                    List.of("overview", "reservations"),
                    capabilities(false),
                    summary,
                    new BorrowPayload(List.of(), List.of(), borrowNetwork),
                    new ReservationPayload(List.of(), reservationNetwork)
            )));
            return;
        }

        String shopId = user.getStore_id();
        if (shopId == null || shopId.isBlank()) {
            writeJson(req, resp, ApiWeb.unavailable(ApiWeb.Module.REQUESTS, new RequestsPayload(
                    "store-operations",
                    List.of("inbox", "outbox", "reservations", "create"),
                    capabilities(true),
                    new RequestsSummary(0, 0, 0, 0),
                    new BorrowPayload(List.of(), List.of(), List.of()),
                    new ReservationPayload(List.of(), List.of())
            )));
            return;
        }

        BorrowRequestService.BorrowRequestView borrowView = borrowRequestService.getBorrowRequestsForShop(shopId);
        List<BorrowItem> inbox = toBorrowItems(borrowView.received(), identities);
        List<BorrowItem> outbox = toBorrowItems(borrowView.sent(), identities);
        List<ReservationItem> mine = toReservationItems(reservationService.getReservationsByShopId(shopId), identities);
        List<ReservationItem> network = toReservationItems(reservationService.getAllReservations(), identities);
        RequestsSummary summary = summarize(inbox, outbox, mine);

        writeJson(req, resp, ApiWeb.ready(ApiWeb.Module.REQUESTS, new RequestsPayload(
                "store-operations",
                List.of("inbox", "outbox", "reservations", "create"),
                capabilities(true),
                summary,
                new BorrowPayload(inbox, outbox, List.of()),
                new ReservationPayload(mine, network)
        )));
    }

    @Override
    @ApiEndpoint(
            method = "POST",
            summary = "Transitional action endpoint for requests workflow",
            requestType = RequestsActionRequest.class,
            responseType = ApiWeb.ActionResult.class,
            requestExample = "api-docs/examples/requests-post-request.json",
            responseExample = "api-docs/examples/requests-post-response.json",
            tags = {"requests", "transitional"},
            requiresCsrf = true
    )
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        UserBean user = requireApiRole(req, resp, RolePolicy.STORE_ONLY);
        if (user == null) {
            return;
        }

        RequestsActionRequest body;
        try {
            body = readJsonBody(req, RequestsActionRequest.class);
        } catch (IOException ex) {
            writeBadRequestProblem(req, resp, "Invalid JSON request body.");
            return;
        }

        String action = body.action();
        if (action == null || action.isBlank()) {
            writeBadRequestProblem(req, resp, "Missing required field: action");
            return;
        }

        String shopId = user.getStore_id();
        if (shopId == null || shopId.isBlank()) {
            writeJson(req, resp, ApiWeb.unavailable(ApiWeb.Module.REQUESTS, ApiWeb.actionResult(false, action)));
            return;
        }

        boolean success;
        try {
            switch (action.toLowerCase()) {
                case DomainKeys.Action.CREATE -> {
                    String toShopId = DomainValidation.requireId(body.toShopId(), DomainKeys.Param.TO_SHOP_ID);
                    String fruitId = DomainValidation.requireId(body.fruitId(), DomainKeys.Param.FRUIT_ID);
                    int quantity = body.quantity() == null ? 0 : body.quantity();
                    if (quantity <= 0) {
                        writeBadRequestProblem(req, resp, "quantity must be positive");
                        return;
                    }
                    success = borrowRequestService.createBorrowRequest(shopId, toShopId, fruitId, quantity);
                }
                case DomainKeys.Action.APPROVE -> {
                    String requestId = DomainValidation.requireId(body.requestId(), DomainKeys.Param.REQUEST_ID);
                    success = borrowRequestService.processBorrowRequest(requestId, shopId, true);
                }
                case DomainKeys.Action.REJECT -> {
                    String requestId = DomainValidation.requireId(body.requestId(), DomainKeys.Param.REQUEST_ID);
                    success = borrowRequestService.processBorrowRequest(requestId, shopId, false);
                }
                case DomainKeys.Action.CANCEL_BORROW -> {
                    String requestId = DomainValidation.requireId(body.requestId(), DomainKeys.Param.REQUEST_ID);
                    success = borrowRequestService.cancelBorrowRequest(requestId, shopId);
                }
                case DomainKeys.Action.ADD -> {
                    String reservationId = DomainValidation.requireId(body.reservationId(), DomainKeys.Param.RESERVATION_ID);
                    String fruitId = DomainValidation.requireId(body.fruitId(), DomainKeys.Param.FRUIT_ID);
                    int quantityValue = body.quantity() == null ? 0 : body.quantity();
                    if (quantityValue <= 0) {
                        writeBadRequestProblem(req, resp, "quantity must be positive");
                        return;
                    }
                    String reserveDateRaw = body.reserveDate();
                    if (reserveDateRaw == null || reserveDateRaw.isBlank()) {
                        writeBadRequestProblem(req, resp, "Missing required field: reserveDate");
                        return;
                    }
                    LocalDate reserveDate = LocalDate.parse(reserveDateRaw);
                    String status = body.status();
                    if (status == null || status.isBlank()) {
                        status = "Pending";
                    }
                    success = reservationService.createReservation(
                            reservationId,
                            fruitId,
                            shopId,
                            String.valueOf(quantityValue),
                            Date.from(reserveDate.atStartOfDay(ZoneId.systemDefault()).toInstant()),
                            status
                    );
                }
                case DomainKeys.Action.CANCEL_RESERVATION -> {
                    String reservationId = DomainValidation.requireId(body.reservationId(), DomainKeys.Param.RESERVATION_ID);
                    success = reservationService.cancelReservation(reservationId, shopId);
                }
                default -> {
                    writeBadRequestProblem(req, resp, "Unsupported requests action.");
                    return;
                }
            }
        } catch (IllegalArgumentException ex) {
            writeBadRequestProblem(req, resp, ex.getMessage());
            return;
        } catch (SQLException ex) {
            writeServerErrorProblem(req, resp, "Unable to create borrow request");
            return;
        }

        writeJson(req, resp, ApiWeb.ready(ApiWeb.Module.REQUESTS, ApiWeb.actionResult(success, action)));
    }

    private static RequestsCapabilities capabilities(boolean storeRole) {
        return new RequestsCapabilities(
                storeRole,
                storeRole,
                storeRole,
                storeRole,
                storeRole,
                storeRole
        );
    }

    private static RequestsSummary summarize(
            List<BorrowItem> inbox,
            List<BorrowItem> outbox,
            List<ReservationItem> reservations
    ) {
        int pendingApprovals = 0;
        for (BorrowItem item : inbox) {
            if ("Pending".equalsIgnoreCase(item.status())) {
                pendingApprovals++;
            }
        }
        return new RequestsSummary(inbox.size(), outbox.size(), reservations.size(), pendingApprovals);
    }

    private static List<BorrowItem> toBorrowItems(List<BorrowRequestBean> requests, EntityIdentityDirectory identities) {
        List<BorrowItem> items = new ArrayList<>(requests.size());
        for (BorrowRequestBean request : requests) {
            String requestId = nullToEmpty(request.getRequestId());
            String fromShopId = nullToEmpty(request.getFromShopId());
            String toShopId = nullToEmpty(request.getToShopId());
            String fruitId = nullToEmpty(request.getFruitId());
            items.add(new BorrowItem(
                    requestId,
                    fromShopId,
                    toShopId,
                    fruitId,
                    request.getQuantity(),
                    nullToEmpty(request.getStatus()),
                    ApiDateFormatter.toApiString(request.getCreatedAt()),
                    identities.reference("borrow", requestId),
                    identities.shop(fromShopId),
                    identities.shop(toShopId),
                    identities.fruit(fruitId)
            ));
        }
        return items;
    }

    private static List<ReservationItem> toReservationItems(List<ReserveBean> reservations, EntityIdentityDirectory identities) {
        List<ReservationItem> items = new ArrayList<>(reservations.size());
        for (ReserveBean reserve : reservations) {
            String reservationId = nullToEmpty(reserve.getReservationId());
            String fruitId = nullToEmpty(reserve.getFruitId());
            String shopId = nullToEmpty(reserve.getShopId());
            items.add(new ReservationItem(
                    reservationId,
                    fruitId,
                    shopId,
                    nullToEmpty(reserve.getQuantity()),
                    nullToEmpty(reserve.getStatus()),
                    ApiDateFormatter.toApiString(reserve.getReserveDate()),
                    identities.reference("reserve", reservationId),
                    identities.fruit(fruitId),
                    identities.shop(shopId)
            ));
        }
        return items;
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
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

    private record RequestsPayload(
            String viewMode,
            List<String> allowedSections,
            RequestsCapabilities capabilities,
            RequestsSummary summary,
            BorrowPayload borrow,
            ReservationPayload reservations
    ) {
    }

    private record RequestsCapabilities(
            boolean canCreateBorrow,
            boolean canApproveBorrow,
            boolean canRejectBorrow,
            boolean canCancelBorrow,
            boolean canCreateReservation,
            boolean canCancelReservation
    ) {
    }

    private record RequestsSummary(
            int inboxCount,
            int outboxCount,
            int reservationCount,
            int pendingApprovalCount
    ) {
    }

    private record BorrowPayload(
            List<BorrowItem> inbox,
            List<BorrowItem> outbox,
            List<BorrowItem> network
    ) {
    }

    private record ReservationPayload(
            List<ReservationItem> mine,
            List<ReservationItem> network
    ) {
    }

    private record BorrowItem(
            String requestId,
            String fromShopId,
            String toShopId,
            String fruitId,
            int quantity,
            String status,
            String createdAt,
            EntityIdentity request,
            EntityIdentity fromShop,
            EntityIdentity toShop,
            EntityIdentity fruit
    ) {
    }

    private record ReservationItem(
            String reservationId,
            String fruitId,
            String shopId,
            String quantity,
            String status,
            String reserveDate,
            EntityIdentity reservation,
            EntityIdentity fruit,
            EntityIdentity shop
    ) {
    }
}
