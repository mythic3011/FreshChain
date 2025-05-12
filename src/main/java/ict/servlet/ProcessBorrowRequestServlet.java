/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package ict.servlet;

import ict.db.StockDB;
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
@WebServlet("/processBorrowRequest")
public class ProcessBorrowRequestServlet extends HttpServlet {
    private StockDB stockDB;

    public void init() {
        String dburl = getServletContext().getInitParameter("dbUrl");
        String dbUser = getServletContext().getInitParameter("dbUser");
        String dbPassword = getServletContext().getInitParameter("dbPassword");
        stockDB = new StockDB(dburl, dbUser, dbPassword);
    }

      protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String requestId = request.getParameter("requestId");
        String action = request.getParameter("action");
        String shopId = (String) request.getSession().getAttribute("shopId");

        if (shopId == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        boolean approve = "approve".equals(action);
        stockDB.processBorrowRequest(requestId, shopId, approve);
        response.sendRedirect("viewAllBorrowRequests");
    }

}