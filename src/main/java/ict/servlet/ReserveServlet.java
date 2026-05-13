/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ict.servlet;

/**
 * @author denys
 */

import ict.bean.ReserveBean;
import ict.db.ReserveDB;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

public class ReserveServlet extends HttpServlet {
    private ReserveDB db;

    public void init() {
        String dbUrl = getServletContext().getInitParameter("dbUrl");
        String dbUser = getServletContext().getInitParameter("dbUser");
        String dbPass = getServletContext().getInitParameter("dbPassword");

        db = new ReserveDB(dbUrl, dbUser, dbPass);
        db.createReserveTable();
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");

        if ("add".equals(action)) {
            HttpSession session = request.getSession();
            String shopId = (String) session.getAttribute("shopId");

            if (shopId == null) {
                response.sendRedirect("auth/auth/login.jsp");
                return;
            }

            String reservationId = request.getParameter("reservationId");
            String fruitId = request.getParameter("fruitId");
            String quantity = request.getParameter("quantity");
            String reserveDateStr = request.getParameter("reserveDate");
            String status = request.getParameter("status");

            try {
                Date reserveDate = new SimpleDateFormat("yyyy-MM-dd").parse(reserveDateStr);

                ReserveBean bean = new ReserveBean();
                bean.setReservationId(reservationId);
                bean.setFruitId(fruitId);
                bean.setShopId(shopId);
                bean.setQuantity(quantity);
                bean.setReserveDate(reserveDate);
                bean.setStatus(status);

                boolean success = db.addReservation(bean);
                request.setAttribute("message", success ? "Reservation created" : "Failed to create reservation.");

            } catch (Exception e) {
                request.setAttribute("message", "Error: " + e.getMessage());
            }

            RequestDispatcher rd = request.getRequestDispatcher("requests/requests/createReservation.jsp");
            rd.forward(request, response);
        }
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        String shopId = (String) session.getAttribute("shopId");

        if (shopId == null) {
            ict.bean.UserBean user = (ict.bean.UserBean) session.getAttribute("user");
            if (user != null && "StoreStaff".equals(user.getRole())) {
                shopId = user.getStore_id();
                session.setAttribute("shopId", shopId);
            } else {
                response.sendRedirect("auth/auth/login.jsp");
                return;
            }
        }

        ArrayList<ReserveBean> reservations = db.getReservationsByShopId(shopId);
        request.setAttribute("reservations", reservations);


        RequestDispatcher rd = request.getRequestDispatcher("requests/requests/viewReservation.jsp");
        rd.forward(request, response);
    }
}