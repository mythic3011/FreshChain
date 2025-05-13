package ict.servlet;

import ict.db.DeliveryDB;
import ict.db.StockDB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;


@WebServlet("/Delivery")
public class DeliveryServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {

        String dbUrl = getServletContext().getInitParameter("dbUrl");
        String dbUser = getServletContext().getInitParameter("dbUser");
        String dbPassword = getServletContext().getInitParameter("dbPassword");

        DeliveryDB deliveryDB = new DeliveryDB(dbUrl, dbUser, dbPassword);
        StockDB stockDB = new StockDB(dbUrl, dbUser, dbPassword);

        String action = request.getParameter("action");
        String type = request.getParameter("type");
        String referenceId = request.getParameter("referenceId");

        boolean success = false;

        if ("start".equalsIgnoreCase(action)) {
            String fromLocation = null;
            String toLocation = null;
            String fruitId = null;

            if ("Reservation".equalsIgnoreCase(type)) {
                fruitId = stockDB.getFruitIdByReservationId(referenceId);

                try {
                    fromLocation = stockDB.getCentralWarehouseByFruitId(fruitId);
                } catch (Exception e) {
                    e.printStackTrace();
                    response.sendRedirect("WarehouseDelivery?delivery=fail");
                    return;
                }

                toLocation = stockDB.getShopIdByReservationId(referenceId);

            } else if ("Borrow".equalsIgnoreCase(type)) {
                String[] shops = stockDB.getShopsByBorrowRequestId(referenceId);
                if (shops != null) {
                    fromLocation = shops[0];
                    toLocation = shops[1];
                }
                fruitId = stockDB.getFruitIdByBorrowRequestId(referenceId);
            }

            if (fruitId != null && fromLocation != null && toLocation != null) {
                success = deliveryDB.createDelivery(type, referenceId, fruitId, fromLocation, toLocation);

                if (success) {
                    if ("Reservation".equalsIgnoreCase(type)) {
                        success = stockDB.updateReservationStatus(referenceId, "Delivering");
                    } else if ("Borrow".equalsIgnoreCase(type)) {
                        success = stockDB.updateBorrowStatus(referenceId, "Delivering");
                    }
                }
            }

            response.sendRedirect("WarehouseDelivery?delivery=" + (success ? "success" : "fail"));
            return;
        }

        if ("finish".equalsIgnoreCase(action)) {
            String fruitId = null;
            int quantity = 0;

            if ("Reservation".equalsIgnoreCase(type)) {
                fruitId = stockDB.getFruitIdByReservationId(referenceId);

                String fromWarehouse;
                try {
                    fromWarehouse = stockDB.getCentralWarehouseByFruitId(fruitId);
                } catch (Exception e) {
                    e.printStackTrace();
                    response.sendRedirect("WarehouseDelivery?finish=fail");
                    return;
                }

                String toShop = stockDB.getShopIdByReservationId(referenceId);
                quantity = stockDB.getQuantityByReservationId(referenceId);

                boolean decrease = false;
                boolean increase = false;

                try {
                    decrease = stockDB.updateStockQuantity("Warehouse", fromWarehouse, fruitId, -quantity); 
                    increase = stockDB.updateStockQuantity("Shop", toShop, fruitId, quantity);              
                } catch (Exception e) {
                    e.printStackTrace();
                    response.sendRedirect("WarehouseDelivery?finish=fail");
                    return;
                }

                success = decrease && increase && stockDB.updateReservationStatus(referenceId, "Delivered");

            } else if ("Borrow".equalsIgnoreCase(type)) {
                String[] shops = stockDB.getShopsByBorrowRequestId(referenceId);
                fruitId = stockDB.getFruitIdByBorrowRequestId(referenceId);
                quantity = stockDB.getQuantityByBorrowRequestId(referenceId);

                String fromShop = shops[0];
                String toShop = shops[1];

                boolean decrease = false;
                boolean increase = false;

                try {
                    decrease = stockDB.updateStockQuantity("Shop", fromShop, fruitId, -quantity); 
                    increase = stockDB.updateStockQuantity("Shop", toShop, fruitId, quantity);    
                } catch (Exception e) {
                    e.printStackTrace();
                    response.sendRedirect("WarehouseDelivery?finish=fail");
                    return;
                }

                success = decrease && increase && stockDB.updateBorrowStatus(referenceId, "Delivered");
            }

            if (success) {
                deliveryDB.markDeliveryAsDelivered(type, referenceId); // Optional: updates `delivered_time`
            }

            response.sendRedirect("WarehouseDelivery?finish=" + (success ? "success" : "fail"));
        }
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {
        doPost(request, response);
    }
}