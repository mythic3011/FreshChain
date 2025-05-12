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
    <jsp:include page="common/header.jsp"></jsp:include>
</head>
<body class="bg-gray-100 font-sans min-h-screen flex flex-col">
<div class="container mx-auto px-4 py-8 flex-grow">
    <h2 class="text-2xl font-bold mb-6 text-center">🍎 Other Shops' Stocks in Your City</h2>

    <div class="bg-blue-50 p-4 border-l-4 border-blue-600 mb-6 max-w-2xl mx-auto">
        <p class="text-base">🏬 <strong>Your Shop ID:</strong> <%= currentShopId != null ? currentShopId : "N/A" %>
        </p>
        <p class="text-base">🏙️ <strong>Your City ID:</strong> <%= cityId != null ? cityId : "N/A" %>
        </p>
    </div>

    <form method="get" action="viewOtherShopStocks" class="mb-6 text-center">
        <button type="submit" class="px-5 py-2 bg-green-600 text-white rounded hover:bg-green-700">🔄 Refresh</button>
    </form>

    <% if ("success".equals(borrowResult)) { %>
    <p class="text-green-600 font-bold text-center mb-4">✅ Borrow request submitted for approval.</p>
    <% } else if ("fail".equals(borrowResult)) { %>
    <p class="text-red-600 font-bold text-center mb-4">❌ Failed to submit borrow request.</p>
    <% } %>

    <% if (groupedByShop.isEmpty()) { %>
    <p class="text-gray-600 text-center">No stock found in other shops in your city.</p>
    <% } else {
        for (Map.Entry<String, List<StockBean>> entry : groupedByShop.entrySet()) {
            String shopId = entry.getKey();
            List<StockBean> items = entry.getValue();
    %>

    <h3 class="text-xl font-semibold mb-3 text-gray-800">Shop ID: <%= shopId %>
    </h3>

    <div class="bg-white p-4 rounded-lg shadow-md mb-8 overflow-x-auto">
        <table class="min-w-full">
            <thead>
            <tr class="bg-blue-600 text-white">
                <th class="px-4 py-2 text-center">Fruit ID</th>
                <th class="px-4 py-2 text-center">Quantity</th>
                <th class="px-4 py-2 text-center">Level</th>
                <th class="px-4 py-2 text-center">From Shop</th>
                <th class="px-4 py-2 text-center">Borrow</th>
            </tr>
            </thead>
            <tbody>
            <% for (StockBean stock : items) { %>
            <tr class="border-b">
                <td class="px-4 py-2 text-center"><%= stock.getFruitId() %>
                </td>
                <td class="px-4 py-2 text-center"><%= stock.getQuantity() %>
                </td>
                <td class="px-4 py-2 text-center"><%= stock.getLevel() %>
                </td>
                <td class="px-4 py-2 text-center"><%= stock.getLocationId() %>
                </td>
                <td class="px-4 py-2 text-center">
                    <form method="post" action="createBorrowRequest" class="inline">
                        <input type="hidden" name="fromShopId" value="<%= stock.getLocationId() %>"/>
                        <input type="hidden" name="fruitId" value="<%= stock.getFruitId() %>"/>
                        <input type="number" name="quantity" min="1" max="<%= stock.getQuantity() %>" required
                               class="w-20 px-2 py-1 border border-gray-300 rounded focus:outline-none focus:ring-2 focus:ring-blue-500"/>
                        <button type="submit" class="px-3 py-1 bg-blue-600 text-white rounded hover:bg-blue-700">
                            Borrow
                        </button>
                    </form>
                </td>
            </tr>
            <% } %>
            </tbody>
        </table>
    </div>

    <% } // end shop loop
    } // end else %>

    <div class="text-center mt-8">
        <a href="StoreStaffMain.jsp" class="px-5 py-2 bg-gray-600 text-white rounded hover:bg-gray-700">⬅️ Back to
            Dashboard</a>
    </div>
</div>

<jsp:include page="common/footer.jsp"></jsp:include>
</body>
</html>
