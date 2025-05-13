<%@ page import="java.util.*, ict.bean.DeliveryBean" %>
<%@ page import="ict.db.DeliveryDB" %>
<%@ page import="ict.db.StockDB" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    String dbUrl = application.getInitParameter("dbUrl");
    String dbUser = application.getInitParameter("dbUser");
    String dbPassword = application.getInitParameter("dbPassword");

    DeliveryDB deliveryDB = new DeliveryDB(dbUrl, dbUser, dbPassword);
    List<DeliveryBean> deliveries = deliveryDB.getAllDeliveries();
    StockDB stockDB = new StockDB(dbUrl, dbUser, dbPassword);
%>
<!DOCTYPE html>
<html>
<head>
    <title>Deliveries</title>
    <style>
        table { border-collapse: collapse; width: 100%; margin: 20px 0; }
        th, td { border: 1px solid #ddd; padding: 8px; text-align: center; }
        th { background-color: #f2f2f2; }
        .delivered { background-color: #d4edda; }
        .delivering { background-color: #fff3cd; }
    </style>
</head>
<body>
    <h1>📦 Delivery Records</h1>

    <h2>🚚 Delivering</h2>
    <table>
        <tr>
            <th>ID</th><th>Fruit ID</th><th>Type</th><th>Reference</th><th>From</th><th>To</th><th>Created At</th><th>Action</th>
        </tr>
        <%
            for (DeliveryBean d : deliveries) {
                String status = "";
                String type = d.getType();
                String refId = d.getReferenceId();

                if ("Reservation".equalsIgnoreCase(type)) {
                    status = stockDB.getReservationStatus(refId);
                } else if ("Borrow".equalsIgnoreCase(type)) {
                    status = stockDB.getBorrowStatus(refId);
                }

                if ("Delivering".equalsIgnoreCase(status)) {
        %>
        <tr class="delivering">
            <td><%= d.getDeliveryId() %></td>
            <td><%= d.getFruitId() %></td>
            <td><%= d.getType() %></td>
            <td><%= d.getReferenceId() %></td>
            <td><%= d.getFromLocation() %></td>
            <td><%= d.getToLocation() %></td>
            <td><%= d.getDeliveredAt() %></td>
            <td>
                <!-- ✅ Finish Delivery Button -->
                <form method="post" action="Delivery">
                    <input type="hidden" name="action" value="finish"/>
                    <input type="hidden" name="type" value="<%= d.getType() %>"/>
                    <input type="hidden" name="referenceId" value="<%= d.getReferenceId() %>"/>
                    <button type="submit">Finish Delivery</button>
                </form>
            </td>
        </tr>
        <%
                }
            }
        %>
    </table>

    <h2>✅ Delivered</h2>
    <table>
        <tr>
            <th>ID</th><th>Fruit ID</th><th>Type</th><th>Reference</th><th>From</th><th>To</th><th>Created At</th><th>Delivered Time</th>
        </tr>
        <%
            for (DeliveryBean d : deliveries) {
                String status = "";
                String type = d.getType();
                String refId = d.getReferenceId();

                if ("Reservation".equalsIgnoreCase(type)) {
                    status = stockDB.getReservationStatus(refId);
                } else if ("Borrow".equalsIgnoreCase(type)) {
                    status = stockDB.getBorrowStatus(refId);
                }

                if ("Delivered".equalsIgnoreCase(status)) {
        %>
        <tr class="delivered">
            <td><%= d.getDeliveryId() %></td>
            <td><%= d.getFruitId() %></td>
            <td><%= d.getType() %></td>
            <td><%= d.getReferenceId() %></td>
            <td><%= d.getFromLocation() %></td>
            <td><%= d.getToLocation() %></td>
            <td><%= d.getDeliveredAt() %></td>
            <td><%= d.getDeliveredTime() != null ? d.getDeliveredTime() : "-" %></td>
        </tr>
        <%
                }
            }
        %>
    </table>
</body>
</html>