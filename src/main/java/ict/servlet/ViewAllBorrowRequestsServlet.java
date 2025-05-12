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
import ict.db.StockDB;
import ict.bean.BorrowRequestBean;


import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/viewAllBorrowRequests")
public class ViewAllBorrowRequestsServlet extends HttpServlet {
    private StockDB stockDB;

    public void init() {
        String dburl = getServletContext().getInitParameter("dbUrl");
        String dbUser = getServletContext().getInitParameter("dbUser");
        String dbPassword = getServletContext().getInitParameter("dbPassword");
        stockDB = new StockDB(dburl, dbUser, dbPassword);
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String shopId = (String) request.getSession().getAttribute("shopId");
        if (shopId == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        List<BorrowRequestBean> requests = stockDB.getBorrowRequestsByShopId(shopId);

        List<BorrowRequestBean> sent = new ArrayList<>();
        List<BorrowRequestBean> received = new ArrayList<>();

        for (BorrowRequestBean req : requests) {
            if (shopId.equals(req.getFromShopId())) {
                sent.add(req);
            } else {
                received.add(req);
            }
        }

        request.setAttribute("sentRequests", sent);
        request.setAttribute("receivedRequests", received);
        request.setAttribute("currentShopId", shopId);

        request.getRequestDispatcher("manageBorrowRequests.jsp").forward(request, response);
    }
}