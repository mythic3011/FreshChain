package ict.servlet;

import ict.bean.BorrowRequestBean;
import ict.bean.ReserveBean;
import ict.db.StockDB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet("/WarehouseDelivery")
public class WarehouseDeliveryServlet extends HttpServlet {
    private StockDB db;

    @Override
    public void init() {
        String dburl = getServletContext().getInitParameter("dbUrl");
        String dbUser = getServletContext().getInitParameter("dbUser");
        String dbPassword = getServletContext().getInitParameter("dbPassword");
        db = new StockDB(dburl, dbUser, dbPassword);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        List<ReserveBean> reservations = db.getAllPendingReservations();
        List<BorrowRequestBean> borrowRequests = db.getAllApprovedBorrowRequests();

        request.setAttribute("reservations", reservations);
        request.setAttribute("borrowRequests", borrowRequests);

        request.getRequestDispatcher("/delivery/delivery/WarehouseDelivery.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        String type = request.getParameter("type");
        String id = request.getParameter("id");

        boolean success = false;

        if ("reservation".equals(type)) {
            success = db.markReservationDelivered(id);
        } else if ("borrow".equals(type)) {
            success = db.markBorrowDelivered(id);
        }

        response.sendRedirect("WarehouseDelivery?delivery=" + (success ? "success" : "fail"));
    }
}
