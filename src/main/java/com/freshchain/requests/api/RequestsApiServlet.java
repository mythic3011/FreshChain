package com.freshchain.requests.api;

import com.freshchain.bean.BorrowRequestBean;
import com.freshchain.bean.ReserveBean;
import com.freshchain.bean.UserBean;
import com.freshchain.requests.service.BorrowRequestService;
import com.freshchain.requests.service.ReservationService;
import com.freshchain.requests.web.RequestsWebDependencies;
import com.freshchain.shared.web.ApiWeb;
import com.freshchain.shared.web.ApiServletSupport;
import com.freshchain.shared.web.DomainKeys;
import com.freshchain.shared.web.DomainValidation;
import com.freshchain.shared.web.DomainTypes;
import com.freshchain.shared.web.RolePolicy;
import com.freshchain.shared.web.api.RequestsApiDtos.BorrowItem;
import com.freshchain.shared.web.api.RequestsApiDtos.BorrowPayload;
import com.freshchain.shared.web.api.RequestsApiDtos.RequestsData;
import com.freshchain.shared.web.api.RequestsApiDtos.ReservationItem;
import com.freshchain.shared.web.docs.ApiEndpoint;
import com.freshchain.shared.web.api.RequestsActionRequest;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@WebServlet(name = "RequestsApiServlet", urlPatterns = ApiWeb.Route.REQUESTS)
public class RequestsApiServlet extends ApiServletSupport {
    private BorrowRequestService borrowRequestService;
    private ReservationService reservationService;

    @Override
    public void init() {
        RequestsWebDependencies deps = RequestsWebDependencies.from(getServletContext());
        borrowRequestService = deps.borrowRequestService();
        reservationService = deps.reservationService();
    }

    @Override
    @ApiEndpoint(
            method = "GET",
            summary = "Requests module payload",
            responseType = RequestsData.class,
            responseExample = "api-docs/examples/requests-get-response.json",
            tags = {"requests"}
    )
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (requireApiRole(req, resp, RolePolicy.REQUESTS_VIEWERS) == null) {
            return;
        }

        UserBean user = authenticatedUser(req);
        String shopId = resolveShopId(user);
        if (shopId == null || shopId.isBlank()) {
            writeJson(req, resp, ApiWeb.unavailable(
                    ApiWeb.Module.REQUESTS,
                    new RequestsData(new BorrowPayload(ApiWeb.emptyList(), ApiWeb.emptyList()), ApiWeb.emptyList())
            ));
            return;
        }

        BorrowRequestService.BorrowRequestView borrowView = borrowRequestService.getBorrowRequestsForShop(shopId);
        List<ReserveBean> reservations = reservationService.getReservationsByShopId(shopId);

        writeJson(req, resp, ApiWeb.ready(
                ApiWeb.Module.REQUESTS,
                new RequestsData(
                        new BorrowPayload(toBorrowItems(borrowView.sent()), toBorrowItems(borrowView.received())),
                        toReservationItems(reservations)
                )
        ));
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

        String shopId = resolveShopId(user);
        if (shopId == null || shopId.isBlank()) {
            writeJson(req, resp, ApiWeb.unavailable(ApiWeb.Module.REQUESTS, ApiWeb.actionResult(false, action)));
            return;
        }

        boolean success;
        try {
            switch (action.toLowerCase()) {
                case DomainKeys.Action.CREATE -> {
                    String toShopId = DomainValidation.requireId(body.fromShopId(), DomainKeys.Param.FROM_SHOP_ID);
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
                    String quantity = body.quantity() == null ? null : String.valueOf(body.quantity());
                    if (quantity == null || quantity.isBlank()) {
                        writeBadRequestProblem(req, resp, "Missing required field: quantity");
                        return;
                    }
                    String reserveDateRaw = body.reserveDate();
                    LocalDate reserveDate = LocalDate.parse(reserveDateRaw);
                    String status = body.status();
                    if (status == null || status.isBlank()) {
                        status = "Pending";
                    }
                    success = reservationService.createReservation(
                            reservationId,
                            fruitId,
                            shopId,
                            quantity,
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

    private static String resolveShopId(UserBean user) {
        if (user == null) {
            return null;
        }
        if (DomainTypes.Role.STORE_STAFF.equals(user.getRole()) || DomainTypes.Role.ADMIN.equals(user.getRole())) {
            return user.getStore_id();
        }
        return null;
    }

    private static List<BorrowItem> toBorrowItems(List<BorrowRequestBean> requests) {
        List<BorrowItem> items = new ArrayList<>(requests.size());
        for (BorrowRequestBean request : requests) {
            items.add(new BorrowItem(
                    nullToEmpty(request.getRequestId()),
                    nullToEmpty(request.getFromShopId()),
                    nullToEmpty(request.getToShopId()),
                    nullToEmpty(request.getFruitId()),
                    request.getQuantity(),
                    nullToEmpty(request.getStatus()),
                    toIso(request.getCreatedAt())
            ));
        }
        return items;
    }

    private static List<ReservationItem> toReservationItems(List<ReserveBean> reservations) {
        List<ReservationItem> items = new ArrayList<>(reservations.size());
        for (ReserveBean reserve : reservations) {
            items.add(new ReservationItem(
                    nullToEmpty(reserve.getReservationId()),
                    nullToEmpty(reserve.getFruitId()),
                    nullToEmpty(reserve.getShopId()),
                    nullToEmpty(reserve.getQuantity()),
                    nullToEmpty(reserve.getStatus()),
                    toIso(reserve.getReserveDate())
            ));
        }
        return items;
    }

    private static String toIso(Date date) {
        return date == null ? "" : Instant.ofEpochMilli(date.getTime()).toString();
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
