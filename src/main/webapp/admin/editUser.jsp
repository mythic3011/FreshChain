<%@ page pageEncoding="UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page import="com.freshchain.bean.UserBean" %>
<%@ page import="java.util.ArrayList" %>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8"/>
    <title>Edit User | FreshChain</title>
    <link href="https://cdn.jsdelivr.net/npm/tailwindcss@2.2.19/dist/tailwind.min.css" rel="stylesheet"/>
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0-beta3/css/all.min.css" rel="stylesheet">
    <style>
        .form-container {
            box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);
            border-radius: 0.5rem;
            overflow: hidden;
            transition: all 0.3s ease;
        }

        .input-field:focus {
            box-shadow: 0 0 0 3px rgba(79, 70, 229, 0.2);
        }

        .next-button {
            transition: all 0.2s ease;
        }

        .next-button:hover {
            transform: translateY(-2px);
            box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1);
        }

        .form-header {
            background: linear-gradient(to right, #4F46E5, #6366F1);
            color: white;
        }
    </style>
</head>
<body class="bg-gray-50 font-sans">
<%@ include file="/common/header.jsp" %>
<div class="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
    <div class="flex justify-between items-center mb-6">
        <h1 class="text-3xl font-bold text-gray-900 flex items-center">
            <i class="fas fa-user-edit mr-3 text-indigo-600"></i>
            Edit User
        </h1>
        <a href="${pageContext.request.contextPath}/user"
           class="flex items-center text-indigo-600 hover:text-indigo-800">
            <i class="fas fa-arrow-left mr-2"></i> Back to Users
        </a>
    </div>
    <div class="bg-white rounded-lg shadow-lg overflow-hidden border border-gray-200"><%
        String error = (String) request.getAttribute("error");
        if (error != null) {
    %>
        <div class="bg-red-50 border-l-4 border-red-500 p-4 mb-6 rounded-md" role="alert">
            <div class="flex items-center">
                <div class="flex-shrink-0">
                    <i class="fas fa-exclamation-circle text-red-500 text-lg"></i>
                </div>
                <div class="ml-3">
                    <p class="text-sm text-red-700">
                        <span class="font-medium">Error:</span> <%= error %>
                    </p>
                </div>
            </div>
        </div>
        <%
            }
        %>        <%
            UserBean user = (UserBean) request.getAttribute("user");
            if (user != null) {
        %>
        <form action="${pageContext.request.contextPath}/user" method="post">
              <input type="hidden" name="csrfToken" value="${csrfToken}" />
            <input type="hidden" name="originalUsername" value="<%= user.getUsername() %>">
            <%
                String step = (String) request.getAttribute("step");
                if (step == null || step.equals("")) {
            %>
            <div class="p-6">
                <div class="form-header p-4 mb-6 rounded-t-lg">
                    <h2 class="text-xl font-bold">Step 1: Update Basic Information</h2>
                    <p class="text-sm opacity-80 mt-1">Update user credentials and role</p>
                </div>

                <div class="mb-5">
                    <label for="username" class="block text-sm font-medium text-gray-700 mb-1 flex items-center">
                        <i class="fas fa-user mr-2 text-indigo-500"></i>Username
                    </label>
                    <input
                            type="text"
                            name="username"
                            id="username"
                            value="<%= user.getUsername() %>"
                            class="input-field mt-1 block w-full rounded-md border-gray-300 bg-gray-100 shadow-sm px-4 py-2 focus:bg-gray-100 focus:border-indigo-500 focus:ring-0"
                            readonly
                    />
                </div>

                <div class="mb-5">
                    <label for="password" class="block text-sm font-medium text-gray-700 mb-1 flex items-center">
                        <i class="fas fa-lock mr-2 text-indigo-500"></i>Password
                    </label>
                    <input
                            type="password"
                            name="password"
                            id="password"
                            value="<%= user.getPassword() %>"
                            required
                            class="input-field mt-1 block w-full rounded-md border-gray-300 shadow-sm px-4 py-2 bg-gray-50 focus:bg-white focus:border-indigo-500 focus:ring-0"
                    />
                </div>

                <div class="mb-6">
                    <label for="role" class="block text-sm font-medium text-gray-700 mb-1 flex items-center">
                        <i class="fas fa-user-tag mr-2 text-indigo-500"></i>Role
                    </label>
                    <select
                            name="role"
                            id="role"
                            required
                            class="input-field mt-1 block w-full rounded-md border-gray-300 shadow-sm px-4 py-2 bg-gray-50 focus:bg-white focus:border-indigo-500 focus:ring-0"
                    >
                        <option value="">Select Role</option>
                        <%
                            ArrayList<String> roles = (ArrayList<String>) request.getAttribute("roles");
                            if (roles != null) {
                                for (String roleOption : roles) {
                                    String selected = roleOption.equals(user.getRole()) ? "selected" : "";
                        %>
                        <option value="<%= roleOption %>" <%= selected %>><%= roleOption %>
                        </option>
                        <%
                                }
                            }
                        %>
                    </select>
                </div>
                <input type="hidden" name="action" value="selectRole-edit">
                <div class="flex justify-between pt-2">
                    <a href="${pageContext.request.contextPath}/user"
                       class="flex items-center text-indigo-600 hover:text-indigo-800">
                        <i class="fas fa-times mr-2"></i> Cancel
                    </a>
                    <button
                            type="submit"
                            class="next-button flex items-center bg-indigo-600 hover:bg-indigo-700 text-white font-medium py-2 px-6 rounded-md shadow transition-all duration-200"
                    >
                        Next <i class="fas fa-arrow-right ml-2"></i>
                    </button>
                </div>
            </div>
            <%
            } else if (step.equals("country")) {
            %>
            <div class="p-6">
                <div class="form-header p-4 mb-6 rounded-t-lg">
                    <h2 class="text-xl font-bold">Step 2: Location - Country</h2>
                    <p class="text-sm opacity-80 mt-1">Update the country for this user</p>
                </div>

                <div class="bg-indigo-50 rounded-lg p-4 mb-6 border-l-4 border-indigo-400">
                    <h3 class="text-md font-medium text-indigo-800 mb-2">User Information</h3>
                    <div class="grid grid-cols-3 gap-4">
                        <div>
                            <span class="block text-xs text-indigo-600 uppercase tracking-wide">Username</span>
                            <span class="block text-sm font-medium text-gray-900 mt-1"><%= session.getAttribute("editUserUsername") %></span>
                        </div>
                        <div>
                            <span class="block text-xs text-indigo-600 uppercase tracking-wide">Role</span>
                            <span class="block text-sm font-medium text-gray-900 mt-1"><%= session.getAttribute("editUserRole") %></span>
                        </div>
                    </div>
                    <input type="hidden" name="username" value="<%= session.getAttribute("editUserUsername") %>"/>
                    <input type="hidden" name="password" value="<%= session.getAttribute("editUserPassword") %>"/>
                    <input type="hidden" name="role" value="<%= session.getAttribute("editUserRole") %>"/>
                </div>

                <div class="mb-6">
                    <label for="countryId" class="block text-sm font-medium text-gray-700 mb-1 flex items-center">
                        <i class="fas fa-globe-americas mr-2 text-indigo-500"></i>Select Country
                    </label>
                    <select
                            name="countryId"
                            id="countryId"
                            required
                            class="input-field mt-1 block w-full rounded-md border-gray-300 shadow-sm px-4 py-2 bg-gray-50 focus:bg-white focus:border-indigo-500 focus:ring-0"
                    >
                        <option value="">Select Country</option>
                        <c:forEach var="country" items="${countries}">
                            <option value="${country.countryId}">${country.countryName}</option>
                        </c:forEach>
                    </select>
                </div>

                <input type="hidden" name="action" value="selectCountry-edit">
                <div class="flex justify-between pt-2">
                    <a href="javascript:history.back()"
                       class="flex items-center text-indigo-600 hover:text-indigo-800">
                        <i class="fas fa-arrow-left mr-2"></i> Back
                    </a>
                    <button
                            type="submit"
                            class="next-button flex items-center bg-indigo-600 hover:bg-indigo-700 text-white font-medium py-2 px-6 rounded-md shadow transition-all duration-200"
                    >
                        Next <i class="fas fa-arrow-right ml-2"></i>
                    </button>
                </div>
            </div>
            <%
            } else if (step.equals("city")) {
            %>
            <div class="p-6">
                <div class="form-header p-4 mb-6 rounded-t-lg">
                    <h2 class="text-xl font-bold">Step 3: Location - City</h2>
                    <p class="text-sm opacity-80 mt-1">Update the city for this user</p>
                </div>

                <div class="bg-indigo-50 rounded-lg p-4 mb-6 border-l-4 border-indigo-400">
                    <h3 class="text-md font-medium text-indigo-800 mb-2">User Information</h3>
                    <div class="grid grid-cols-3 gap-4">
                        <div>
                            <span class="block text-xs text-indigo-600 uppercase tracking-wide">Username</span>
                            <span class="block text-sm font-medium text-gray-900 mt-1"><%= session.getAttribute("editUserUsername") %></span>
                        </div>
                        <div>
                            <span class="block text-xs text-indigo-600 uppercase tracking-wide">Role</span>
                            <span class="block text-sm font-medium text-gray-900 mt-1"><%= session.getAttribute("editUserRole") %></span>
                        </div>
                        <div>
                            <span class="block text-xs text-indigo-600 uppercase tracking-wide">Country</span>
                            <span class="block text-sm font-medium text-gray-900 mt-1"><%= session.getAttribute("editUserCountryId") %></span>
                        </div>
                    </div>
                    <input type="hidden" name="username" value="<%= session.getAttribute("editUserUsername") %>"/>
                    <input type="hidden" name="password" value="<%= session.getAttribute("editUserPassword") %>"/>
                    <input type="hidden" name="role" value="<%= session.getAttribute("editUserRole") %>"/>
                    <input type="hidden" name="country" value="<%= session.getAttribute("editUserCountryId") %>"/>
                </div>

                <div class="mb-6">
                    <label for="cityId" class="block text-sm font-medium text-gray-700 mb-1 flex items-center">
                        <i class="fas fa-city mr-2 text-indigo-500"></i>Select City
                    </label>
                    <select
                            name="cityId"
                            id="cityId"
                            required
                            class="input-field mt-1 block w-full rounded-md border-gray-300 shadow-sm px-4 py-2 bg-gray-50 focus:bg-white focus:border-indigo-500 focus:ring-0"
                    >
                        <option value="">Select City</option>
                        <c:forEach var="city" items="${cities}">
                            <option value="${city.cityId}">${city.cityName}</option>
                        </c:forEach>
                    </select>
                </div>

                <input type="hidden" name="action" value="selectCity-edit">
                <div class="flex justify-between pt-2">
                    <a href="javascript:history.back()"
                       class="flex items-center text-indigo-600 hover:text-indigo-800">
                        <i class="fas fa-arrow-left mr-2"></i> Back
                    </a>
                    <button
                            type="submit"
                            class="next-button flex items-center bg-indigo-600 hover:bg-indigo-700 text-white font-medium py-2 px-6 rounded-md shadow transition-all duration-200"
                    >
                        Next <i class="fas fa-arrow-right ml-2"></i>
                    </button>
                </div>
            </div>
            <%
            } else if (step.equals("location")) {
            %>
            <div class="p-6">
                <div class="form-header p-4 mb-6 rounded-t-lg">
                    <h2 class="text-xl font-bold">Step 4: Final - Location Selection</h2>
                    <p class="text-sm opacity-80 mt-1">Complete user setup by assigning a specific location</p>
                </div>

                <div class="bg-indigo-50 rounded-lg p-4 mb-6 border-l-4 border-indigo-400">
                    <h3 class="text-md font-medium text-indigo-800 mb-2">User Information</h3>
                    <div class="grid grid-cols-2 gap-4 mb-3">
                        <div>
                            <span class="block text-xs text-indigo-600 uppercase tracking-wide">Username</span>
                            <span class="block text-sm font-medium text-gray-900 mt-1"><%= session.getAttribute("editUserUsername") %></span>
                        </div>
                        <div>
                            <span class="block text-xs text-indigo-600 uppercase tracking-wide">Role</span>
                            <span class="block text-sm font-medium text-gray-900 mt-1"><%= session.getAttribute("editUserRole") %></span>
                        </div>
                    </div>
                    <div class="grid grid-cols-2 gap-4">
                        <div>
                            <span class="block text-xs text-indigo-600 uppercase tracking-wide">Country</span>
                            <span class="block text-sm font-medium text-gray-900 mt-1"><%= session.getAttribute("editUserCountryId") %></span>
                        </div>
                        <div>
                            <span class="block text-xs text-indigo-600 uppercase tracking-wide">City</span>
                            <span class="block text-sm font-medium text-gray-900 mt-1"><%= session.getAttribute("editUserCityId") %></span>
                        </div>
                    </div>
                    <input type="hidden" name="username" value="<%= session.getAttribute("editUserUsername") %>"/>
                    <input type="hidden" name="password" value="<%= session.getAttribute("editUserPassword") %>"/>
                    <input type="hidden" name="role" value="<%= session.getAttribute("editUserRole") %>"/>
                    <input type="hidden" name="country" value="<%= session.getAttribute("editUserCountryId") %>"/>
                    <input type="hidden" name="city" value="<%= session.getAttribute("editUserCityId") %>"/>
                </div>

                <div class="mb-6">
                    <label for="locationId" class="block text-sm font-medium text-gray-700 mb-1 flex items-center">
                        <i class="<%= request.getAttribute("locationType").equals("Shop") ? "fas fa-store" : "fas fa-warehouse" %> mr-2 text-indigo-500"></i>
                        Select <%= request.getAttribute("locationType") %>
                    </label>
                    <select
                            name="locationId"
                            id="locationId"
                            required
                            class="input-field mt-1 block w-full rounded-md border-gray-300 shadow-sm px-4 py-2 bg-gray-50 focus:bg-white focus:border-indigo-500 focus:ring-0"
                    >
                        <option value="">Select <%= request.getAttribute("locationType") %>
                        </option>
                        <c:if test="${locationType == 'Shop'}">
                            <c:forEach var="location" items="${locations}">
                                <option value="${location.shopId}" ${user.store_id == location.shopId ? 'selected' : ''}>${location.shopName}</option>
                            </c:forEach>
                        </c:if>
                        <c:if test="${locationType == 'Warehouse'}">
                            <c:forEach var="location" items="${locations}">
                                <option value="${location.warehouseId}" ${user.warehouse_id == location.warehouseId ? 'selected' : ''}>${location.warehouseName}</option>
                            </c:forEach>
                        </c:if>
                    </select>
                </div>

                <input type="hidden" name="action" value="updateUser">
                <div class="flex justify-between pt-2">
                    <a href="javascript:history.back()"
                       class="flex items-center text-indigo-600 hover:text-indigo-800">
                        <i class="fas fa-arrow-left mr-2"></i> Back
                    </a>
                    <button
                            type="submit"
                            class="next-button flex items-center bg-green-600 hover:bg-green-700 text-white font-medium py-2 px-6 rounded-md shadow transition-all duration-200"
                    >
                        <i class="fas fa-user-edit mr-2"></i> Update User
                    </button>
                </div>
            </div>
            <%
                }
            %>
        </form>
        <%
        } else {
        %>
        <div class="p-6">
            <div class="bg-red-50 border-l-4 border-red-500 p-6 rounded-lg shadow-md mb-6" role="alert">
                <div class="flex items-center">
                    <div class="flex-shrink-0">
                        <i class="fas fa-exclamation-circle text-red-500 text-2xl"></i>
                    </div>
                    <div class="ml-4">
                        <h3 class="text-lg font-medium text-red-800">User Not Found</h3>
                        <p class="text-red-700 mt-1">
                            The requested user could not be found in the system. Please check that the username is
                            correct and try again.
                        </p>
                    </div>
                </div>
                <div class="mt-4 flex justify-center">
                    <a href="${pageContext.request.contextPath}/user"
                       class="flex items-center text-red-600 hover:text-red-800 font-medium border border-red-600 hover:border-red-800 rounded-md px-4 py-2 transition-all duration-200">
                        <i class="fas fa-arrow-left mr-2"></i> Return to User Management
                    </a>
                </div>
            </div>
        </div>
        <%
            }
        %></div>
    <div class="container mx-auto px-4 sm:px-6 lg:px-8 mt-8 mb-4">
        <div class="border-t border-gray-200 pt-4 text-center text-sm text-gray-500">
            <p>© 2023 FreshChain - Supply Chain Management System</p>
            <div class="mt-2 flex justify-center space-x-6">
                <a href="#" class="text-gray-500 hover:text-indigo-600 transition-colors duration-200">
                    <i class="fab fa-facebook"></i>
                </a>
                <a href="#" class="text-gray-500 hover:text-indigo-600 transition-colors duration-200">
                    <i class="fab fa-twitter"></i>
                </a>
                <a href="#" class="text-gray-500 hover:text-indigo-600 transition-colors duration-200">
                    <i class="fab fa-linkedin"></i>
                </a>
                <a href="#" class="text-gray-500 hover:text-indigo-600 transition-colors duration-200">
                    <i class="fab fa-instagram"></i>
                </a>
            </div>
        </div>
    </div>
</body>
</html>
