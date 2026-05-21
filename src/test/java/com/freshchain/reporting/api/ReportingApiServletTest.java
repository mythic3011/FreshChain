package com.freshchain.reporting.api;

import com.freshchain.bean.DeliveryBean;
import com.freshchain.bean.ReserveBean;
import com.freshchain.bean.UserBean;
import com.freshchain.reporting.repository.ConsumptionReportRepository;
import com.freshchain.reporting.repository.ReserveNeedsReportRepository;
import com.freshchain.reporting.service.ConsumptionReportService;
import com.freshchain.reporting.service.ReportingInsightService;
import com.freshchain.reporting.service.ReserveNeedsReportService;
import com.freshchain.shared.web.DomainKeys;
import com.freshchain.shared.web.RoleNames;
import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReportingApiServletTest {
    @Test
    void toIsoShouldReturnSqlDateAsLocalDateString() throws Exception {
        String value = invokeToIso(java.sql.Date.valueOf("2026-05-13"));
        assertEquals("2026-05-13", value);
    }

    @Test
    void toIsoShouldReturnTimestampAsInstantString() throws Exception {
        Timestamp timestamp = Timestamp.from(Instant.parse("2026-05-13T08:09:10Z"));
        String value = invokeToIso(timestamp);
        assertEquals("2026-05-13T08:09:10Z", value);
    }

    @Test
    void toIsoShouldReturnEmptyForNullInput() throws Exception {
        assertEquals("", invokeToIso(null));
    }

    @Test
    void storeGetShouldForceShopScopeAndHideRawConsumptionRows() throws Exception {
        ReportingApiServlet servlet = newServlet();
        AtomicInteger statusCode = new AtomicInteger(-1);
        StringWriter body = new StringWriter();

        HttpServletRequest request = mockRequest(
                Map.of(),
                "/api/v1/reporting",
                null,
                authenticatedSession(RoleNames.STORE_STAFF, "S-001", "")
        );
        HttpServletResponse response = mockResponse(statusCode, body);

        servlet.doGet(request, response);

        String payload = body.toString();
        assertEquals(HttpServletResponse.SC_OK, statusCode.get());
        assertTrue(payload.contains("\"scopeType\":\"shop\""));
        assertTrue(payload.contains("\"scopeValue\":\"S-001\""));
        assertTrue(payload.contains("\"deliveries\":[]"));
    }

    @Test
    void warehouseGetShouldForceWarehouseScopeAndHideDemandRows() throws Exception {
        ReportingApiServlet servlet = newServlet();
        AtomicInteger statusCode = new AtomicInteger(-1);
        StringWriter body = new StringWriter();

        HttpServletRequest request = mockRequest(
                Map.of(),
                "/api/v1/reporting",
                null,
                authenticatedSession(RoleNames.WAREHOUSE_STAFF, "", "W-001")
        );
        HttpServletResponse response = mockResponse(statusCode, body);

        servlet.doGet(request, response);

        String payload = body.toString();
        assertEquals(HttpServletResponse.SC_OK, statusCode.get());
        assertTrue(payload.contains("\"scopeType\":\"warehouse\""));
        assertTrue(payload.contains("\"scopeValue\":\"W-001\""));
        assertTrue(payload.contains("\"reserveNeeds\":[]"));
        assertFalse(payload.contains("\"reservationId\":\"R1\""));
    }

    @Test
    void storePostQueryConsumptionShouldReturn403() throws Exception {
        ReportingApiServlet servlet = newServlet();
        AtomicInteger statusCode = new AtomicInteger(-1);
        StringWriter body = new StringWriter();

        HttpServletRequest request = mockRequest(
                Map.of(),
                "/api/v1/reporting",
                "/query",
                authenticatedSession(RoleNames.STORE_STAFF, "S-001", ""),
                "{\"section\":\"consumption\",\"scopeType\":\"none\",\"scopeValue\":\"\"}"
        );
        HttpServletResponse response = mockResponse(statusCode, body);

        servlet.doPost(request, response);
        assertEquals(HttpServletResponse.SC_FORBIDDEN, statusCode.get());
    }

    @Test
    void warehousePostQueryDemandShouldReturn403() throws Exception {
        ReportingApiServlet servlet = newServlet();
        AtomicInteger statusCode = new AtomicInteger(-1);
        StringWriter body = new StringWriter();

        HttpServletRequest request = mockRequest(
                Map.of(),
                "/api/v1/reporting",
                "/query",
                authenticatedSession(RoleNames.WAREHOUSE_STAFF, "", "W-001"),
                "{\"section\":\"demand\",\"scopeType\":\"none\",\"scopeValue\":\"\"}"
        );
        HttpServletResponse response = mockResponse(statusCode, body);

        servlet.doPost(request, response);
        assertEquals(HttpServletResponse.SC_FORBIDDEN, statusCode.get());
    }

    @Test
    void consumptionServiceShouldCallScopedQueryDeliveries() {
        RecordingConsumptionRepository repository = new RecordingConsumptionRepository();
        ConsumptionReportService service = new ConsumptionReportService(repository);
        service.queryConsumptionRecords("warehouse", "W-777", "all");
        assertEquals("warehouse", repository.lastScopeType);
        assertEquals("W-777", repository.lastScopeValue);
    }

    private static ReportingApiServlet newServlet() throws Exception {
        ReportingApiServlet servlet = new ReportingApiServlet();
        setReserveNeedsReportService(servlet, serviceWithSqlDateReservation());
        setConsumptionReportService(servlet, serviceWithDeliveryData());
        setReportingInsightService(servlet, new ReportingInsightService());
        return servlet;
    }

    private static String invokeToIso(Object value) {
        return com.freshchain.shared.web.api.ApiDateFormatter.toApiString(value);
    }

    private static ReserveNeedsReportService serviceWithSqlDateReservation() {
        ReserveNeedsReportRepository repository = new ReserveNeedsReportRepository() {
            @Override
            public List<ReserveBean> getAllReservations() {
                return List.of(sampleReserve());
            }

            @Override
            public List<ReserveBean> getReservationsByShopId(String shopId) {
                return List.of(sampleReserve());
            }

            @Override
            public List<ReserveBean> getReservationsByCityId(String cityId) {
                return List.of(sampleReserve());
            }

            @Override
            public List<ReserveBean> getReservationsByCountryId(String countryId) {
                return List.of(sampleReserve());
            }
        };
        return new ReserveNeedsReportService(repository);
    }

    private static ReserveBean sampleReserve() {
        ReserveBean reserve = new ReserveBean();
        reserve.setReservationId("R1");
        reserve.setFruitId("F1");
        reserve.setShopId("S1");
        reserve.setQuantity("2");
        reserve.setStatus("OPEN");
        reserve.setReserveDate(java.sql.Date.valueOf("2026-05-13"));
        return reserve;
    }

    private static void setReserveNeedsReportService(ReportingApiServlet servlet, ReserveNeedsReportService service) throws Exception {
        Field field = ReportingApiServlet.class.getDeclaredField("reserveNeedsReportService");
        field.setAccessible(true);
        field.set(servlet, service);
    }

    private static void setConsumptionReportService(ReportingApiServlet servlet, ConsumptionReportService service) throws Exception {
        Field field = ReportingApiServlet.class.getDeclaredField("consumptionReportService");
        field.setAccessible(true);
        field.set(servlet, service);
    }

    private static void setReportingInsightService(ReportingApiServlet servlet, ReportingInsightService service) throws Exception {
        Field field = ReportingApiServlet.class.getDeclaredField("reportingInsightService");
        field.setAccessible(true);
        field.set(servlet, service);
    }

    private static ConsumptionReportService serviceWithDeliveryData() {
        return new ConsumptionReportService(new RecordingConsumptionRepository());
    }

    private static HttpSession authenticatedSession(String role, String storeId, String warehouseId) {
        UserBean user = new UserBean();
        user.setRole(role);
        user.setStore_id(storeId);
        user.setWarehouse_id(warehouseId);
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

    private static HttpServletRequest mockRequest(Map<String, String> params, String requestUri, String pathInfo, HttpSession session) {
        return mockRequest(params, requestUri, pathInfo, session, null);
    }

    private static HttpServletRequest mockRequest(
            Map<String, String> params,
            String requestUri,
            String pathInfo,
            HttpSession session,
            String jsonBody
    ) {
        InvocationHandler handler = (proxy, method, args) -> {
            switch (method.getName()) {
                case "getParameter":
                    return params.get((String) args[0]);
                case "getSession":
                    return session;
                case "getRequestURI":
                    return requestUri;
                case "getPathInfo":
                    return pathInfo;
                case "getAttribute":
                    return null;
                case "getInputStream":
                    return inputStream(jsonBody == null ? "" : jsonBody);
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

    private static ServletInputStream inputStream(String body) {
        ByteArrayInputStream source = new ByteArrayInputStream(body.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        return new ServletInputStream() {
            @Override
            public int read() {
                return source.read();
            }

            @Override
            public boolean isFinished() {
                return source.available() == 0;
            }

            @Override
            public boolean isReady() {
                return true;
            }

            @Override
            public void setReadListener(ReadListener readListener) {
            }
        };
    }

    private static HttpServletResponse mockResponse(AtomicInteger statusCode, StringWriter body) {
        PrintWriter writer = new PrintWriter(body, true);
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

    private static final class RecordingConsumptionRepository implements ConsumptionReportRepository {
        private String lastScopeType;
        private String lastScopeValue;

        @Override
        public List<DeliveryBean> queryDeliveries(String scopeType, String scopeValue) {
            this.lastScopeType = scopeType;
            this.lastScopeValue = scopeValue;
            DeliveryBean delivery = new DeliveryBean();
            delivery.setDeliveryId("D1");
            delivery.setType("Borrow");
            delivery.setReferenceId("R1");
            delivery.setFruitId("F1");
            delivery.setFromLocation("W-001");
            delivery.setToLocation("S-001");
            delivery.setDeliveredAt(Timestamp.from(Instant.parse("2026-05-13T00:00:00Z")));
            delivery.setDeliveredTime(Timestamp.from(Instant.parse("2026-05-13T08:00:00Z")));
            return List.of(delivery);
        }
    }
}
