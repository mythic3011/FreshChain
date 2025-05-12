/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package ict.servlet;

import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 *
 * @author denys
 */
import ict.bean.StockBean;
import ict.db.ShopDB;
import ict.db.StockDB;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.ArrayList;

@WebServlet("/viewOtherShopStocks")
public class OtherShopStockServlet extends HttpServlet {
    private StockDB stockDB;
    private ShopDB shopDB;

    public void init() throws ServletException {
        String dburl = getServletContext().getInitParameter("dbUrl");
        String dbUser = getServletContext().getInitParameter("dbUser");
        String dbPassword = getServletContext().getInitParameter("dbPassword");
        

        stockDB = new StockDB(dburl, dbUser, dbPassword);
        shopDB = new ShopDB(dburl, dbUser, dbPassword);
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("shopId") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        String currentShopId = (String) session.getAttribute("shopId");

        // ✅ Step 1: Get cityId using current shopId
        String cityId = shopDB.getCityIdByShopId(currentShopId);

        // ✅ Step 2: Use cityId to get stock from other shops in the same city
        ArrayList<StockBean> stockList = stockDB.getStocksFromOtherShopsInCity(cityId, currentShopId);

        // ✅ Step 3: Pass data to JSP
        request.setAttribute("stockList", stockList);
        request.setAttribute("cityId", cityId);
        request.getRequestDispatcher("/viewOtherShopStocks.jsp").forward(request, response);
    }
}