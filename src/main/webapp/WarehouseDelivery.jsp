<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.*, ict.bean.ReserveBean, ict.bean.BorrowRequestBean" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>

<html>
<head>
    <title>Warehouse Delivery Management</title>
    <style>
        body {
            font-family: Arial, sans-serif;
            padding: 20px;
            background: #f4f4f4;
        }

        h2 {
            margin-top: 30px;
            color: #333;
        }

        .info-box {
            padding: 10px;
            background: #eef;
            margin-bottom: 20px;
            border-left: 5px solid #007bff;
        }

        table {
            width: 100%;
            border-collapse: collapse;
            margin-bottom: 40px;
            background: white;
        }

        th, td {
            border: 1px solid #ccc;
            padding: 10px;
            text-align: center;
        }

        th {
            background: #007bff;
            color: white;
        }

        .btn {
            padding: 6px 12px;
            background: #007bff;
            color: white;
            border: none;
            border-radius: 4px;
            cursor: pointer;
        }

        .btn:hover {
            background-color: #0056b3;
        }

        .success {
            color: green;
            font-weight: bold;
        }

        .fail {
            color: red;
            font-weight: bold;
        }

        .back-btn {
            padding: 8px 16px;
            background: #28a745;
            color: white;
            text-decoration: none;
            border-radius: 4px;
        }

        .back-btn:hover {
            background-color: #218838;
        }

        .refresh-btn {
            margin-bottom: 20px;
        }
    </style>
</head>
<body>

<h1>🚚 Warehouse Delivery Dashboard</h1>

<c:if test="${param.delivery == 'success'}">
    <p class="success">✅ Delivery marked as completed.</p>
</c:if>
<c:if test="${param.delivery == 'fail'}">
    <p class="fail">❌ Failed to mark delivery.</p>
</c:if>

<form method="get" action="WarehouseDelivery">
    <button type="submit" class="btn refresh-btn">🔄 Refresh</button>
</form>

<h2>📦 Pending Reservations</h2>

<c:choose>
    <c:when test="${not empty reservations}">
        <table>
            <tr>
                <th>Reservation ID</th>
                <th>Fruit ID</th>
                <th>Shop ID</th>
                <th>Quantity</th>
                <th>Reserve Date</th>
                <th>Status</th>
                <th>Deliver</th>
            </tr>
            <c:forEach var="r" items="${reservations}">
                <tr>
                    <td>${r.reservationId}</td>
                    <td>${r.fruitId}</td>
                    <td>${r.shopId}</td>
                    <td>${r.quantity}</td>
                    <td>${r.reserveDate}</td>
                    <td>${r.status}</td>
                    <td>
                        <form method="post" action="Delivery">
                            <input type="hidden" name="action" value="start"/>
                            <input type="hidden" name="type" value="Reservation"/>
                            <input type="hidden" name="referenceId" value="${r.reservationId}"/>
                            <button class="btn" type="submit">Start Delivery</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
        </table>
    </c:when>
    <c:otherwise>
        <p>No pending reservations.</p>
    </c:otherwise>
</c:choose>

<h2>🔁 Approved Borrow Requests</h2>

<c:choose>
    <c:when test="${not empty borrowRequests}">
        <table>
            <tr>
                <th>Request ID</th>
                <th>From Shop</th>
                <th>To Shop</th>
                <th>Fruit ID</th>
                <th>Quantity</th>
                <th>Status</th>
                <th>Deliver</th>
            </tr>
            <c:forEach var="b" items="${borrowRequests}">
                <tr>
                    <td>${b.requestId}</td>
                    <td>${b.fromShopId}</td>
                    <td>${b.toShopId}</td>
                    <td>${b.fruitId}</td>
                    <td>${b.quantity}</td>
                    <td>${b.status}</td>
                    <td>
                        <form method="post" action="Delivery">
                            <input type="hidden" name="action" value="start"/>
                            <input type="hidden" name="type" value="Borrow"/>
                            <input type="hidden" name="referenceId" value="${b.requestId}"/>
                            <button class="btn" type="submit">Start Delivery</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
        </table>
    </c:when>
    <c:otherwise>
        <p>No approved borrow requests.</p>
    </c:otherwise>
</c:choose>

<a href="WarehouseMain.jsp" class="back-btn">⬅️ Back to Dashboard</a>
<form action="ViewDeliveries.jsp" method="get" style="display: inline;">
    <button class="btn" type="submit">📄 View Deliveries</button>
</form>
</body>
</html>