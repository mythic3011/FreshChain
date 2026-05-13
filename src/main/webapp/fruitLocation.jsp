<%@ page language="java" contentType="text/html; charset=UTF-8" %>
<%@ page import="ict.bean.FruitLocationBean" %>
<%@ page import="java.util.ArrayList" %>
<%@ page import="java.util.HashSet" %>
<% ArrayList<FruitLocationBean> fruitLocations = (ArrayList<FruitLocationBean>) request.getAttribute("fruitLocations"); %>
<!DOCTYPE html>
<html>
<head>
    <title>Fruit Location Explorer | FreshChain</title>
    <%
        String role = (String) session.getAttribute("role");
        if (role != null) {
            if (role.equals("admin")) {
    %>
    <jsp:include page="common/adminNavbar.jsp"></jsp:include>
    <%
    } else if (role.equals("shop")) {
    %>
    <jsp:include page="common/storeStaffNavbar.jsp"></jsp:include>
    <%
    } else if (role.equals("warehouse")) {
    %>
    <jsp:include page="common/warehouseStaffNavbar.jsp"></jsp:include>
    <%
        }
    } else {
    %>
    <jsp:include page="common/navbar.jsp"></jsp:include>
    <%
        }
    %>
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

        .search-input {
            transition: all 0.3s ease;
        }

        .search-input:focus {
            box-shadow: 0 0 0 3px rgba(79, 70, 229, 0.2);
            border-color: #4f46e5;
        }

        .quick-filter-btn {
            transition: all 0.3s ease;
        }

        .quick-filter-btn:hover {
            transform: translateY(-2px);
        }

        .fruit-tag {
            border-radius: 9999px;
            font-size: 0.75rem;
            padding: 0.25rem 0.75rem;
            font-weight: 500;
            display: inline-flex;
            align-items: center;
        }

        .country-badge {
            border-radius: 0.375rem;
            font-size: 0.75rem;
            padding: 0.25rem 0.75rem;
            font-weight: 600;
        }
    </style>
</head>
<body class="bg-gray-50 font-sans min-h-screen flex flex-col">
<div class="flex-grow">
    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-6">
        <!-- Page Header -->
        <div class="mb-8">
            <div class="flex flex-col md:flex-row md:justify-between md:items-center">
                <div>
                    <h1 class="text-3xl font-bold text-gray-900 flex items-center">
                        <i class="fas fa-map-marked-alt mr-3 text-indigo-600"></i>
                        Fruit Location Explorer
                    </h1>
                    <p class="text-gray-500 mt-1">View and track all fruits and their source locations across different
                        cities and countries
                    </p>
                </div>
                <div class="mt-4 md:mt-0 flex space-x-3">
                    <form action="fruitLocation" method="get">
                        <button type="submit"
                                class="px-4 py-2 bg-indigo-600 text-white rounded-lg hover:bg-indigo-700 shadow-md transition-all duration-200 flex items-center">
                            <i class="fas fa-sync-alt mr-2"></i> Refresh Data
                        </button>
                    </form>
                    <a href="warehouse/warehouse/WarehouseStaffMain.jsp"
                       class="px-4 py-2 bg-gray-600 text-white rounded-lg hover:bg-gray-700 shadow-md transition-all duration-200 flex items-center">
                        <i class="fas fa-arrow-left mr-2"></i> Back to Dashboard
                    </a>
                </div>
            </div>
        </div>

        <!-- Quick Stats Cards -->
        <div class="grid grid-cols-1 md:grid-cols-4 gap-6 mb-8">
            <%
                int totalFruits = 0;
                HashSet<String> uniqueFruits = new HashSet<>();
                HashSet<String> uniqueCities = new HashSet<>();
                HashSet<String> uniqueCountries = new HashSet<>();

                if (fruitLocations != null && !fruitLocations.isEmpty()) {
                    totalFruits = fruitLocations.size();
                    for (FruitLocationBean f : fruitLocations) {
                        uniqueFruits.add(f.getFruitId());
                        uniqueCities.add(f.getCityName());
                        uniqueCountries.add(f.getCountryName());
                    }
                }
            %>
            <div class="bg-white shadow-md rounded-xl p-6 stat-card border-l-4 border-indigo-500">
                <div class="flex items-center">
                    <div class="p-3 rounded-full bg-indigo-100 mr-4">
                        <i class="fas fa-apple-alt text-indigo-500 text-xl"></i>
                    </div>
                    <div>
                        <h3 class="text-gray-500 text-sm uppercase font-semibold">Unique Fruits</h3>
                        <p class="text-2xl font-bold text-gray-800">
                            <%= uniqueFruits.size() %>
                        </p>
                    </div>
                </div>
            </div>

            <div class="bg-white shadow-md rounded-xl p-6 stat-card border-l-4 border-green-500">
                <div class="flex items-center">
                    <div class="p-3 rounded-full bg-green-100 mr-4">
                        <i class="fas fa-city text-green-500 text-xl"></i>
                    </div>
                    <div>
                        <h3 class="text-gray-500 text-sm uppercase font-semibold">Source Cities</h3>
                        <p class="text-2xl font-bold text-gray-800">
                            <%= uniqueCities.size() %>
                        </p>
                    </div>
                </div>
            </div>

            <div class="bg-white shadow-md rounded-xl p-6 stat-card border-l-4 border-blue-500">
                <div class="flex items-center">
                    <div class="p-3 rounded-full bg-blue-100 mr-4">
                        <i class="fas fa-globe-americas text-blue-500 text-xl"></i>
                    </div>
                    <div>
                        <h3 class="text-gray-500 text-sm uppercase font-semibold">Countries</h3>
                        <p class="text-2xl font-bold text-gray-800">
                            <%= uniqueCountries.size() %>
                        </p>
                    </div>
                </div>
            </div>

            <div class="bg-white shadow-md rounded-xl p-6 stat-card border-l-4 border-yellow-500">
                <div class="flex items-center">
                    <div class="p-3 rounded-full bg-yellow-100 mr-4">
                        <i class="fas fa-shipping-fast text-yellow-500 text-xl"></i>
                    </div>
                    <div>
                        <h3 class="text-gray-500 text-sm uppercase font-semibold">Total Locations</h3>
                        <p class="text-2xl font-bold text-gray-800">
                            <%= totalFruits %>
                        </p>
                    </div>
                </div>
            </div>
        </div>

        <!-- Search & Filter Bar -->
        <div class="bg-white p-4 rounded-xl shadow-md mb-6">
            <div class="flex flex-col md:flex-row items-center justify-between gap-4">
                <div class="relative flex-grow">
                    <form action="fruitLocation" method="get">
                        <div class="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                            <i class="fas fa-search text-gray-400"></i>
                        </div>
                        <input type="text" name="searchQuery" placeholder="Search fruits, cities or countries..."
                               class="search-input pl-10 pr-4 py-2 border border-gray-300 rounded-lg focus:outline-none w-full"
                               value="<%= request.getParameter("searchQuery") != null ? request.getParameter("searchQuery") : "" %>">
                    </form>
                </div>

                <div class="flex flex-wrap gap-2">
                    <form action="fruitLocation" method="get">
                        <input type="hidden" name="filter" value="allFruits">
                        <button type="submit"
                                class="quick-filter-btn flex items-center px-3 py-1.5 bg-indigo-100 text-indigo-700 rounded-lg hover:bg-indigo-200">
                            <i class="fas fa-apple-alt mr-1"></i> All Fruits
                        </button>
                    </form>
                    <form action="fruitLocation" method="get">
                        <input type="hidden" name="filter" value="byCountry">
                        <button type="submit"
                                class="quick-filter-btn flex items-center px-3 py-1.5 bg-green-100 text-green-700 rounded-lg hover:bg-green-200">
                            <i class="fas fa-globe mr-1"></i> By Country
                        </button>
                    </form>
                    <form action="fruitLocation" method="get">
                        <input type="hidden" name="filter" value="byCity">
                        <button type="submit"
                                class="quick-filter-btn flex items-center px-3 py-1.5 bg-blue-100 text-blue-700 rounded-lg hover:bg-blue-200">
                            <i class="fas fa-city mr-1"></i> By City
                        </button>
                    </form>
                </div>
            </div>
        </div>

        <!-- Main Content - Fruit Locations Table -->
        <div class="bg-white rounded-xl shadow-lg overflow-hidden dashboard-card">
            <div class="p-5 card-header flex justify-between items-center">
                <h2 class="text-xl font-semibold text-white flex items-center">
                    <i class="fas fa-map-marker-alt mr-2"></i> Fruit Locations (City & Country)
                </h2>
                <span class="bg-white text-indigo-600 text-xs px-3 py-1 rounded-full font-medium">
                    <%= fruitLocations != null ? fruitLocations.size() : 0 %> Locations
                </span>
            </div>
            <div class="overflow-x-auto">
                <table class="min-w-full divide-y divide-gray-200" id="fruitLocationTable">
                    <thead class="bg-gray-50">
                    <tr>
                        <th scope="col"
                            class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                            Fruit ID & Name
                        </th>
                        <th scope="col"
                            class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                            Source City
                        </th>
                        <th scope="col"
                            class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                            Country
                        </th>
                        <th scope="col"
                            class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                            Actions
                        </th>
                    </tr>
                    </thead>
                    <tbody class="bg-white divide-y divide-gray-200">
                    <% if (fruitLocations != null && !fruitLocations.isEmpty()) {
                        for (FruitLocationBean f : fruitLocations) { %>
                    <tr class="table-row transition-colors duration-150 hover:bg-gray-50">
                        <td class="px-6 py-4 whitespace-nowrap">
                            <div class="flex items-center">
                                <div class="flex-shrink-0 h-10 w-10 bg-indigo-100 rounded-full flex items-center justify-center">
                                    <i class="fas fa-apple-alt text-indigo-600"></i>
                                </div>
                                <div class="ml-4">
                                    <div class="text-sm font-medium text-gray-900"><%= f.getFruitName() %>
                                    </div>
                                    <div class="text-sm text-gray-500"><%= f.getFruitId() %>
                                    </div>
                                </div>
                            </div>
                        </td>
                        <td class="px-6 py-4 whitespace-nowrap">
                            <div class="flex items-center">
                                <i class="fas fa-city text-gray-400 mr-2"></i>
                                <span class="text-sm text-gray-900"><%= f.getCityName() %></span>
                            </div>
                        </td>
                        <td class="px-6 py-4 whitespace-nowrap">
                            <span class="country-badge bg-blue-50 text-blue-700 border border-blue-200">
                                <i class="fas fa-flag mr-1"></i> <%= f.getCountryName() %>
                            </span>
                        </td>
                        <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                            <div class="flex space-x-2">
                                <a href="#" class="text-indigo-600 hover:text-indigo-900">
                                    <i class="fas fa-info-circle"></i> Details
                                </a>
                                <a href="#" class="text-green-600 hover:text-green-900">
                                    <i class="fas fa-truck"></i> Reserve
                                </a>
                            </div>
                        </td>
                    </tr>
                    <% }
                    } else { %>
                    <tr>
                        <td colspan="4" class="px-6 py-10 text-center text-gray-500">
                            <div class="flex flex-col items-center">
                                <i class="fas fa-exclamation-circle text-gray-400 text-4xl mb-3"></i>
                                <p class="text-lg">No fruit location data available.</p>
                                <p class="text-sm mt-1">Fruit data will appear here once it's been added to the
                                    system.</p>
                            </div>
                        </td>
                    </tr>
                    <% } %>
                    </tbody>
                </table>
            </div>
            <div class="bg-gray-50 px-6 py-3 flex justify-between items-center">
                <span class="text-xs text-gray-500">
                    Showing <%= fruitLocations != null ? fruitLocations.size() : 0 %> of <%= fruitLocations != null ? fruitLocations.size() : 0 %> entries
                </span>
                <div class="flex space-x-1">
                    <button disabled class="px-3 py-1 bg-gray-200 text-gray-400 rounded-md">
                        <i class="fas fa-chevron-left"></i>
                    </button>
                    <button class="px-3 py-1 bg-indigo-600 text-white rounded-md">1</button>
                    <button disabled class="px-3 py-1 bg-gray-200 text-gray-400 rounded-md">
                        <i class="fas fa-chevron-right"></i>
                    </button>
                </div>
            </div>
        </div>

        <!-- Quick Links Section -->
        <div class="mt-8 flex flex-wrap gap-4 justify-center">
            <a href="requests/requests/createReservation.jsp"
               class="action-button bg-green-600 hover:bg-green-700 text-white px-4 py-2 rounded-lg shadow-md flex items-center">
                <i class="fas fa-calendar-plus mr-2"></i> Create Reservation
            </a>
            <a href="store/store/viewOtherShopStocks.jsp"
               class="action-button bg-blue-600 hover:bg-blue-700 text-white px-4 py-2 rounded-lg shadow-md flex items-center">
                <i class="fas fa-store-alt mr-2"></i> View Shop Stocks
            </a>
            <a href="requests/requests/viewReservation.jsp"
               class="action-button bg-purple-600 hover:bg-purple-700 text-white px-4 py-2 rounded-lg shadow-md flex items-center">
                <i class="fas fa-list-alt mr-2"></i> View Reservations
            </a>
            <a href="warehouse/warehouse/WarehouseStaffMain.jsp"
               class="action-button bg-gray-600 hover:bg-gray-700 text-white px-4 py-2 rounded-lg shadow-md flex items-center">
                <i class="fas fa-arrow-left mr-2"></i> Back to Dashboard
            </a>
        </div>
    </div>
</div>

<jsp:include page="common/footer.jsp"></jsp:include>

</body>
</html>
