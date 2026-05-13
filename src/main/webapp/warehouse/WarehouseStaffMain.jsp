<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.*,
                 com.freshchain.bean.StockBean,
                 com.freshchain.bean.CountryFruitStockBean,
                 com.freshchain.bean.CountryFruitNeedBean,
                 com.freshchain.bean.UserBean" %>
<%@ taglib prefix="t" uri="http://example.com/store-tags"
%>

<jsp:useBean id="user" class="com.freshchain.bean.UserBean" scope="session"/>

<% if (user == null || !"WarehouseStaff".equals(user.getRole())) {
    response.sendRedirect(request.getContextPath() + "/auth/login.jsp");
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
    <jsp:include page="/common/header.jsp"></jsp:include>
    <link
            href="https://cdn.jsdelivr.net/npm/tailwindcss@2.2.19/dist/tailwind.min.css"
            rel="stylesheet"
    />
    <link
            href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0-beta3/css/all.min.css"
            rel="stylesheet"
    />
    <style>
        .dashboard-card {
            border-radius: 1rem;
            overflow: hidden;
            transition: transform 0.3s ease, box-shadow 0.3s ease;
        }

        .dashboard-card:hover {
            transform: translateY(-5px);
            box-shadow: 0 10px 15px -3px rgba(0, 0, 0, 0.1), 0 4px 6px -2px rgba(0, 0, 0, 0.05);
        }

        .gradient-bg {
            background: linear-gradient(135deg, #4f46e5, #6366f1);
        }

        .card-header {
            background: linear-gradient(135deg, #4f46e5, #6366f1);
            color: white;
            border-bottom: 1px solid rgba(255, 255, 255, 0.1);
        }

        .stat-card {
            border-radius: 0.75rem;
            overflow: hidden;
            transition: all 0.3s ease;
        }

        .stat-card:hover {
            transform: translateY(-3px);
        }

        .action-button {
            transition: all 0.2s ease;
        }

        .action-button:hover {
            transform: translateY(-1px);
        }

        .table-container {
            border-radius: 0.5rem;
            overflow: hidden;
            box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);
        }

        .table-header {
            background: linear-gradient(to right, #4f46e5, #6366f1);
            color: white;
        }

        .table-row:hover {
            background-color: #f9fafb;
        }

        .input-field:focus {
            box-shadow: 0 0 0 3px rgba(79, 70, 229, 0.2);
        }

        .form-container {
            box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);
            border-radius: 0.75rem;
            overflow: hidden;
        }

        .quick-action-btn {
            transition: all 0.3s ease;
            border: 1px solid transparent;
        }

        .quick-action-btn:hover {
            transform: translateY(-2px);
            box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1);
        }
    </style>
</head>
<body class="bg-gray-50 font-sans min-h-screen flex flex-col">
<div class="flex-grow">
    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-6">
        <!-- Dashboard Header -->
        <div class="mb-8">
            <div class="flex flex-col md:flex-row md:justify-between md:items-center">
                <div>
                    <h1 class="text-3xl font-bold text-gray-900 flex items-center">
                        <i class="fas fa-warehouse mr-3 text-indigo-600"></i>
                        Warehouse Staff Dashboard
                    </h1>
                    <p class="text-gray-500 mt-1">Welcome back, <%= user.getUsername() %>! Manage warehouse operations
                        and stock efficiently.</p>
                </div>
                <div class="mt-4 md:mt-0 flex space-x-3">
                    <form method="post" action="${pageContext.request.contextPath}/warehouse">
              <input type="hidden" name="csrfToken" value="${csrfToken}" />
                        <input type="hidden" name="action" value="refresh"/>
                        <button type="submit"
                                class="px-4 py-2 bg-indigo-600 text-white rounded-lg hover:bg-indigo-700 shadow-md transition-all duration-200 flex items-center">
                            <i class="fas fa-sync-alt mr-2"></i> Refresh Data
                        </button>
                    </form>
                    <a href="<%= request.getContextPath() %>/common/dev_navigation.jsp"
                       class="px-4 py-2 bg-gray-600 text-white rounded-lg hover:bg-gray-700 shadow-md transition-all duration-200 flex items-center">
                        <i class="fas fa-sitemap mr-2"></i> Navigation
                    </a>
                </div>
            </div>
        </div>

        <!-- Delivery System Alert -->
        <div class="bg-gradient-to-r from-purple-600 to-indigo-600 rounded-xl shadow-lg p-6 mb-6 text-white">
            <div class="flex flex-col md:flex-row items-center">
                <div class="flex-shrink-0 mb-4 md:mb-0 md:mr-6">
                    <div class="p-4 bg-white bg-opacity-20 rounded-full">
                        <i class="fas fa-truck-loading text-3xl"></i>
                    </div>
                </div>
                <div>
                    <h3 class="font-bold text-xl mb-1">New Delivery Management System</h3>
                    <p class="text-purple-100 mb-3">Track and manage all fruit deliveries across the FreshChain network
                        with our enhanced delivery features.</p>
                    <div class="flex flex-wrap gap-2">
                        <a href="<%= request.getContextPath() %>/WarehouseDelivery"
                           class="bg-white text-purple-700 hover:bg-purple-100 px-3 py-1 rounded-md text-sm font-medium transition-colors duration-200">Manage
                            Deliveries</a>
                        <a href="<%= request.getContextPath() %>/delivery/ViewDeliveries.jsp"
                           class="bg-white bg-opacity-20 hover:bg-opacity-30 px-3 py-1 rounded-md text-sm font-medium transition-colors duration-200">View
                            All Deliveries</a>
                    </div>
                </div>
            </div>
        </div>

        <!-- Quick Stats and Actions Cards -->
        <div class="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
            <div class="bg-white shadow-md rounded-xl p-6 stat-card border-l-4 border-blue-500">
                <div class="flex items-center">
                    <div class="p-3 rounded-full bg-blue-100 mr-4">
                        <i class="fas fa-boxes text-blue-500 text-xl"></i>
                    </div>
                    <div>
                        <h3 class="text-gray-500 text-sm uppercase font-semibold">Total Stock Items</h3>
                        <p class="text-2xl font-bold text-gray-800">
                            <%= allStock != null ? allStock.size() : 0 %>
                        </p>
                    </div>
                </div>
            </div>

            <div class="bg-white shadow-md rounded-xl p-6 stat-card border-l-4 border-green-500">
                <div class="flex items-center">
                    <div class="p-3 rounded-full bg-green-100 mr-4">
                        <i class="fas fa-globe-americas text-green-500 text-xl"></i>
                    </div>
                    <div>
                        <h3 class="text-gray-500 text-sm uppercase font-semibold">Countries Served</h3>
                        <p class="text-2xl font-bold text-gray-800">
                            <%= stockByCountry != null ? new HashSet<String>() {{
                                for (CountryFruitStockBean s : stockByCountry) {
                                    add(s.getCountryName());
                                }
                            }}.size() : 0 %>
                        </p>
                    </div>
                </div>
            </div>

            <div class="bg-white shadow-md rounded-xl p-6 stat-card border-l-4 border-yellow-500">
                <div class="flex items-center">
                    <div class="p-3 rounded-full bg-yellow-100 mr-4">
                        <i class="fas fa-exclamation-triangle text-yellow-500 text-xl"></i>
                    </div>
                    <div>
                        <h3 class="text-gray-500 text-sm uppercase font-semibold">Total Needs</h3>
                        <p class="text-2xl font-bold text-gray-800">
                            <%= needsByCountry != null ? needsByCountry.size() : 0 %>
                        </p>
                    </div>
                </div>
            </div>
        </div>

        <!-- Quick Actions Bar -->
        <div class="flex flex-wrap gap-3 mb-8">
            <a href="<%= request.getContextPath() %>/warehouse"
               class="quick-action-btn bg-indigo-600 hover:bg-indigo-700 text-white px-4 py-2 rounded-lg flex items-center">
                <i class="fas fa-building mr-2"></i> Manage Warehouses
            </a>
            <a href="<%= request.getContextPath() %>/warehouse/warehouseManagement.jsp"
               class="quick-action-btn bg-green-600 hover:bg-green-700 text-white px-4 py-2 rounded-lg flex items-center">
                <i class="fas fa-map-marker-alt mr-2"></i> Fruit Locations
            </a>
            <a href="<%= request.getContextPath() %>/requests/manageBorrowRequests.jsp"
               class="quick-action-btn bg-yellow-600 hover:bg-yellow-700 text-white px-4 py-2 rounded-lg flex items-center">
                <i class="fas fa-exchange-alt mr-2"></i> Borrow Requests
            </a>
            <a href="<%= request.getContextPath() %>/warehouse/warehouseManagement.jsp"
               class="quick-action-btn bg-blue-600 hover:bg-blue-700 text-white px-4 py-2 rounded-lg flex items-center">
                <i class="fas fa-cubes mr-2"></i> View All Warehouses
            </a>
            <a href="<%= request.getContextPath() %>/WarehouseDelivery"
               class="quick-action-btn bg-purple-600 hover:bg-purple-700 text-white px-4 py-2 rounded-lg flex items-center">
                <i class="fas fa-truck-loading mr-2"></i> Manage Deliveries
            </a>
            <a href="<%= request.getContextPath() %>/delivery/ViewDeliveries.jsp"
               class="quick-action-btn bg-pink-600 hover:bg-pink-700 text-white px-4 py-2 rounded-lg flex items-center">
                <i class="fas fa-clipboard-list mr-2"></i> View All Deliveries
            </a>
        </div>

        <!-- Main Content -->
        <div class="grid grid-cols-1 lg:grid-cols-3 gap-6">
            <!-- Left Column - All Stock -->
            <div class="lg:col-span-2">
                <div class="bg-white rounded-xl shadow-lg overflow-hidden mb-6 dashboard-card">
                    <div class="p-5 card-header flex justify-between items-center">
                        <h2 class="text-xl font-semibold text-white flex items-center">
                            <i class="fas fa-boxes mr-2"></i> All Stock (Shops + Warehouses)
                        </h2>
                        <span class="bg-white text-indigo-600 text-xs px-3 py-1 rounded-full font-medium">
                            <%= allStock != null ? allStock.size() : 0 %> Items
                        </span>
                    </div>
                    <div class="overflow-x-auto">
                        <table class="min-w-full divide-y divide-gray-200">
                            <thead class="bg-gray-50">
                            <tr>
                                <th scope="col"
                                    class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                                    Stock ID
                                </th>
                                <th scope="col"
                                    class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                                    Location
                                </th>
                                <th scope="col"
                                    class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                                    Type
                                </th>
                                <th scope="col"
                                    class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                                    Fruit ID
                                </th>
                                <th scope="col"
                                    class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                                    Quantity
                                </th>
                                <th scope="col"
                                    class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                                    Level
                                </th>
                            </tr>
                            </thead>
                            <tbody class="bg-white divide-y divide-gray-200">
                            <% if (allStock != null && !allStock.isEmpty()) {
                                for (StockBean s : allStock) { %>
                            <tr class="table-row transition-colors duration-150 hover:bg-gray-50">
                                <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-700 font-medium">
                                    <%= s.getStockId() %>
                                </td>
                                <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-700">
                                    <%= s.getLocationId() %>
                                </td>
                                <td class="px-6 py-4 whitespace-nowrap text-sm">
                                    <span class="px-2 py-1 text-xs font-medium rounded-full <%= s.getLocationType().equals("Warehouse") ? "bg-indigo-100 text-indigo-800" : "bg-green-100 text-green-800" %>">
                                        <%= s.getLocationType() %>
                                    </span>
                                </td>
                                <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-700">
                                    <%= s.getFruitId() %>
                                </td>
                                <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-700">
                                    <%= s.getQuantity() %>
                                </td>
                                <td class="px-6 py-4 whitespace-nowrap text-sm">
                                    <% String levelClass = "bg-gray-100 text-gray-800";
                                        if ("HIGH".equalsIgnoreCase(s.getLevel())) {
                                            levelClass = "bg-green-100 text-green-800";
                                        } else if ("MEDIUM".equalsIgnoreCase(s.getLevel())) {
                                            levelClass = "bg-yellow-100 text-yellow-800";
                                        } else if ("LOW".equalsIgnoreCase(s.getLevel())) {
                                            levelClass = "bg-red-100 text-red-800";
                                        } %>
                                    <span class="px-2 py-1 text-xs font-medium rounded-full <%= levelClass %>">
                                        <%= s.getLevel() %>
                                    </span>
                                </td>
                            </tr>
                            <% }
                            } else { %>
                            <tr>
                                <td colspan="6" class="px-6 py-4 text-center text-gray-500">
                                    No stock data available.
                                </td>
                            </tr>
                            <% } %>
                            </tbody>
                        </table>
                    </div>
                    <div class="bg-gray-50 px-6 py-3 flex justify-center">
                        <a href="#" class="text-indigo-600 hover:text-indigo-800 text-sm font-medium">View All Stock
                            Details</a>
                    </div>
                </div>

                <!-- Country Stock Summary -->
                <div class="bg-white rounded-xl shadow-lg overflow-hidden dashboard-card">
                    <div class="p-5 card-header">
                        <h2 class="text-xl font-semibold text-white flex items-center">
                            <i class="fas fa-globe-americas mr-2"></i> Total Stock by Country
                        </h2>
                    </div>
                    <div class="overflow-x-auto">
                        <table class="min-w-full divide-y divide-gray-200">
                            <thead class="bg-gray-50">
                            <tr>
                                <th scope="col"
                                    class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                                    Country
                                </th>
                                <th scope="col"
                                    class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                                    Fruit
                                </th>
                                <th scope="col"
                                    class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                                    Quantity
                                </th>
                                <th scope="col"
                                    class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                                    Level
                                </th>
                            </tr>
                            </thead>
                            <tbody class="bg-white divide-y divide-gray-200">
                            <% if (stockByCountry != null && !stockByCountry.isEmpty()) {
                                for (CountryFruitStockBean s : stockByCountry) { %>
                            <tr class="table-row transition-colors duration-150 hover:bg-gray-50">
                                <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-700 font-medium">
                                    <%= s.getCountryName() %>
                                </td>
                                <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-700">
                                    <%= s.getFruitName() %>
                                </td>
                                <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-700">
                                    <%= s.getQuantity() %>
                                </td>
                                <td class="px-6 py-4 whitespace-nowrap text-sm">
                                    <% String levelClass = "bg-gray-100 text-gray-800";
                                        if ("HIGH".equalsIgnoreCase(s.getLevel())) {
                                            levelClass = "bg-green-100 text-green-800";
                                        } else if ("MEDIUM".equalsIgnoreCase(s.getLevel())) {
                                            levelClass = "bg-yellow-100 text-yellow-800";
                                        } else if ("LOW".equalsIgnoreCase(s.getLevel())) {
                                            levelClass = "bg-red-100 text-red-800";
                                        } %>
                                    <span class="px-2 py-1 text-xs font-medium rounded-full <%= levelClass %>">
                                        <%= s.getLevel() %>
                                    </span>
                                </td>
                            </tr>
                            <% }
                            } else { %>
                            <tr>
                                <td colspan="4" class="px-6 py-4 text-center text-gray-500">
                                    No stock data available.
                                </td>
                            </tr>
                            <% } %>
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>

            <!-- Right Column - Action Forms & Needs Report -->
            <div class="lg:col-span-1 space-y-6">
                <!-- Check-In Stock Form -->
                <div class="bg-white rounded-xl shadow-lg overflow-hidden dashboard-card">
                    <div class="p-5 card-header">
                        <h2 class="text-xl font-semibold text-white flex items-center">
                            <i class="fas fa-arrow-down mr-2"></i> Check-In Stock
                        </h2>
                    </div>
                    <div class="p-5">
                        <form method="post" action="${pageContext.request.contextPath}/warehouse" class="space-y-4">
              <input type="hidden" name="csrfToken" value="${csrfToken}" />
                            <input type="hidden" name="action" value="checkin"/>

                            <div class="form-group">
                                <label for="stockId" class="block text-sm font-medium text-gray-700 mb-1">
                                    Stock ID
                                </label>
                                <div class="relative">
                                    <div class="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                                        <i class="fas fa-id-badge text-gray-400"></i>
                                    </div>
                                    <input type="text" id="stockId" name="stockId" required
                                           class="block w-full pl-10 pr-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500">
                                </div>
                            </div>

                            <div class="form-group">
                                <label for="locationType" class="block text-sm font-medium text-gray-700 mb-1">
                                    Location Type
                                </label>
                                <div class="relative">
                                    <div class="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                                        <i class="fas fa-map-marker-alt text-gray-400"></i>
                                    </div>
                                    <select id="locationType" name="locationType"
                                            class="block w-full pl-10 pr-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500">
                                        <option value="Shop">Shop</option>
                                        <option value="Warehouse" selected>Warehouse</option>
                                    </select>
                                </div>
                            </div>

                            <div class="form-group">
                                <label for="locationId" class="block text-sm font-medium text-gray-700 mb-1">
                                    Location ID
                                </label>
                                <div class="relative">
                                    <div class="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                                        <i class="fas fa-store text-gray-400"></i>
                                    </div>
                                    <input type="text" id="locationId" name="locationId" required
                                           class="block w-full pl-10 pr-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500">
                                </div>
                            </div>

                            <div class="form-group">
                                <label for="fruitId" class="block text-sm font-medium text-gray-700 mb-1">
                                    Fruit ID
                                </label>
                                <div class="relative">
                                    <div class="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                                        <i class="fas fa-apple-alt text-gray-400"></i>
                                    </div>
                                    <input type="text" id="fruitId" name="fruitId" required
                                           class="block w-full pl-10 pr-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500">
                                </div>
                            </div>

                            <div class="form-group">
                                <label for="quantity" class="block text-sm font-medium text-gray-700 mb-1">
                                    Quantity
                                </label>
                                <div class="relative">
                                    <div class="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                                        <i class="fas fa-sort-numeric-up text-gray-400"></i>
                                    </div>
                                    <input type="number" id="quantity" name="quantity" required min="1"
                                           class="block w-full pl-10 pr-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500">
                                </div>
                            </div>

                            <div class="pt-2">
                                <button type="submit"
                                        class="w-full py-2 px-4 bg-indigo-600 hover:bg-indigo-700 text-white rounded-md shadow transition-all duration-200 flex items-center justify-center">
                                    <i class="fas fa-check mr-2"></i> Update Stock
                                </button>
                            </div>
                        </form>
                    </div>
                </div>

                <!-- Needs by Country -->
                <div class="bg-white rounded-xl shadow-lg overflow-hidden dashboard-card">
                    <div class="p-5 card-header">
                        <h2 class="text-xl font-semibold text-white flex items-center">
                            <i class="fas fa-chart-line mr-2"></i> Needs by Country
                        </h2>
                    </div>
                    <div class="overflow-x-auto max-h-80">
                        <table class="min-w-full divide-y divide-gray-200">
                            <thead class="bg-gray-50 sticky top-0">
                            <tr>
                                <th scope="col"
                                    class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                                    Country
                                </th>
                                <th scope="col"
                                    class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                                    Fruit
                                </th>
                                <th scope="col"
                                    class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                                    Need
                                </th>
                            </tr>
                            </thead>
                            <tbody class="bg-white divide-y divide-gray-200">
                            <% if (needsByCountry != null && !needsByCountry.isEmpty()) {
                                for (CountryFruitNeedBean s : needsByCountry) { %>
                            <tr class="table-row transition-colors duration-150 hover:bg-gray-50">
                                <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-700 font-medium">
                                    <%= s.getCountryName() %>
                                </td>
                                <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-700">
                                    <%= s.getFruitName() %>
                                </td>
                                <td class="px-6 py-4 whitespace-nowrap text-sm">
                                    <span class="px-2 py-1 text-xs font-medium rounded-full <%= s.getQuantity() > 50 ? "bg-red-100 text-red-800" : "bg-yellow-100 text-yellow-800" %>">
                                        <%= s.getQuantity() %>
                                    </span>
                                </td>
                            </tr>
                            <% }
                            } else { %>
                            <tr>
                                <td colspan="3" class="px-6 py-4 text-center text-gray-500">
                                    No needs data available.
                                </td>
                            </tr>
                            <% } %>
                            </tbody>
                        </table>
                    </div>
                    <div class="bg-gray-50 px-6 py-3 flex justify-center">
                        <a href="#" class="text-indigo-600 hover:text-indigo-800 text-sm font-medium">Generate Full
                            Report</a>
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>

<jsp:include page="/common/footer.jsp"></jsp:include>
</body>
</html>
