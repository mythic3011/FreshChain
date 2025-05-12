/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package ict.servlet;

import ict.bean.BorrowRequestBean;
import ict.db.StockDB;

import java.io.IOException;
import java.io.PrintWriter;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.util.UUID;

/**
 * @author denys
 */
@WebServlet("/createBorrowRequest")
public class CreateBorrowRequestServlet extends HttpServlet {
    private StockDB db;

    public void init() {
        String dburl = getServletContext().getInitParameter("dbUrl");
        String dbUser = getServletContext().getInitParameter("dbUser");
        String dbPassword = getServletContext().getInitParameter("dbPassword");
        db = new StockDB(dburl, dbUser, dbPassword);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String toShopId = (String) request.getSession().getAttribute("shopId");
        String fromShopId = request.getParameter("fromShopId");
        String fruitId = request.getParameter("fruitId");
        int quantity = Integer.parseInt(request.getParameter("quantity"));

        BorrowRequestBean req = new BorrowRequestBean();
        req.setRequestId(UUID.randomUUID().toString());
        req.setFromShopId(fromShopId);
        req.setToShopId(toShopId);
        req.setFruitId(fruitId);
        req.setQuantity(quantity);

        boolean success = db.createBorrowRequest(req);
        response.sendRedirect("viewOtherShopStocks.jsp?borrowRequest=" + (success ? "success" : "fail"));
    }
}
