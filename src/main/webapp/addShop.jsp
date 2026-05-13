<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="ict.bean.CountryBean" %>
<%@ page import="ict.bean.CityBean" %>
<%@ page import="ict.bean.UserBean" %>
<%@ page import="java.util.ArrayList" %>
<%
    UserBean currentUser = (UserBean) session.getAttribute("user");
    if (currentUser == null || !"Admin".equals(currentUser.getRole())) {
        response.sendRedirect("auth/auth/login.jsp");
        return;
    }

    ArrayList<CountryBean> countries = (ArrayList<CountryBean>) request.getAttribute("countries");
    ArrayList<CityBean> cities = (ArrayList<CityBean>) request.getAttribute("cities");
    String selectedCountryId = request.getParameter("countryId");
    String shopName = (String) request.getAttribute("shopName");
    if (shopName == null) {
        shopName = request.getParameter("shopName") != null ? request.getParameter("shopName") : "";
    }
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Add Shop | FreshChain</title>
    <jsp:include page="common/header.jsp"></jsp:include>
    <style>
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
    </style>
</head>
<body class="bg-gray-50 font-sans min-h-screen flex flex-col">
<div class="container mx-auto px-4 py-6 flex-grow">
    <div class="mb-6">
        <a href="${pageContext.request.contextPath}/shop" class="text-indigo-600 hover:text-indigo-800">
            <i class="fas fa-arrow-left mr-2"></i> Back to Shop Management
        </a>
    </div>

    <div class="form-container max-w-2xl mx-auto">
        <div class="form-header p-4">
            <h1 class="text-xl font-bold flex items-center">
                <i class="fas fa-plus-circle mr-2"></i> Add New Shop
            </h1>
        </div>

        <div class="p-6">
            <% if (request.getAttribute("error") != null) { %>
            <div class="bg-red-100 border border-red-400 text-red-700 px-4 py-3 rounded relative mb-6" role="alert">
                <strong class="font-bold">Error!</strong>
                <span class="block sm:inline"><%= request.getAttribute("error") %></span>
            </div>
            <% } %>

            <form action="shop" method="post">
                <input type="hidden" name="action" value="create">

                <div class="mb-6">
                    <label for="shopName" class="block text-gray-700 text-sm font-bold mb-2">
                        Shop Name <span class="text-red-500">*</span>
                    </label>
                    <input type="text" name="shopName" id="shopName" value="<%= shopName %>"
                           class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-indigo-500 focus:border-transparent"
                           required>
                </div>

                <div class="mb-6">
                    <label for="countryId" class="block text-gray-700 text-sm font-bold mb-2">
                        Country <span class="text-red-500">*</span>
                    </label>
                    <select name="countryId" id="countryId"
                            class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-indigo-500 focus:border-transparent"
                            required onchange="this.form.submit()">
                        <option value="">Select Country</option>
                        <% if (countries != null) {
                            for (CountryBean country : countries) {
                        %>
                        <option value="<%= country.getCountryId() %>" <%= selectedCountryId != null && selectedCountryId.equals(country.getCountryId()) ? "selected" : "" %>>
                            <%= country.getCountryName() %>
                        </option>
                        <% }
                        } %>
                    </select>
                </div>

                <div class="mb-6">
                    <label for="cityId" class="block text-gray-700 text-sm font-bold mb-2">
                        City <span class="text-red-500">*</span>
                    </label>
                    <select name="cityId" id="cityId"
                            class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-indigo-500 focus:border-transparent"
                            required <%= cities == null || cities.isEmpty() ? "disabled" : "" %>>
                        <option value="">Select City</option>
                        <% if (cities != null) {
                            for (CityBean city : cities) {
                        %>
                        <option value="<%= city.getCityId() %>">
                            <%= city.getCityName() %>
                        </option>
                        <% }
                        } %>
                    </select>
                    <% if (cities == null || cities.isEmpty()) { %>
                    <p class="mt-2 text-sm text-red-500">Please select a country first</p>
                    <% } %>
                </div>

                <div class="flex justify-end">
                    <button type="button" onclick="location.href='shop'"
                            class="bg-gray-500 hover:bg-gray-600 text-white font-medium py-2 px-4 rounded-lg mr-2">
                        Cancel
                    </button>
                    <button type="submit"
                            class="bg-indigo-600 hover:bg-indigo-700 text-white font-medium py-2 px-4 rounded-lg"
                            <%= cities == null || cities.isEmpty() ? "disabled" : "" %>>
                        <i class="fas fa-plus-circle mr-2"></i> Create Shop
                    </button>
                </div>
            </form>
        </div>
    </div>
</div>

<jsp:include page="common/footer.jsp"></jsp:include>
</body>
</html>
