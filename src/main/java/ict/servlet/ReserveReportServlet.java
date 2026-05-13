package ict.servlet;

import ict.bean.ReserveBean;
import ict.db.ReserveDB;
import jakarta.jws.WebService;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;

@WebService(name = "ReserveReportServlet")
public class ReserveReportServlet extends HttpServlet {
    private ReserveDB db;

    public void init() {
        String dbUrl = getServletContext().getInitParameter("dbUrl");
        String dbUser = getServletContext().getInitParameter("dbUser");
        String dbPass = getServletContext().getInitParameter("dbPassword");

        db = new ReserveDB(dbUrl, dbUser, dbPass);
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String filterType = request.getParameter("filterType");
        String filterValue = request.getParameter("filterValue");
        ArrayList<ReserveBean> reserveNeeds = new ArrayList<>();
        HashMap<String, Integer> aggregatedNeeds = new HashMap<>();

        System.out.println("ReserveReportServlet invoked via GET. FilterType: " + filterType + ", FilterValue: " + filterValue);

        if (filterType != null && filterValue != null && !filterValue.isEmpty()) {
            if ("shop".equals(filterType)) {
                System.out.println("Fetching reservations for shop: " + filterValue);
                reserveNeeds = db.getReservationsByShopId(filterValue);
                System.out.println("Found " + reserveNeeds.size() + " reservations for shop.");
                for (ReserveBean reserve : reserveNeeds) {
                    String key = reserve.getFruitId();
                    int qty = Integer.parseInt(reserve.getQuantity());
                    aggregatedNeeds.put(key, aggregatedNeeds.getOrDefault(key, 0) + qty);
                }
            } else if ("city".equals(filterType)) {
                System.out.println("Fetching reservations for city: " + filterValue);
                reserveNeeds = db.getReservationsByCity(filterValue);
                System.out.println("Found " + reserveNeeds.size() + " reservations for city.");
                for (ReserveBean reserve : reserveNeeds) {
                    String key = reserve.getFruitId();
                    int qty = Integer.parseInt(reserve.getQuantity());
                    aggregatedNeeds.put(key, aggregatedNeeds.getOrDefault(key, 0) + qty);
                }
            } else if ("country".equals(filterType)) {
                System.out.println("Fetching reservations for country: " + filterValue);
                reserveNeeds = db.getReservationsByCountry(filterValue);
                System.out.println("Found " + reserveNeeds.size() + " reservations for country.");
                for (ReserveBean reserve : reserveNeeds) {
                    String key = reserve.getFruitId();
                    int qty = Integer.parseInt(reserve.getQuantity());
                    aggregatedNeeds.put(key, aggregatedNeeds.getOrDefault(key, 0) + qty);
                }
            }
        } else {
            System.out.println("No filter provided, fetching all reservations.");
            reserveNeeds = db.getAllReservations();
            System.out.println("Found " + reserveNeeds.size() + " total reservations.");
            for (ReserveBean reserve : reserveNeeds) {
                String key = reserve.getFruitId();
                int qty = Integer.parseInt(reserve.getQuantity());
                aggregatedNeeds.put(key, aggregatedNeeds.getOrDefault(key, 0) + qty);
            }
        }

        request.setAttribute("reserveNeeds", reserveNeeds);
        request.setAttribute("aggregatedNeeds", aggregatedNeeds);

        System.out.println("Forwarding to reports/reports/reserveNeeds.jsp with " + reserveNeeds.size() + " records.");
        RequestDispatcher rd = request.getRequestDispatcher("reports/reports/reserveNeeds.jsp");
        rd.forward(request, response);
    }
    
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String filterType = request.getParameter("filterType");
        String filterValue = request.getParameter("filterValue");
        ArrayList<ReserveBean> reserveNeeds = new ArrayList<>();
        HashMap<String, Integer> aggregatedNeeds = new HashMap<>();

        System.out.println("ReserveReportServlet invoked via POST. FilterType: " + filterType + ", FilterValue: " + filterValue);

        if (filterType != null && filterValue != null && !filterValue.isEmpty()) {
            if ("shop".equals(filterType)) {
                System.out.println("Fetching reservations for shop: " + filterValue);
                reserveNeeds = db.getReservationsByShopId(filterValue);
                System.out.println("Found " + reserveNeeds.size() + " reservations for shop.");
                for (ReserveBean reserve : reserveNeeds) {
                    String key = reserve.getFruitId();
                    int qty = Integer.parseInt(reserve.getQuantity());
                    aggregatedNeeds.put(key, aggregatedNeeds.getOrDefault(key, 0) + qty);
                }
            } else if ("city".equals(filterType)) {
                System.out.println("Fetching reservations for city: " + filterValue);
                reserveNeeds = db.getReservationsByCity(filterValue);
                System.out.println("Found " + reserveNeeds.size() + " reservations for city.");
                for (ReserveBean reserve : reserveNeeds) {
                    String key = reserve.getFruitId();
                    int qty = Integer.parseInt(reserve.getQuantity());
                    aggregatedNeeds.put(key, aggregatedNeeds.getOrDefault(key, 0) + qty);
                }
            } else if ("country".equals(filterType)) {
                System.out.println("Fetching reservations for country: " + filterValue);
                reserveNeeds = db.getReservationsByCountry(filterValue);
                System.out.println("Found " + reserveNeeds.size() + " reservations for country.");
                for (ReserveBean reserve : reserveNeeds) {
                    String key = reserve.getFruitId();
                    int qty = Integer.parseInt(reserve.getQuantity());
                    aggregatedNeeds.put(key, aggregatedNeeds.getOrDefault(key, 0) + qty);
                }
            }
        } else {
            System.out.println("No filter provided, fetching all reservations.");
            reserveNeeds = db.getAllReservations();
            System.out.println("Found " + reserveNeeds.size() + " total reservations.");
            for (ReserveBean reserve : reserveNeeds) {
                String key = reserve.getFruitId();
                int qty = Integer.parseInt(reserve.getQuantity());
                aggregatedNeeds.put(key, aggregatedNeeds.getOrDefault(key, 0) + qty);
            }
        }

        request.setAttribute("reserveNeeds", reserveNeeds);
        request.setAttribute("aggregatedNeeds", aggregatedNeeds);

        System.out.println("Forwarding to reports/reports/reserveNeeds.jsp with " + reserveNeeds.size() + " records.");
        RequestDispatcher rd = request.getRequestDispatcher("reports/reports/reserveNeeds.jsp");
        rd.forward(request, response);
    }
}
