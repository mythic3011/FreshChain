<%-- 
    Document   : viewOtherShopStocks
    Created on : May 11, 2025, 1:47:47 AM
    Author     : denys
--%>

<%@ page language="java" contentType="text/html; charset=UTF-8" %>
<%@ page import="ict.bean.StockBean" %>
<%@ page import="java.util.*" %>
<%@ page session="true" %>
<%
    String currentShopId = (String) session.getAttribute("shopId");
    String cityId = (String) request.getAttribute("cityId");
    List<StockBean> stockList = (List<StockBean>) request.getAttribute("stockList");
    if (stockList == null) {
        stockList = new ArrayList<>();
    }

    Map<String, List<StockBean>> groupedByShop = new LinkedHashMap<>();
    for (StockBean s : stockList) {
        if (!s.getLocationId().equals(currentShopId)) {
            groupedByShop.computeIfAbsent(s.getLocationId(), k -> new ArrayList<>()).add(s);
        }
    }

    String borrowResult = request.getParameter("borrowRequest");
%>
<!DOCTYPE html>
<html>
<head>
    <title>Other Shops' Stocks in Same City</title>
    <style>
        body {
            font-family: Arial, sans-serif;
            background: #f9f9f9;
            padding: 20px;
        }

        h2, h3 {
            color: #333;
        }

        .info-box {
            background: #efefef;
            padding: 10px 15px;
            border-left: 4px solid #007bff;
            margin-bottom: 20px;
            font-size: 16px;
        }

        table {
            width: 100%;
            border-collapse: collapse;
            margin-bottom: 40px;
            background: #fff;
        }

        th, td {
            border: 1px solid #ddd;
            padding: 10px;
            text-align: center;
        }

        th {
            background: #007bff;
            color: white;
        }

        tr.shop-header {
            background: #17a2b8;
            color: white;
            font-weight: bold;
        }

        .refresh-btn,
        .back-button {
            background-color: #28a745;
            color: white;
            padding: 10px 20px;
            border: none;
            border-radius: 5px;
            cursor: pointer;
            margin-bottom: 15px;
            font-size: 16px;
            text-decoration: none;
            display: inline-block;
        }

        .refresh-btn:hover,
        .back-button:hover {
            background-color: #218838;
        }

        .success {
            color: green;
            font-weight: bold;
        }

        .fail {
            color: red;
            font-weight: bold;
        }

        .center {
            text-align: center;
            margin-top: 30px;
        }

        form input[type=number] {
            width: 60px;
        }

        form button[type=submit] {
            background-color: #007bff;
            color: white;
            border: none;
            padding: 6px 12px;
            border-radius: 4px;
            cursor: pointer;
        }

        form button[type=submit]:hover {
            background-color: #0056b3;
        }
    </style>
</head>
<body>

<h2>🍎 Other Shops' Stocks in Your City</h2>

<div class="info-box">
    🏬 <strong>Your Shop ID:</strong> <%= currentShopId != null ? currentShopId : "N/A" %><br>
    🏙️ <strong>Your City ID:</strong> <%= cityId != null ? cityId : "N/A" %>
</div>

<form method="get" action="viewOtherShopStocks">
    <button type="submit" class="refresh-btn">🔄 Refresh</button>
</form>

<% if ("success".equals(borrowResult)) { %>
    <p class="success">✅ Borrow request submitted for approval.</p>
<% } else if ("fail".equals(borrowResult)) { %>
    <p class="fail">❌ Failed to submit borrow request.</p>
<% } %>

<% if (groupedByShop.isEmpty()) { %>
    <p>No stock found in other shops in your city.</p>
<% } else {
    for (Map.Entry<String, List<StockBean>> entry : groupedByShop.entrySet()) {
        String shopId = entry.getKey();
        List<StockBean> items = entry.getValue();
%>

<h3>Shop ID: <%= shopId %></h3>

<table>
    <thead>
        <tr>
            <th>Fruit ID</th>
            <th>Quantity</th>
            <th>Level</th>
            <th>From Shop</th>
            <th>Borrow</th>
        </tr>
    </thead>
    <tbody>
        <% for (StockBean stock : items) { %>
            <tr>
                <td><%= stock.getFruitId() %></td>
                <td><%= stock.getQuantity() %></td>
                <td><%= stock.getLevel() %></td>
                <td><%= stock.getLocationId() %></td>
                <td>
                    <form method="post" action="createBorrowRequest">
                        <input type="hidden" name="fromShopId" value="<%= stock.getLocationId() %>" />
                        <input type="hidden" name="fruitId" value="<%= stock.getFruitId() %>" />
                        <input type="number" name="quantity" min="1" max="<%= stock.getQuantity() %>" required />
                        <button type="submit">Borrow</button>
                    </form>
                </td>
            </tr>
        <% } %>
    </tbody>
</table>

<%  } // end shop loop
} // end else %>

<div class="center">
    <a href="StoreStaffMain.jsp" class="back-button">⬅️ Back to Dashboard</a>
</div>

</body>
</html>