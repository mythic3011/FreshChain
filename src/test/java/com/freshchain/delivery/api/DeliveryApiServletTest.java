package com.freshchain.delivery.api;

import com.freshchain.bean.BorrowRequestBean;
import com.freshchain.bean.DeliveryBean;
import com.freshchain.bean.ReserveBean;
import com.freshchain.bean.UserBean;
import com.freshchain.delivery.repository.DeliveryWorkflowRepository;
import com.freshchain.delivery.service.DeliveryWorkflowService;
import com.freshchain.shared.web.DomainKeys;
import com.freshchain.shared.web.RoleNames;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DeliveryApiServletTest {

    @Test
    void doGetShouldReturn200ForAdminRole() throws Exception {
        DeliveryApiServlet servlet = new DeliveryApiServlet();
        setDeliveryWorkflowService(servlet, new DeliveryWorkflowService(new FakeDeliveryWorkflowRepository()));

        AtomicInteger statusCode = new AtomicInteger(-1);
        StringWriter body = new StringWriter();

        HttpServletRequest request = mockRequest("/api/v1/delivery", authenticatedSession(RoleNames.ADMIN));
        HttpServletResponse response = mockResponse(statusCode, body);

        servlet.doGet(request, response);

        assertEquals(HttpServletResponse.SC_OK, statusCode.get());
        assertTrue(body.toString().contains("2026-05-14"));
    }

    private static void setDeliveryWorkflowService(DeliveryApiServlet servlet, DeliveryWorkflowService service) throws Exception {
        Field field = DeliveryApiServlet.class.getDeclaredField("deliveryWorkflowService");
        field.setAccessible(true);
        field.set(servlet, service);
    }

    private static HttpSession authenticatedSession(String role) {
        UserBean user = new UserBean();
        user.setRole(role);
        return (HttpSession) Proxy.newProxyInstance(
                HttpSession.class.getClassLoader(),
                new Class[]{HttpSession.class},
                (proxy, method, args) -> {
                    if ("getAttribute".equals(method.getName()) && args != null && args.length == 1
                            && Objects.equals(DomainKeys.Attr.USER, args[0])) {
                        return user;
                    }
                    return defaultValue(method.getReturnType());
                }
        );
    }

    private static HttpServletRequest mockRequest(String requestUri, HttpSession session) {
        InvocationHandler handler = (proxy, method, args) -> {
            switch (method.getName()) {
                case "getSession":
                    return session;
                case "getRequestURI":
                    return requestUri;
                case "getPathInfo":
                    return "/";
                case "getAttribute":
                    return null;
                default:
                    return defaultValue(method.getReturnType());
            }
        };
        return (HttpServletRequest) Proxy.newProxyInstance(
                HttpServletRequest.class.getClassLoader(),
                new Class[]{HttpServletRequest.class},
                handler
        );
    }

    private static HttpServletResponse mockResponse(AtomicInteger statusCode, StringWriter body) {
        PrintWriter writer = new PrintWriter(body);
        InvocationHandler handler = (proxy, method, args) -> {
            switch (method.getName()) {
                case "setStatus":
                    statusCode.set((Integer) args[0]);
                    return null;
                case "getWriter":
                    return writer;
                default:
                    return defaultValue(method.getReturnType());
            }
        };
        return (HttpServletResponse) Proxy.newProxyInstance(
                HttpServletResponse.class.getClassLoader(),
                new Class[]{HttpServletResponse.class},
                handler
        );
    }

    private static Object defaultValue(Class<?> type) {
        if (type == null || !type.isPrimitive()) {
            return null;
        }
        if (type == boolean.class) {
            return false;
        }
        if (type == byte.class) {
            return (byte) 0;
        }
        if (type == short.class) {
            return (short) 0;
        }
        if (type == int.class) {
            return 0;
        }
        if (type == long.class) {
            return 0L;
        }
        if (type == float.class) {
            return 0f;
        }
        if (type == double.class) {
            return 0d;
        }
        if (type == char.class) {
            return '\0';
        }
        return null;
    }

    private static final class FakeDeliveryWorkflowRepository implements DeliveryWorkflowRepository {
        @Override
        public boolean createDelivery(String type, String referenceId, String fruitId, String fromLocation, String toLocation) {
            return true;
        }

        @Override
        public boolean markDeliveryAsDelivered(String type, String referenceId) {
            return true;
        }

        @Override
        public String getFruitIdByReservationId(String reservationId) {
            return "F1";
        }

        @Override
        public String getFruitIdByBorrowRequestId(String requestId) {
            return "F1";
        }

        @Override
        public String getShopIdByReservationId(String reservationId) {
            return "S1";
        }

        @Override
        public String[] getShopsByBorrowRequestId(String requestId) {
            return new String[]{"S1", "S2"};
        }

        @Override
        public int getQuantityByReservationId(String reservationId) {
            return 1;
        }

        @Override
        public int getQuantityByBorrowRequestId(String requestId) {
            return 1;
        }

        @Override
        public String getCentralWarehouseByFruitId(String fruitId) {
            return "W1";
        }

        @Override
        public boolean updateReservationStatus(String reservationId, String status) {
            return true;
        }

        @Override
        public boolean updateBorrowStatus(String requestId, String status) {
            return true;
        }

        @Override
        public boolean updateStockQuantity(String locationType, String locationId, String fruitId, int delta) {
            return true;
        }

        @Override
        public boolean markReservationDelivered(String reservationId) {
            return true;
        }

        @Override
        public boolean markBorrowDelivered(String requestId) {
            return true;
        }

        @Override
        public List<ReserveBean> getAllPendingReservations() {
            return List.of();
        }

        @Override
        public List<BorrowRequestBean> getAllApprovedBorrowRequests() {
            return List.of();
        }

        @Override
        public List<ReserveBean> getReservationsByStatuses(List<String> statuses) {
            ReserveBean reserve = new ReserveBean();
            reserve.setReservationId("R1");
            reserve.setFruitId("F1");
            reserve.setShopId("S1");
            reserve.setQuantity("2");
            reserve.setStatus("Pending");
            reserve.setReserveDate(java.sql.Date.valueOf("2026-05-14"));
            return List.of(reserve);
        }

        @Override
        public List<BorrowRequestBean> getBorrowRequestsByStatuses(List<String> statuses) {
            BorrowRequestBean borrow = new BorrowRequestBean();
            borrow.setRequestId("B1");
            borrow.setFruitId("F1");
            borrow.setFromShopId("S1");
            borrow.setToShopId("S2");
            borrow.setStatus("Approved");
            borrow.setCreatedAt(Timestamp.from(Instant.parse("2026-05-14T00:00:00Z")));
            return List.of(borrow);
        }

        @Override
        public List<DeliveryBean> getAllDeliveries() {
            DeliveryBean delivery = new DeliveryBean();
            delivery.setDeliveryId("D1");
            delivery.setType("Borrow");
            delivery.setReferenceId("B1");
            delivery.setFruitId("F1");
            delivery.setFromLocation("S1");
            delivery.setToLocation("S2");
            delivery.setDeliveredAt(Timestamp.from(Instant.parse("2026-05-14T01:00:00Z")));
            return List.of(delivery);
        }
    }
}
