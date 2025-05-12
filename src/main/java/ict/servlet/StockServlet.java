/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ict.servlet;

/**
 *
 * @author denys
 */

import ict.bean.StockBean;
import ict.db.StockDB;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.ArrayList;


@WebServlet("/stock")
public class StockServlet extends HttpServlet {
    private StockDB db;

    public void init() {
        String dburl = getServletContext().getInitParameter("dbUrl");
        String dbUser = getServletContext().getInitParameter("dbUser");
        String dbPassword = getServletContext().getInitParameter("dbPassword");
        db = new StockDB(dburl, dbUser, dbPassword);
    }

    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        HttpSession session = req.getSession();
        String locationId = (String) session.getAttribute("shopId");

        if (locationId == null) {
            res.sendRedirect("login.jsp");
            return;
        }

        String action = req.getParameter("action");

        if ("edit".equals(action)) {
            String stockId = req.getParameter("stockId");
            StockBean stock = db.getStockById(stockId);
            req.setAttribute("editStock", stock);
        } else if ("delete".equals(action)) {
            String stockId = req.getParameter("stockId");
            db.deleteStock(stockId);
        }

        ArrayList<StockBean> stocks = db.getStocksByLocation(locationId);
        req.setAttribute("stocks", stocks);

        // ✅ Forward to updated JSP name
        req.getRequestDispatcher("storeStock.jsp").forward(req, res);
    }

    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        String stockId = req.getParameter("stockId");
        String fruitId = req.getParameter("fruitId");
        int quantity = Integer.parseInt(req.getParameter("quantity"));

        HttpSession session = req.getSession();
        String locationId = (String) session.getAttribute("shopId");

        if (locationId == null) {
            res.sendRedirect("login.jsp");
            return;
        }

        StockBean stock = new StockBean();
        stock.setStockId(stockId);
        stock.setFruitId(fruitId);
        stock.setQuantity(quantity);
        stock.setLocationId(locationId);
        stock.setLocationType("Shop");

        if (req.getParameter("isEdit") != null) {
            db.updateStock(stock);
        } else {
            db.addStock(stock);
        }

        res.sendRedirect("stock");
    }
}