/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ict.servlet;

/**
 * @author denys
 */

import ict.bean.CountryFruitNeedBean;
import ict.bean.CountryFruitStockBean;
import ict.bean.StockBean;
import ict.bean.UserBean;
import ict.db.StockDB;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

public class WarehouseServlet extends HttpServlet {
    private StockDB db;

    @Override
    public void init() throws ServletException {
        String dburl = getServletContext().getInitParameter("dbUrl");
        String dbuser = getServletContext().getInitParameter("dbUser");
        String dbpass = getServletContext().getInitParameter("dbPassword");
        db = new StockDB(dburl, dbuser, dbpass);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        UserBean user = (UserBean) session.getAttribute("user");

        if (user == null || !"WarehouseStaff".equals(user.getRole())) {
            response.sendRedirect("auth/auth/login.jsp");
            return;
        }

        loadDataAndForward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        UserBean user = (UserBean) session.getAttribute("user");

        if (user == null || !"WarehouseStaff".equals(user.getRole())) {
            response.sendRedirect("auth/auth/login.jsp");
            return;
        }

        String action = request.getParameter("action");

        if ("checkin".equals(action)) {
            StockBean stock = new StockBean();
            stock.setStockId(request.getParameter("stockId"));
            stock.setLocationType(request.getParameter("locationType"));
            stock.setLocationId(request.getParameter("locationId"));
            stock.setFruitId(request.getParameter("fruitId"));

            try {
                int quantity = Integer.parseInt(request.getParameter("quantity"));
                stock.setQuantity(quantity);

                StockBean existingStock = db.getStockById(stock.getStockId());
                if (existingStock != null) {
                    db.updateStock(stock);
                } else {
                    db.addStock(stock);
                }
            } catch (NumberFormatException e) {
                request.setAttribute("error", "Invalid quantity format");
            }
        }

        loadDataAndForward(request, response);
    }

    private void loadDataAndForward(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<StockBean> allStock = db.getStocksByLocation("all");
        List<CountryFruitNeedBean> needsByCountry = db.getTotalNeedsByCountry();
        List<CountryFruitStockBean> stockByCountry = db.getTotalStockByCountry();

        request.setAttribute("allStock", allStock);
        request.setAttribute("needsByCountry", needsByCountry);
        request.setAttribute("stockByCountry", stockByCountry);

        RequestDispatcher dispatcher = request.getRequestDispatcher("warehouse/warehouse/WarehouseStaffMain.jsp");
        dispatcher.forward(request, response);
    }
}
