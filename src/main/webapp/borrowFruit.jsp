<%@ page language="java" contentType="text/html; charset=UTF-8" %>
<%@ page import="ict.bean.StockBean" %>
<%@ page import="java.util.*" %>
<%@ page session="true" %>
<%
    String shopId = (String) session.getAttribute("shopId");
    if (shopId == null) {
        response.sendRedirect("login.jsp");
        return;
    }

    List<StockBean> stockList = (List<StockBean>) request.getAttribute("stockList");
    Map<String, String> fruitMap = (Map<String, String>) request.getAttribute("fruitMap");
    Map<String, String[]> storeMap = (Map<String, String[]>) request.getAttribute("storeMap");
    String message = (String) request.getAttribute("message");

    Map<String, List<StockBean>> groupedByShop = new LinkedHashMap<>();
    for (StockBean s : stockList) {
        groupedByShop.computeIfAbsent(s.getLocationId(), k -> new ArrayList<>()).add(s);
    }
%>
<!DOCTYPE html>
<html>
<head>
    <title>Borrow Fruits</title>
    <jsp:include page="common/header.jsp"></jsp:include>
</head>
<body class="bg-gray-100 font-sans min-h-screen flex flex-col">
<div class="container mx-auto px-4 py-8 flex-grow">
    <h2 class="text-2xl font-bold mb-6 text-center">🍎 Borrow Fruits from Same City Shops</h2>

    <% if (message != null) { %>
    <div class="text-green-600 font-bold mb-4 text-center"><%= message %>
    </div>
    <% } %>

    <form method="post" action="borrowFruit" class="bg-white p-6 rounded-lg shadow-md mb-8 max-w-md mx-auto">
        <div class="mb-4">
            <label class="block text-gray-700 mb-1">Fruit ID:</label>
            <input type="text" name="fruitId" required
                   class="w-full px-3 py-2 border border-gray-300 rounded focus:outline-none focus:ring-2 focus:ring-blue-500"/>
        </div>
        <div class="mb-4">
            <label class="block text-gray-700 mb-1">Quantity:</label>
            <input type="number" name="quantity" min="1" required
                   class="w-full px-3 py-2 border border-gray-300 rounded focus:outline-none focus:ring-2 focus:ring-blue-500"/>
        </div>
        <input type="submit" value="Submit Borrow Request"
               class="w-full px-4 py-2 bg-green-600 text-white rounded hover:bg-green-700 cursor-pointer"/>
    </form>

    <h3 class="text-xl font-semibold mb-4 text-gray-800 text-center">Available Stock from Other Shops in Same City</h3>

    <div class="bg-white p-4 rounded-lg shadow-md overflow-x-auto">
        <table class="min-w-full">
            <thead>
            <tr class="bg-blue-600 text-white">
                <th class="px-4 py-2 text-center">Fruit ID</th>
                <th class="px-4 py-2 text-center">Fruit Name</th>
                <th class="px-4 py-2 text-center">Quantity</th>
                <th class="px-4 py-2 text-center">Store ID</th>
                <th class="px-4 py-2 text-center">City</th>
                <th class="px-4 py-2 text-center">Country</th>
            </tr>
            </thead>
            <tbody>
            <% if (!groupedByShop.isEmpty()) {
                for (Map.Entry<String, List<StockBean>> entry : groupedByShop.entrySet()) {
                    String storeId = entry.getKey();
                    List<StockBean> items = entry.getValue();
                    String[] storeInfo = storeMap.get(storeId);
            %>
            <tr class="bg-cyan-600 text-white font-bold">
                <td colspan="6" class="px-4 py-2 text-center">Shop: <%= storeId %> | City: <%= storeInfo[1] %> |
                    Country: <%= storeInfo[2] %>
                </td>
            </tr>
            <% for (StockBean s : items) { %>
            <tr class="border-b">
                <td class="px-4 py-2 text-center"><%= s.getFruitId() %>
                </td>
                <td class="px-4 py-2 text-center"><%= fruitMap.get(s.getFruitId()) %>
                </td>
                <td class="px-4 py-2 text-center"><%= s.getQuantity() %>
                </td>
                <td class="px-4 py-2 text-center"><%= s.getLocationId() %>
                </td>
                <td class="px-4 py-2 text-center"><%= storeInfo[1] %>
                </td>
                <td class="px-4 py-2 text-center"><%= storeInfo[2] %>
                </td>
            </tr>
            <% }
            }
            } else { %>
            <tr>
                <td colspan="6" class="px-4 py-2 text-center text-gray-600">No stock available from other shops.</td>
            </tr>
            <% } %>
            </tbody>
        </table>
    </div>
</div>

<jsp:include page="common/footer.jsp"></jsp:include>
</body>
</html>
