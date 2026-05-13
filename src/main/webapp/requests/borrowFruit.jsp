<%@ page language="java" contentType="text/html; charset=UTF-8" %>
<%@ page import="com.freshchain.bean.StockBean" %>
<%@ page import="java.util.*" %>
<%@ page session="true" %>
<%
    String shopId = (String) session.getAttribute("shopId");
    if (shopId == null) {
        response.sendRedirect(request.getContextPath() + "/auth/login.jsp");
        return;
    }

    List<StockBean> stockList = (List<StockBean>) request.getAttribute("stockList");
    Map<String, String> fruitMap = (Map<String, String>) request.getAttribute("fruitMap");
    Map<String, String[]> storeMap = (Map<String, String[]>) request.getAttribute("storeMap");
    String message = (String) request.getAttribute("message");

    if (stockList != null) {

    }
    Map<String, List<StockBean>> groupedByShop = new LinkedHashMap<>();
    for (StockBean s : stockList) {
        groupedByShop.computeIfAbsent(s.getLocationId(), k -> new ArrayList<>()).add(s);
    }
%>
<!DOCTYPE html>
<html>
<head>
    <title>Borrow Fruits</title>
    <jsp:include page="/common/header.jsp"></jsp:include>
</head>
<body class="bg-gray-50 font-sans min-h-screen flex flex-col">
<div class="container mx-auto px-4 py-8 flex-grow">
    <div class="flex flex-col items-center mb-8">
        <h2 class="text-3xl font-bold text-gray-900 flex items-center">
            <i class="fas fa-apple-alt mr-3 text-green-600"></i> Borrow Fruits from Same City Shops
        </h2>
        <p class="text-gray-500 text-sm mt-2">Request fruits from other shops in your city</p>
    </div>

    <% if (message != null) { %>
    <div class="bg-green-100 text-green-700 p-4 rounded-lg mb-6 text-center shadow-sm">
        <%= message %>
    </div>
    <% } %>

    <div class="bg-white p-6 rounded-lg shadow-md mb-8 max-w-md mx-auto">
        <div class="flex items-center mb-4">
            <i class="fas fa-exchange-alt text-green-600 text-xl mr-3"></i>
            <h3 class="text-xl font-semibold text-gray-800">Borrow Request Form</h3>
        </div>
        <form method="post" action="borrowFruit" class="flex flex-col">
              <input type="hidden" name="csrfToken" value="${csrfToken}" />
            <div class="mb-4">
                <label class="block text-gray-700 font-medium mb-2">Fruit ID:</label>
                <div class="relative">
                    <i class="fas fa-tag absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400"></i>
                    <input type="text" name="fruitId" required
                           class="w-full pl-10 pr-4 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-green-500 focus:border-green-500 transition-colors"/>
                </div>
            </div>
            <div class="mb-4">
                <label class="block text-gray-700 font-medium mb-2">Quantity:</label>
                <div class="relative">
                    <i class="fas fa-box absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400"></i>
                    <input type="number" name="quantity" min="1" required
                           class="w-full pl-10 pr-4 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-green-500 focus:border-green-500 transition-colors"/>
                </div>
            </div>
            <input type="submit" value="Submit Borrow Request"
                   class="w-full px-4 py-3 bg-green-600 text-white font-medium rounded-lg hover:bg-green-700 cursor-pointer transition-colors shadow-sm mt-4"/>
        </form>
    </div>

    <div class="bg-white p-6 rounded-lg shadow-md overflow-x-auto">
        <div class="flex items-center mb-4">
            <i class="fas fa-warehouse text-blue-600 text-xl mr-3"></i>
            <h3 class="text-xl font-semibold text-gray-800">Available Stock from Other Shops in Same City</h3>
        </div>
        <table class="min-w-full">
            <thead>
            <tr class="bg-blue-600 text-white">
                <th class="px-4 py-3 text-center font-semibold">Fruit ID</th>
                <th class="px-4 py-3 text-center font-semibold">Fruit Name</th>
                <th class="px-4 py-3 text-center font-semibold">Quantity</th>
                <th class="px-4 py-3 text-center font-semibold">Store ID</th>
                <th class="px-4 py-3 text-center font-semibold">City</th>
                <th class="px-4 py-3 text-center font-semibold">Country</th>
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
            <tr class="border-b hover:bg-gray-50 transition-colors">
                <td class="px-4 py-3 text-center"><%= s.getFruitId() %>
                </td>
                <td class="px-4 py-3 text-center"><%= fruitMap.get(s.getFruitId()) %>
                </td>
                <td class="px-4 py-3 text-center"><%= s.getQuantity() %>
                </td>
                <td class="px-4 py-3 text-center"><%= s.getLocationId() %>
                </td>
                <td class="px-4 py-3 text-center"><%= storeInfo[1] %>
                </td>
                <td class="px-4 py-3 text-center"><%= storeInfo[2] %>
                </td>
            </tr>
            <% }
            }
            } else { %>
            <tr>
                <td colspan="6" class="px-4 py-6 text-center text-gray-500">
                    <div class="flex flex-col items-center justify-center">
                        <i class="fas fa-box-open text-3xl mb-2"></i>
                        <p>No stock available from other shops.</p>
                    </div>
                </td>
            </tr>
            <% } %>
            </tbody>
        </table>
    </div>
</div>

<jsp:include page="/common/footer.jsp"></jsp:include>
</body>
</html>
