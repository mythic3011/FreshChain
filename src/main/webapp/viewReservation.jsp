<%-- 
    Document   : viewReservation
    Created on : Apr 24, 2025, 6:56:14?PM
    Author     : denys
--%>

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="ict.bean.ReserveBean" %>
<%@ page import="java.util.ArrayList" %>
<%@ page session="true" %>
<%
    ArrayList<ReserveBean> reservations = (ArrayList<ReserveBean>) request.getAttribute("reservations");
%>
<!DOCTYPE html>
<html>
<head>
    <title>My Reservations</title>
    <style>
        body { font-family: Arial; padding: 20px; }
        table { border-collapse: collapse; width: 100%; margin-top: 20px; }
        th, td { border: 1px solid #ccc; padding: 10px; text-align: center; }
        th { background-color: #f2f2f2; }
        .actions { margin-top: 20px; }
        button, a {
            padding: 10px 15px;
            margin-right: 10px;
            text-decoration: none;
            background-color: #007BFF;
            color: white;
            border: none;
            border-radius: 4px;
            cursor: pointer;
        }
        button:hover, a:hover {
            background-color: #0056b3;
        }
    </style>
</head>
<body>
    <h2>My Reservations</h2>

    <%
        if (reservations == null || reservations.isEmpty()) {
    %>
        <p>No reservations found for your shop.</p>
    <%
        } else {
    %>
        <table>
            <thead>
                <tr>
                    <th>Reservation ID</th>
                    <th>Fruit ID</th>
                    <th>Quantity</th>
                    <th>Reserve Date</th>
                    <th>Status</th>
                </tr>
            </thead>
            <tbody>
                <%
                    for (ReserveBean r : reservations) {
                %>
                <tr>
                    <td><%= r.getReservationId() %></td>
                    <td><%= r.getFruitId() %></td>
                    <td><%= r.getQuantity() %></td>
                    <td><%= r.getReserveDate() %></td>
                    <td><%= r.getStatus() %></td>
                </tr>
                <%
                    }
                %>
            </tbody>
        </table>
    <%
        }
    %>

    <div class="actions">
        <!-- ✅ Refresh button triggers GET request -->
        <form action="ReserveServlet" method="get" style="display:inline;">
            <button type="submit">🔄 Refresh</button>
        </form>

        <a href="createReservation.jsp">➕ Create New Reservation</a>
        <a href="StoreStaffMain.jsp">⬅ Back to Dashboard</a>
    </div>
</body>
</html>