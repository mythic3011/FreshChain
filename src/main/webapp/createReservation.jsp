<%-- 
    Document   : CreateReservation
    Created on : Apr 24, 2025, 6:55:35 PM
    Author     : denys
--%>

<%@ page language="java" contentType="text/html; charset=UTF-8" %>
<%@ page session="true" %>
<%
    String shopId = (String) session.getAttribute("shopId");
    if (shopId == null) {
        response.sendRedirect("login.jsp");
        return;
    }
%>
<!DOCTYPE html>
<html>
<head>
    <title>Create Reservation</title>
    <style>
        body {
            font-family: Arial;
            padding: 20px;
            background-color: #f8f9fa;
        }
        form {
            max-width: 400px;
            margin: auto;
            background-color: #fff;
            padding: 20px;
            border-radius: 8px;
            border: 1px solid #ccc;
        }
        label, input, select {
            display: block;
            margin-bottom: 10px;
            width: 100%;
        }
        input[type="submit"] {
            background-color: #28a745;
            color: white;
            padding: 10px;
            border: none;
            font-weight: bold;
            border-radius: 5px;
            cursor: pointer;
        }
        input[type="submit"]:hover {
            background-color: #218838;
        }
        .message {
            color: green;
            margin-top: 10px;
            text-align: center;
        }
        a {
            display: inline-block;
            margin-top: 15px;
            margin-right: 10px;
            padding: 10px 16px;
            background-color: #007BFF;
            color: white;
            text-decoration: none;
            border-radius: 5px;
        }
        a:hover {
            background-color: #0056b3;
        }
        .fruit-btn {
            background-color: #17a2b8;
        }
        .fruit-btn:hover {
            background-color: #138496;
        }
    </style>
</head>
<body>
    <h2>Create Reservation</h2>

    <form action="ReserveServlet" method="post">
        <input type="hidden" name="action" value="add"/>
        <label for="reservationId">Reservation ID:</label>
        <input type="text" name="reservationId" required maxlength="5"/>

        <label for="fruitId">Fruit ID:</label>
        <input type="text" name="fruitId" required maxlength="5"/>

        <label for="quantity">Quantity:</label>
        <input type="number" name="quantity" required min="1"/>

        <label for="reserveDate">Reserve Date:</label>
        <input type="date" name="reserveDate" required/>

        <label for="status">Status:</label>
        <select name="status">
            <option value="Pending">Pending</option>
            <option value="Confirmed">Confirmed</option>
            <option value="Cancelled">Cancelled</option>
        </select>

        <input type="submit" value="Create Reservation"/>
    </form>

    <div class="message">
        <%= request.getAttribute("message") != null ? request.getAttribute("message") : "" %>
    </div>

    <a href="viewReservation.jsp">📄 View My Reservations</a>
    <a href="StoreStaffMain.jsp">⬅ Back to Dashboard</a>
    <a href="fruitLocation.jsp" class="fruit-btn">🍉 View Fruit Locations</a>
</body>
</html>