package com.freshchain.requests.api;

import com.freshchain.bean.BorrowRequestBean;
import com.freshchain.bean.ReserveBean;
import com.freshchain.bean.UserBean;
import com.freshchain.requests.repository.BorrowRequestRepository;
import com.freshchain.requests.repository.ReservationRepository;
import com.freshchain.requests.service.BorrowRequestService;
import com.freshchain.requests.service.ReservationService;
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

class RequestsApiServletTest {

    @Test
    void doGetShouldReturn200ForAdminRole() throws Exception {
        RequestsApiServlet servlet = new RequestsApiServlet();
        setBorrowRequestService(servlet, new BorrowRequestService(new FakeBorrowRepository()));
        setReservationService(servlet, new ReservationService(new FakeReservationRepository()));

        AtomicInteger statusCode = new AtomicInteger(-1);
        StringWriter body = new StringWriter();

        HttpServletRequest request = mockRequest("/api/v1/requests", authenticatedSession(RoleNames.ADMIN));
        HttpServletResponse response = mockResponse(statusCode, body);

        servlet.doGet(request, response);

        assertEquals(HttpServletResponse.SC_OK, statusCode.get());
        assertTrue(body.toString().contains("\"reserveDate\":\"2026-05-14\""));
    }

    private static void setBorrowRequestService(RequestsApiServlet servlet, BorrowRequestService service) throws Exception {
        Field field = RequestsApiServlet.class.getDeclaredField("borrowRequestService");
        field.setAccessible(true);
        field.set(servlet, service);
    }

    private static void setReservationService(RequestsApiServlet servlet, ReservationService service) throws Exception {
        Field field = RequestsApiServlet.class.getDeclaredField("reservationService");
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

    private static final class FakeBorrowRepository implements BorrowRequestRepository {
        @Override
        public boolean create(BorrowRequestBean request) {
            return true;
        }

        @Override
        public boolean edit(BorrowRequestBean request) {
            return true;
        }

        @Override
        public List<BorrowRequestBean> list(String shopId) {
            return List.of(sampleBorrow());
        }

        @Override
        public boolean cancel(String requestId, String shopId) {
            return true;
        }

        @Override
        public boolean createBorrowRequest(BorrowRequestBean borrowRequestBean) {
            return true;
        }

        @Override
        public boolean checkBorrowIdExists(String requestId) {
            return false;
        }

        @Override
        public boolean processBorrowRequest(String requestId, String shopId, boolean approve) {
            return true;
        }

        @Override
        public boolean cancelBorrowRequest(String requestId, String shopId) {
            return true;
        }

        @Override
        public List<BorrowRequestBean> getBorrowRequestsByShopId(String shopId) {
            return List.of(sampleBorrow());
        }

        @Override
        public List<BorrowRequestBean> getAllBorrowRequests() {
            return List.of(sampleBorrow());
        }

        private BorrowRequestBean sampleBorrow() {
            BorrowRequestBean bean = new BorrowRequestBean();
            bean.setRequestId("B1");
            bean.setFromShopId("S1");
            bean.setToShopId("S2");
            bean.setFruitId("F1");
            bean.setQuantity(2);
            bean.setStatus("Pending");
            bean.setCreatedAt(Timestamp.from(Instant.parse("2026-05-14T00:00:00Z")));
            return bean;
        }
    }

    private static final class FakeReservationRepository implements ReservationRepository {
        @Override
        public boolean create(ReserveBean reservation) {
            return true;
        }

        @Override
        public boolean edit(ReserveBean reservation) {
            return true;
        }

        @Override
        public List<ReserveBean> list(String shopId) {
            return List.of(sampleReservation());
        }

        @Override
        public boolean cancel(String reservationId, String shopId) {
            return true;
        }

        @Override
        public void createReserveTable() {
        }

        @Override
        public boolean addReservation(ReserveBean reserveBean) {
            return true;
        }

        @Override
        public boolean cancelReservation(String reservationId, String shopId) {
            return true;
        }

        @Override
        public List<ReserveBean> getReservationsByShopId(String shopId) {
            return List.of(sampleReservation());
        }

        @Override
        public List<ReserveBean> getAllReservations() {
            return List.of(sampleReservation());
        }

        private ReserveBean sampleReservation() {
            ReserveBean bean = new ReserveBean();
            bean.setReservationId("R1");
            bean.setFruitId("F1");
            bean.setShopId("S1");
            bean.setQuantity("2");
            bean.setStatus("Pending");
            bean.setReserveDate(java.sql.Date.valueOf("2026-05-14"));
            return bean;
        }
    }
}
