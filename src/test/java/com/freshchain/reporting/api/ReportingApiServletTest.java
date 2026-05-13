package com.freshchain.reporting.api;

import com.freshchain.bean.ReserveBean;
import com.freshchain.bean.UserBean;
import com.freshchain.reporting.repository.ReserveNeedsReportRepository;
import com.freshchain.reporting.service.ReserveNeedsReportService;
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
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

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
    void toIsoShouldReturnNullForNullInput() throws Exception {
        assertNull(invokeToIso(null));
    }

    @Test
    void doGetShouldReturn200ForShopFilter() throws Exception {
        ReportingApiServlet servlet = new ReportingApiServlet();
        setReserveNeedsReportService(servlet, serviceWithSqlDateReservation());

        AtomicInteger statusCode = new AtomicInteger(-1);
        StringWriter body = new StringWriter();

        HttpServletRequest request = mockRequest(
                Map.of(DomainKeys.Param.FILTER_TYPE, "shop"),
                "/api/v1/reporting",
                authenticatedSession(RoleNames.ADMIN)
        );
        HttpServletResponse response = mockResponse(statusCode, body);

        servlet.doGet(request, response);

        assertEquals(HttpServletResponse.SC_OK, statusCode.get());
    }

    private static String invokeToIso(Object value) throws Exception {
        Method method = ReportingApiServlet.class.getDeclaredMethod("toIso", Object.class);
        method.setAccessible(true);
        return (String) method.invoke(null, value);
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
            public List<ReserveBean> getReservationsByCity(String cityName) {
                return List.of(sampleReserve());
            }

            @Override
            public List<ReserveBean> getReservationsByCountry(String countryName) {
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
                    if ("toString".equals(method.getName())) {
                        return "MockHttpSession";
                    }
                    return defaultValue(method.getReturnType());
                }
        );
    }

    private static HttpServletRequest mockRequest(Map<String, String> params, String requestUri, HttpSession session) {
        InvocationHandler handler = (proxy, method, args) -> {
            switch (method.getName()) {
                case "getParameter":
                    return params.get((String) args[0]);
                case "getSession":
                    if (args != null && args.length == 1 && Boolean.FALSE.equals(args[0])) {
                        return session;
                    }
                    return session;
                case "getRequestURI":
                    return requestUri;
                case "getAttribute":
                    return null;
                case "toString":
                    return "MockHttpServletRequest";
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
                case "toString":
                    return "MockHttpServletResponse";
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
}
