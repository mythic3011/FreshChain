<%-- Document : WarehouseStaffMain Created on : Apr 23, 2025, 4:49:10 PM Author
: denys --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.*,
                 ict.bean.StockBean,
                 ict.bean.CountryFruitStockBean,
                 ict.bean.CountryFruitNeedBean,
                 ict.bean.UserBean" %>
<%@ taglib prefix="t" uri="http://example.com/store-tags"
%>

<jsp:useBean id="user" class="ict.bean.UserBean" scope="session"/>

<% if (user == null || !"WarehouseStaff".equals(user.getRole())) {
    response.sendRedirect("login.jsp");
    return;
}
    List<StockBean>
            allStock = (List<StockBean
            >) request.getAttribute("allStock");
    List<CountryFruitNeedBean>
            needsByCountry = (List<CountryFruitNeedBean
            >) request.getAttribute("needsByCountry");
    List<CountryFruitStockBean>
            stockByCountry = (List<CountryFruitStockBean
            >) request.getAttribute("stockByCountry"); %>

<!DOCTYPE html>
<html>
<head>
    <title>Warehouse Staff Dashboard</title>
    <jsp:include page="common/header.jsp"></jsp:include>
</head>
<body class="bg-gray-100 font-sans min-h-screen flex flex-col">
<div class="container mx-auto px-4 py-8 flex-grow">
    <h1 class="text-3xl font-bold mb-4 text-center">
        Welcome, <%= user.getUsername() %> (Warehouse Staff)
    </h1>

    <form
            method="post"
            action="WarehouseServlet"
            class="mb-8 bg-white p-4 rounded-lg shadow-md max-w-md mx-auto text-center"
    >
        <input type="hidden" name="action" value="refresh"/>
        <input
                type="submit"
                value="🔄 Refresh Data"
                class="px-6 py-2 bg-blue-600 text-white rounded hover:bg-blue-700 cursor-pointer"
        />
    </form>

    <h2 class="text-xl font-semibold mb-4 text-gray-800">
        📦 All Stock (Shops + Warehouses)
    </h2>
    <div
            class="bg-white p-4 rounded-lg shadow-md mb-8 overflow-x-auto"
    >
        <table class="min-w-full">
            <thead>
            <tr class="bg-blue-600 text-white">
                <th class="px-4 py-2 text-left">Stock ID</th>
                <th class="px-4 py-2 text-left">Location ID</th>
                <th class="px-4 py-2 text-left">Location Type</th>
                <th class="px-4 py-2 text-left">Fruit ID</th>
                <th class="px-4 py-2 text-left">Quantity</th>
                <th class="px-4 py-2 text-left">Level</th>
            </tr>
            </thead>
            <tbody>
            <% if (allStock != null) {
                for (StockBean s : allStock) { %>
            <tr class="border-b">
                <td class="px-4 py-2"><%= s.getStockId() %>
                </td>
                <td class="px-4 py-2"><%= s.getLocationId() %>
                </td>
                <td class="px-4 py-2"><%= s.getLocationType() %>
                </td>
                <td class="px-4 py-2"><%= s.getFruitId() %>
                </td>
                <td class="px-4 py-2"><%= s.getQuantity() %>
                </td>
                <td class="px-4 py-2"><%= s.getLevel() %>
                </td>
            </tr>
            <% }
            } %>
            </tbody>
        </table>
    </div>

    <h2 class="text-xl font-semibold mb-4 text-gray-800">
        📥 Check-In Stock
    </h2>
    <form
            method="post"
            action="WarehouseServlet"
            class="mb-8 bg-white p-4 rounded-lg shadow-md max-w-md mx-auto"
    >
        <input type="hidden" name="action" value="checkin"/>
        <div class="mb-4">
            <label class="block text-gray-700 mb-1">Stock ID:</label>
            <input
                    type="text"
                    name="stockId"
                    required
                    class="w-full px-3 py-2 border border-gray-300 rounded focus:outline-none focus:ring-2 focus:ring-blue-500"
            />
        </div>
        <div class="mb-4">
            <label class="block text-gray-700 mb-1"
            >Location Type:</label
            >
            <select
                    name="locationType"
                    class="w-full px-3 py-2 border border-gray-300 rounded focus:outline-none focus:ring-2 focus:ring-blue-500"
            >
                <option value="Shop">Shop</option>
                <option value="Warehouse">Warehouse</option>
            </select>
        </div>
        <div class="mb-4">
            <label class="block text-gray-700 mb-1"
            >Location ID:</label
            >
            <input
                    type="text"
                    name="locationId"
                    required
                    class="w-full px-3 py-2 border border-gray-300 rounded focus:outline-none focus:ring-2 focus:ring-blue-500"
            />
        </div>
        <div class="mb-4">
            <label class="block text-gray-700 mb-1">Fruit ID:</label>
            <input
                    type="text"
                    name="fruitId"
                    required
                    class="w-full px-3 py-2 border border-gray-300 rounded focus:outline-none focus:ring-2 focus:ring-blue-500"
            />
        </div>
        <div class="mb-4">
            <label class="block text-gray-700 mb-1">Quantity:</label>
            <input
                    type="number"
                    name="quantity"
                    required
                    class="w-full px-3 py-2 border border-gray-300 rounded focus:outline-none focus:ring-2 focus:ring-blue-500"
            />
        </div>
        <input
                type="submit"
                value="Update Stock"
                class="px-6 py-2 bg-green-600 text-white rounded hover:bg-green-700 cursor-pointer"
        />
    </form>

    <h2 class="text-xl font-semibold mb-4 text-gray-800">
        📊 Total Needs by Country
    </h2>
    <div
            class="bg-white p-4 rounded-lg shadow-md mb-8 overflow-x-auto"
    >
        <table class="min-w-full">
            <thead>
            <tr class="bg-blue-600 text-white">
                <th class="px-4 py-2 text-left">Country</th>
                <th class="px-4 py-2 text-left">Fruit</th>
                <th class="px-4 py-2 text-left">Total Need</th>
            </tr>
            </thead>
            <tbody>
            <% if (needsByCountry != null) {
                for
                (CountryFruitNeedBean s : needsByCountry) { %>
            <tr class="border-b">
                <td class="px-4 py-2"><%= s.getCountryName() %>
                </td>
                <td class="px-4 py-2"><%= s.getFruitName() %>
                </td>
                <td class="px-4 py-2"><%= s.getQuantity() %>
                </td>
            </tr>
            <% }
            } %>
            </tbody>
        </table>
    </div>

    <h2 class="text-xl font-semibold mb-4 text-gray-800">
        🌍 Total Stock by Country
    </h2>
    <div
            class="bg-white p-4 rounded-lg shadow-md overflow-x-auto"
    >
        <table class="min-w-full">
            <thead>
            <tr class="bg-blue-600 text-white">
                <th class="px-4 py-2 text-left">Country</th>
                <th class="px-4 py-2 text-left">Fruit</th>
                <th class="px-4 py-2 text-left">Total Quantity</th>
                <th class="px-4 py-2 text-left">Level</th>
            </tr>
            </thead>
            <tbody>
            <% if (stockByCountry != null) {
                for
                (CountryFruitStockBean s : stockByCountry) { %>
            <tr class="border-b">
                <td class="px-4 py-2"><%= s.getCountryName() %>
                </td>
                <td class="px-4 py-2"><%= s.getFruitName() %>
                </td>
                <td class="px-4 py-2"><%= s.getQuantity() %>
                </td>
                <td class="px-4 py-2"><%= s.getLevel() %>
                </td>
            </tr>
            <% }
            } %>
            </tbody>
        </table>
    </div>
</div>

<jsp:include page="common/footer.jsp"></jsp:include>
</body>
</html>
</CountryFruitStockBean></CountryFruitStockBean></CountryFruitNeedBean></CountryFruitNeedBean></StockBean
></StockBean>
