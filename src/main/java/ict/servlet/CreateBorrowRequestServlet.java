/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package ict.servlet;

import ict.bean.BorrowRequestBean;
import ict.db.StockDB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.UUID;

/**
 * @author denys
 */

@WebServlet("/createBorrowRequest")
public class CreateBorrowRequestServlet extends HttpServlet {
    private StockDB db;

    @Override
    public void init() {
        String dburl = getServletContext().getInitParameter("dbUrl");
        String dbUser = getServletContext().getInitParameter("dbUser");
        String dbPassword = getServletContext().getInitParameter("dbPassword");
        db = new StockDB(dburl, dbUser, dbPassword);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        try {
            String fromShopId = (String) request.getSession().getAttribute("shopId");
            String  toShopId= request.getParameter("fromShopId");
            String fruitId = request.getParameter("fruitId");
            int quantity = Integer.parseInt(request.getParameter("quantity"));

            String requestId = generateUniqueBorrowId();
            BorrowRequestBean req = new BorrowRequestBean();
            req.setRequestId(requestId);
            req.setFromShopId(fromShopId);
            req.setToShopId(toShopId);
            req.setFruitId(fruitId);
            req.setQuantity(quantity);

            boolean success = db.createBorrowRequest(req);
            response.sendRedirect("store/store/viewOtherShopStocks.jsp?borrowRequest=" + (success ? "success" : "fail"));
        } catch (SQLException ex) {
        }
    }

    private String generateUniqueBorrowId() throws SQLException, IOException {
        String id;
        int attempts = 0;
        do {
            UUID uuid = UUID.randomUUID();
            int number = Math.abs(uuid.hashCode()) % 10000; // 0-9999
            id = String.format("B%04d", number);
            attempts++;

            if (attempts > 10000) {
                throw new RuntimeException("Unable to generate unique borrow ID after 10000 attempts");
            }

        } while (db.checkBorrowIdExists(id));

        return id;
    }
}
