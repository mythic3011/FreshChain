<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.freshchain.bean.FruitBean" %>
<%@ page import="com.freshchain.bean.CityBean" %>
<%@ page import="java.util.ArrayList" %>
<%@ page import="java.util.Map" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%
    com.freshchain.bean.FruitBean editFruit = (com.freshchain.bean.FruitBean) request.getAttribute("editFruit");
    if (editFruit == null) {
        editFruit = new com.freshchain.bean.FruitBean();
    }
    int totalFruits = 0;
    ArrayList<FruitBean> fruits = (ArrayList<FruitBean>) request.getAttribute("fruits");
    if (fruits != null) {
        totalFruits = fruits.size();
    }
    Map<String, String> countryMap = (Map<String, String>) request.getAttribute("countryMap");
    Map<String, String> cityMap = (Map<String, String>) request.getAttribute("cityMap");
    int totalCountries = (countryMap != null) ? countryMap.size() : 0;
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Fruit Management | FreshChain</title>
    <jsp:include page="/common/header.jsp"></jsp:include>
    <style>
        .table-container {
            box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);
            border-radius: 0.5rem;
            overflow: hidden;
        }

        .table-header {
            background: linear-gradient(to right, #4F46E5, #6366F1);
            color: white;
        }

        .form-container {
            background: linear-gradient(to bottom, #ffffff, #f9fafb);
            border-radius: 0.5rem;
            box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);
            border: 1px solid #e5e7eb;
        }

        .form-header {
            background: linear-gradient(to right, #4F46E5, #6366F1);
            color: white;
            border-top-left-radius: 0.5rem;
            border-top-right-radius: 0.5rem;
        }

        .card-stats {
            transition: all 0.3s ease;
        }

        .card-stats:hover {
            transform: translateY(-5px);
        }

        .search-input:focus {
            box-shadow: 0 0 0 3px rgba(79, 70, 229, 0.2);
        }
    </style>
</head>
<body class="bg-gray-50 font-sans min-h-screen flex flex-col">
<div class="container mx-auto px-4 py-6 flex-grow">
    <div class="flex flex-col md:flex-row md:justify-between md:items-center mb-6">
        <div>
            <h1 class="text-3xl font-bold text-gray-900 flex items-center">
                <i class="fas fa-apple-alt mr-3 text-indigo-600"></i> Fruit Management
            </h1>
            <p class="text-sm text-gray-500 mt-1">Manage fruits in the FreshChain supply chain system</p>
        </div>
        <div class="flex flex-wrap gap-3 mt-4 md:mt-0">
            <a href="${pageContext.request.contextPath}/AdminMain.jsp"
               class="flex items-center bg-gray-600 hover:bg-gray-700 text-white font-medium py-2 px-4 rounded-lg shadow-md transition-all duration-200">
                <i class="fas fa-home mr-2"></i> Dashboard
            </a>
            <form action="adminFruit" method="get" class="inline-block">
                <button type="submit"
                        class="flex items-center px-4 py-2 bg-blue-600 hover:bg-blue-700 text-white font-medium rounded-lg transition-colors shadow-md">
                    <i class="fas fa-sync-alt mr-2"></i>
                    Refresh Data
                </button>
            </form>
        </div>
    </div>

    <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4 mb-6">
        <div class="bg-white rounded-lg p-4 shadow card-stats border-l-4 border-indigo-500">
            <div class="flex items-center">
                <div class="p-3 rounded-full bg-indigo-100 text-indigo-800 mr-4">
                    <i class="fas fa-apple-alt text-xl"></i>
                </div>
                <div>
                    <p class="text-gray-500 text-sm">
                        <% if (request.getAttribute("filterCountryId") != null || request.getParameter("searchQuery") != null) { %>
                        Filtered Fruits
                        <% } else { %>
                        Total Fruits
                        <% } %>
                    </p>
                    <p class="text-2xl font-bold text-gray-800">
                        <%= (fruits != null) ? fruits.size() : 0 %>
                    </p>
                </div>
            </div>
        </div>
        <div class="bg-white rounded-lg p-4 shadow card-stats border-l-4 border-green-500">
            <div class="flex items-center">
                <div class="p-3 rounded-full bg-green-100 text-green-800 mr-4">
                    <i class="fas fa-globe-asia text-xl"></i>
                </div>
                <div>
                    <p class="text-gray-500 text-sm">Source Countries</p>
                    <p class="text-2xl font-bold text-gray-800"><%= totalCountries %>
                    </p>
                </div>
            </div>
        </div>
        <% if (request.getAttribute("filterCountryId") != null || request.getParameter("searchQuery") != null) { %>
        <div class="bg-white rounded-lg p-4 shadow card-stats border-l-4 border-blue-500">
            <div class="flex items-center justify-between w-full">
                <div class="flex items-center">
                    <div class="p-3 rounded-full bg-blue-100 text-blue-800 mr-4">
                        <i class="fas fa-filter text-xl"></i>
                    </div>
                    <div>
                        <p class="text-gray-500 text-sm">Active Filters</p>
                        <div class="flex flex-wrap mt-1">
                            <% if (request.getAttribute("filterCountryId") != null) {
                                String countryId = (String) request.getAttribute("filterCountryId");
                                String countryName = countryMap.get(countryId);
                            %>
                            <span class="bg-blue-100 text-blue-800 text-xs px-2 py-1 rounded mr-1 mb-1 flex items-center">
                                    Country: <%= countryName %>
                                    <a href="adminFruit<%= request.getParameter("searchQuery") != null ? "?searchQuery=" + java.net.URLEncoder.encode(request.getParameter("searchQuery"), "UTF-8") : "" %>"
                                       class="ml-1 text-blue-600 hover:text-blue-900">
                                        <i class="fas fa-times-circle"></i>
                                    </a>
                                </span>
                            <% } %>
                            <% if (request.getParameter("searchQuery") != null && !request.getParameter("searchQuery").isEmpty()) { %>
                            <span class="bg-blue-100 text-blue-800 text-xs px-2 py-1 rounded mr-1 mb-1 flex items-center">
                                    Search: <%= request.getParameter("searchQuery") %>
                                    <a href="adminFruit<%= request.getAttribute("filterCountryId") != null ? "?filterCountryId=" + java.net.URLEncoder.encode((String)request.getAttribute("filterCountryId"), "UTF-8") : "" %>"
                                       class="ml-1 text-blue-600 hover:text-blue-900">
                                        <i class="fas fa-times-circle"></i>
                                    </a>
                                </span>
                            <% } %>
                        </div>
                    </div>
                </div>
                <a href="adminFruit" class="text-blue-600 hover:text-blue-800 p-2 rounded-full hover:bg-blue-50">
                    <i class="fas fa-times"></i>
                    <span class="sr-only">Clear all filters</span>
                </a>
            </div>
        </div>
        <% } %>
    </div>

    <div class="bg-white p-4 rounded-lg shadow-md mb-6">
        <div class="flex flex-wrap items-center gap-4">
            <div class="relative flex-grow max-w-md">
                <form action="adminFruit" method="get" class="relative">
                    <i class="fas fa-search absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400"></i>
                    <% if (request.getAttribute("filterCountryId") != null) { %>
                    <input type="hidden" name="filterCountryId" value="<%= request.getAttribute("filterCountryId") %>">
                    <% } %>
                    <input type="text" name="searchQuery" placeholder="Search fruits..." value="${param.searchQuery}"
                           class="pl-10 pr-4 py-2 border border-gray-300 rounded-lg w-full search-input focus:border-indigo-500 focus:outline-none">
                    <button type="submit" class="absolute right-2 top-1/2 transform -translate-y-1/2 text-indigo-600">
                        <i class="fas fa-arrow-right"></i>
                    </button>
                </form>
            </div>
            <div class="flex items-center space-x-2">
                <span class="text-gray-700 font-medium">Filter by Country:</span>
                <form action="adminFruit" method="get" class="flex">
                    <input type="hidden" name="action" value="filter">
                    <% if (request.getParameter("searchQuery") != null && !request.getParameter("searchQuery").isEmpty()) { %>
                    <input type="hidden" name="searchQuery" value="${param.searchQuery}">
                    <% } %>
                    <select name="countryId"
                            class="rounded-l-md border-gray-300 shadow-sm focus:border-indigo-500 focus:outline-none py-2 px-3">
                        <option value="">All Countries</option>
                        <c:if test="${not empty countryMap}">
                            <c:forEach var="entry" items="${countryMap}">
                                <option value="${entry.key}" ${entry.key == filterCountryId ? 'selected' : ''}>
                                        ${entry.value} (${entry.key})
                                </option>
                            </c:forEach>
                        </c:if>
                    </select>
                    <button type="submit"
                            class="bg-indigo-600 text-white px-3 py-2 rounded-r-md hover:bg-indigo-700 transition-colors duration-200">
                        <i class="fas fa-filter"></i>
                    </button>
                </form>
            </div>
        </div>
    </div>

    <div class="grid grid-cols-1 lg:grid-cols-2 gap-8">

        <div class="form-container overflow-hidden">
            <div class="form-header px-6 py-4 mb-4">
                <h3 class="font-bold text-lg flex items-center">
                    <i class="fas <%= (editFruit.getFruitId() != null && !editFruit.getFruitId().isEmpty()) ? "fa-edit" : "fa-plus-circle" %> mr-2"></i>
                    <%= (editFruit.getFruitId() != null && !editFruit.getFruitId().isEmpty()) ? "Edit" : "Add New" %>
                    Fruit
                </h3>
                <p class="text-xs text-indigo-100 mt-1">Enter fruit details below</p>
            </div>

            <form action="adminFruit" method="get" class="p-6">
                <div class="mb-4">
                    <label class="block text-gray-700 font-medium mb-2">Source Country:</label>
                    <div class="relative">
                        <i class="fas fa-globe absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400"></i>
                        <select name="sourceCountryId" data-submit-on-change required
                                class="w-full pl-10 pr-4 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500 transition-colors">
                            <option value="">Select a Country</option>
                            <c:if test="${not empty countryMap}">
                                <c:forEach var="entry" items="${countryMap}">
                                    <option value="${entry.key}"
                                            <%
                                                String editCountryId = "";
                                                String selectedCountryId = (String) request.getAttribute("selectedCountryId");

                                                if (selectedCountryId != null && !selectedCountryId.isEmpty()) {
                                                    editCountryId = selectedCountryId;
                                                } else if (editFruit.getSourceCityId() != null && !editFruit.getSourceCityId().isEmpty() &&
                                                        request.getAttribute("cityCountryMap") != null) {
                                                    Map<String, String> cityCountryMap = (Map<String, String>) request.getAttribute("cityCountryMap");
                                                    if (cityCountryMap.containsKey(editFruit.getSourceCityId())) {
                                                        editCountryId = cityCountryMap.get(editFruit.getSourceCityId());
                                                    }
                                                }

                                                String paramCountryId = request.getParameter("sourceCountryId");
                                                if (paramCountryId != null && !paramCountryId.isEmpty()) {
                                                    editCountryId = paramCountryId;
                                                }
                                            %>
                                        ${entry.key == editCountryId ? 'selected' : ''}>${entry.value} (${entry.key})
                                    </option>
                                </c:forEach>
                            </c:if>
                        </select>
                    </div>
                    <p class="text-xs text-gray-500 mt-1">origin of fruit of Country</p>
                </div>
                <input type="hidden" name="action" value="selectCountry">
                <% if (editFruit.getFruitId() != null && !editFruit.getFruitId().isEmpty()) { %>
                <input type="hidden" name="fruitId" value="<%= editFruit.getFruitId() %>">
                <% } %>
                <input type="hidden" name="fruitName"
                       value="<%= (editFruit.getFruitName() != null) ? editFruit.getFruitName() : "" %>">
                <% if (request.getAttribute("filterCountryId") != null) { %>
                <input type="hidden" name="filterCountryId" value="<%= request.getAttribute("filterCountryId") %>">
                <% } %>
                <% if (request.getParameter("searchQuery") != null) { %>
                <input type="hidden" name="searchQuery" value="<%= request.getParameter("searchQuery") %>">
                <% } %>
            </form>

            <form action="adminFruit" method="post" class="flex flex-col p-6 mt-4">
              <input type="hidden" name="csrfToken" value="${csrfToken}" />
                <% if (request.getAttribute("filterCountryId") != null) { %>
                <input type="hidden" name="filterCountryId" value="<%= request.getAttribute("filterCountryId") %>"/>
                <% } %>
                <% if (request.getParameter("searchQuery") != null && !request.getParameter("searchQuery").isEmpty()) { %>
                <input type="hidden" name="searchQuery" value="<%= request.getParameter("searchQuery") %>"/>
                <% } %>
                <% if (editFruit.getFruitId() != null && !editFruit.getFruitId().isEmpty()) { %>
                <div class="mb-4">
                    <label class="block text-gray-700 font-medium mb-2">Fruit ID:</label>
                    <div class="relative">
                        <i class="fas fa-fingerprint absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400"></i>
                        <input type="text" name="fruitId" value="<%= editFruit.getFruitId() %>" readonly
                               class="w-full pl-10 pr-4 py-3 border border-gray-300 bg-gray-50 rounded-lg focus:outline-none focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500 transition-colors"/>
                    </div>
                    <p class="text-xs text-gray-500 mt-1">Unique id for the fruit (auto-gen for new fruits)</p>
                </div>
                <% } %>

                <div class="mb-4">
                    <label class="block text-gray-700 font-medium mb-2">Fruit Name:</label>
                    <div class="relative">
                        <i class="fas fa-tag absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400"></i>
                        <input type="text" name="fruitName"
                               value="<%= (editFruit.getFruitName() != null) ? editFruit.getFruitName() : "" %>"
                               required
                               placeholder="Enter fruit name"
                               class="w-full pl-10 pr-4 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500 transition-colors"/>
                    </div>
                </div>

                <div class="mb-4">
                    <%
                        String formSelectedCountryId = request.getParameter("sourceCountryId");
                        String selectedCountryAttr = (String) request.getAttribute("selectedCountryId");

                        if (formSelectedCountryId == null || formSelectedCountryId.isEmpty()) {
                            formSelectedCountryId = selectedCountryAttr;
                        }
                    %>
                    <input type="hidden" name="sourceCountryId"
                           value="<%= formSelectedCountryId != null ? formSelectedCountryId : "" %>">
                </div>

                <div class="mb-4">
                    <label class="block text-gray-700 font-medium mb-2">Source City:</label>
                    <div class="relative">
                        <i class="fas fa-city absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400"></i>
                        <select name="sourceCityId" required
                                class="w-full pl-10 pr-4 py-3 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500 transition-colors">
                            <%
                                // First try to get from request parameter
                                String selectedCountryId = request.getParameter("sourceCountryId");

                                // If not found, try from request attribute
                                if (selectedCountryId == null || selectedCountryId.isEmpty()) {
                                    selectedCountryId = (String) request.getAttribute("selectedCountryId");
                                }

                                // If still not found, try to derive from city-country mapping
                                if (selectedCountryId == null || selectedCountryId.isEmpty()) {
                                    if (editFruit.getSourceCityId() != null && !editFruit.getSourceCityId().isEmpty()) {
                                        Map<String, String> cityCountryMap = (Map<String, String>) request.getAttribute("cityCountryMap");
                                        if (cityCountryMap != null && cityCountryMap.containsKey(editFruit.getSourceCityId())) {
                                            selectedCountryId = cityCountryMap.get(editFruit.getSourceCityId());
                                        }
                                    }
                                }

                                boolean citiesAvailable = false;
                                java.util.ArrayList<com.freshchain.bean.CityBean> citiesList = (java.util.ArrayList<com.freshchain.bean.CityBean>) request.getAttribute("citiesInCountry");
                                citiesAvailable = citiesList != null && !citiesList.isEmpty();
                            %>
                            <% if (!citiesAvailable) { %>
                            <option value="">First select a country</option>
                            <% } else {
                                for (com.freshchain.bean.CityBean city : citiesList) {
                            %>
                            <option value="<%= city.getCityId() %>" <%= (editFruit.getSourceCityId() != null && editFruit.getSourceCityId().equals(city.getCityId())) ? "selected" : "" %>>
                                <%= city.getCityName() %> (<%= city.getCityId() %>)
                            </option>
                            <%
                                    }
                                }
                            %>
                        </select>
                    </div>
                    <p class="text-xs text-gray-500 mt-1">origin of fruit of City</p>
                    <% if (!citiesAvailable) { %>
                    <p class="text-xs text-orange-500 mt-1">Please select a country first to see available cities</p>
                    <% } %>
                </div>

                <% if (editFruit.getFruitId() != null && !editFruit.getFruitId().isEmpty()) { %>
                <input type="hidden" name="isEdit" value="true"/>
                <% } %>

                <div class="flex flex-wrap gap-4 mt-6">
                    <input type="submit"
                           value="<%= (editFruit.getFruitId() != null && !editFruit.getFruitId().isEmpty()) ? "Update" : "Add" %> Fruit"
                           class="px-6 py-3 bg-indigo-600 text-white font-medium rounded-lg hover:bg-indigo-700 transition-colors cursor-pointer shadow-sm flex-grow"/>

                    <a href="adminFruit<%= request.getAttribute("filterCountryId") != null ? "?filterCountryId=" + java.net.URLEncoder.encode((String)request.getAttribute("filterCountryId"), "UTF-8") : "" %><%= request.getParameter("searchQuery") != null ? (request.getAttribute("filterCountryId") != null ? "&" : "?") + "searchQuery=" + java.net.URLEncoder.encode(request.getParameter("searchQuery"), "UTF-8") : "" %>"
                       class="px-6 py-3 bg-gray-300 text-gray-700 font-medium rounded-lg hover:bg-gray-400 transition-colors cursor-pointer shadow-sm text-center flex-grow">
                        Cancel
                    </a>
                </div>
            </form>
        </div>

        <div class="table-container bg-white overflow-hidden">
            <div class="table-header px-6 py-4 mb-2">
                <h3 class="font-bold text-lg flex items-center">
                    <i class="fas fa-list mr-2"></i> Fruit Inventory
                </h3>
                <p class="text-xs text-indigo-100 mt-1">Manage all fruits in the system</p>
            </div>

            <div class="overflow-x-auto">
                <table class="min-w-full" id="fruitTable">
                    <thead>
                    <tr class="bg-indigo-100 text-indigo-800 border-b">
                        <th class="px-6 py-3 text-left font-semibold">ID</th>
                        <th class="px-6 py-3 text-left font-semibold">Name</th>
                        <th class="px-6 py-3 text-left font-semibold">Source Location</th>
                        <th class="px-6 py-3 text-center font-semibold">Actions</th>
                    </tr>
                    </thead>
                    <tbody>
                    <%
                        if (fruits != null && !fruits.isEmpty()) {
                            for (FruitBean fruit : fruits) {
                    %>
                    <tr class="border-b hover:bg-gray-50 transition-colors">
                        <td class="px-6 py-4 font-medium">
                            <div class="flex items-center">
                                <div class="w-2 h-2 bg-green-500 rounded-full mr-2"></div>
                                <%= fruit.getFruitId() %>
                            </div>
                        </td>
                        <td class="px-6 py-4"><%= fruit.getFruitName() %>
                        </td>
                        <td class="px-6 py-4">
                            <div class="flex items-center">
                                <i class="fas fa-map-marker-alt text-red-500 mr-2"></i>
                                <%
                                    String cityName = "";
                                    String countryName = "";
                                    if (cityMap != null && cityMap.containsKey(fruit.getSourceCityId())) {
                                        cityName = cityMap.get(fruit.getSourceCityId());
                                    }

                                    String countryId = "";
                                    if (request.getAttribute("cityCountryMap") != null) {
                                        Map<String, String> cityCountryMap = (Map<String, String>) request.getAttribute("cityCountryMap");
                                        if (cityCountryMap.containsKey(fruit.getSourceCityId())) {
                                            countryId = cityCountryMap.get(fruit.getSourceCityId());
                                            if (countryMap != null && countryMap.containsKey(countryId)) {
                                                countryName = countryMap.get(countryId);
                                            }
                                        }
                                    }
                                %>
                                <%= cityName %> <% if (!countryName.isEmpty()) { %><span
                                    class="ml-1 text-xs text-gray-500">(<%= countryName %>)</span><% } %>
                            </div>
                        </td>
                        <td class="px-6 py-4 text-center">
                            <a href="adminFruit?action=edit&id=<%= java.net.URLEncoder.encode(fruit.getFruitId(), "UTF-8") %><%= request.getAttribute("filterCountryId") != null ? "&filterCountryId=" + java.net.URLEncoder.encode((String)request.getAttribute("filterCountryId"), "UTF-8") : "" %><%= request.getParameter("searchQuery") != null ? "&searchQuery=" + java.net.URLEncoder.encode(request.getParameter("searchQuery"), "UTF-8") : "" %>"
                               class="inline-flex items-center px-3 py-1 bg-blue-100 text-blue-700 rounded-md hover:bg-blue-200 mr-2 transition-colors">
                                <i class="fas fa-edit mr-1"></i> Edit
                            </a>
                            <form action="adminFruit" method="post" class="inline-block">
                                <input type="hidden" name="csrfToken" value="${csrfToken}" />
                                <input type="hidden" name="action" value="delete" />
                                <input type="hidden" name="id" value="<%= fruit.getFruitId() %>" />
                                <% if (request.getAttribute("filterCountryId") != null) { %>
                                <input type="hidden" name="filterCountryId" value="<%= request.getAttribute("filterCountryId") %>" />
                                <% } %>
                                <% if (request.getParameter("searchQuery") != null) { %>
                                <input type="hidden" name="searchQuery" value="<%= request.getParameter("searchQuery") %>" />
                                <% } %>
                                <button type="submit"
                                        data-confirm="Are you sure you want to delete this fruit?"
                                        class="inline-flex items-center px-3 py-1 bg-red-100 text-red-700 rounded-md hover:bg-red-200 transition-colors">
                                    <i class="fas fa-trash-alt mr-1"></i> Delete
                                </button>
                            </form>
                        </td>
                    </tr>
                    <% }
                    } else { %>
                    <tr>
                        <td colspan="4" class="px-6 py-8 text-center">
                            <div class="flex flex-col items-center justify-center text-gray-500">
                                <% if (request.getAttribute("filterCountryId") != null || request.getParameter("searchQuery") != null) { %>
                                <i class="fas fa-filter text-4xl mb-3"></i>
                                <p class="text-lg font-medium">No matching fruits found</p>
                                <p class="text-sm mt-1">Try adjusting your search or filter criteria</p>
                                <a href="adminFruit"
                                   class="mt-3 text-indigo-600 hover:text-indigo-800 flex items-center justify-center">
                                    <i class="fas fa-times-circle mr-1"></i> Clear all filters
                                </a>
                                <% } else { %>
                                <i class="fas fa-box-open text-4xl mb-3"></i>
                                <p class="text-lg font-medium">No fruits found</p>
                                <p class="text-sm mt-1">Add a new fruit to get started</p>
                                <% } %>
                            </div>
                        </td>
                    </tr>
                    <% } %>
                    </tbody>
                </table>
            </div>

        </div>
    </div>

    <jsp:include page="/common/footer.jsp"></jsp:include>
    <script src="${pageContext.request.contextPath}/admin/admin-ui-hooks.js"></script>

</body>
</html>
