<%@ page pageEncoding="UTF-8" %> <%@ taglib
uri="http://java.sun.com/jsp/jstl/core" prefix="c" %> <%@ page
import="java.util.ArrayList" %>

<!DOCTYPE html>
<html>
  <head>
    <meta charset="UTF-8" />
    <title>Add User | FreshChain</title>
    <link
      href="https://cdn.jsdelivr.net/npm/tailwindcss@2.2.19/dist/tailwind.min.css"
      rel="stylesheet"
    />
  </head>
  <body class="bg-gray-100 font-sans">
    <%@ include file="common/header.jsp" %>
    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-6">
      <h1 class="text-3xl font-bold text-gray-900 mb-6">Add New User</h1>
      <div class="bg-white shadow overflow-hidden sm:rounded-md p-6">
        <% String error = (String) request.getAttribute("error"); if (error !=
        null) { %>
        <div
          class="alert alert-danger bg-red-100 border border-red-400 text-red-700 px-4 py-3 rounded mb-4"
          role="alert"
        >
          <span class="font-bold">Error:</span> <%= error %>
        </div>
        <% } %>
        <form action="${pageContext.request.contextPath}/user" method="post">
          <% String step = (String) request.getAttribute("step"); if (step ==
          null || step.equals("")) { %>
          <div class="mb-4">
            <label
              for="username"
              class="block text-sm font-medium text-gray-700"
              >Username</label
            >
            <input
              type="text"
              name="username"
              id="username"
              required
              class="mt-1 block w-full rounded-md border-gray-300 shadow-sm focus:border-indigo-300 focus:ring focus:ring-indigo-200 focus:ring-opacity-50"
            />
          </div>
          <div class="mb-4">
            <label
              for="password"
              class="block text-sm font-medium text-gray-700"
              >Password</label
            >
            <input
              type="password"
              name="password"
              id="password"
              required
              class="mt-1 block w-full rounded-md border-gray-300 shadow-sm focus:border-indigo-300 focus:ring focus:ring-indigo-200 focus:ring-opacity-50"
            />
          </div>
          <div class="mb-4">
            <label for="role" class="block text-sm font-medium text-gray-700"
              >Role</label
            >
            <select
              name="role"
              id="role"
              required
              class="mt-1 block w-full rounded-md border-gray-300 shadow-sm focus:border-indigo-300 focus:ring focus:ring-indigo-200 focus:ring-opacity-50"
            >
              <option value="">Select Role</option>
              <option value="StoreStaff">Shop Staff</option>
              <option value="WarehouseStaff">Warehouse Staff</option>
              <option value="Admin">Senior Management</option>
            </select>
          </div>
          <input type="hidden" name="action" value="selectRole" />
          <div class="flex justify-end">
            <button
              type="submit"
              class="bg-blue-600 hover:bg-blue-700 text-white font-bold py-2 px-4 rounded"
            >
              Next
            </button>
          </div>
          <% } else if (step.equals("country")) { %>
          <div class="mb-4">
            <label
              for="username"
              class="block text-sm font-medium text-gray-700"
              >Username</label
            >
            <input type="text" name="username" id="username" value="<%=
            session.getAttribute("newUserUsername") %>" disabled class="mt-1
            block w-full rounded-md border-gray-300 bg-gray-100 shadow-sm
            focus:border-indigo-300 focus:ring focus:ring-indigo-200
            focus:ring-opacity-50" />
          </div>
          <div class="mb-4">
            <label
              for="password"
              class="block text-sm font-medium text-gray-700"
              >Password</label
            >
            <input type="password" name="password" id="password" value="<%=
            session.getAttribute("newUserPassword") %>" disabled class="mt-1
            block w-full rounded-md border-gray-300 bg-gray-100 shadow-sm
            focus:border-indigo-300 focus:ring focus:ring-indigo-200
            focus:ring-opacity-50" />
          </div>
          <div class="mb-4">
            <label for="role" class="block text-sm font-medium text-gray-700"
              >Role</label
            >
            <input type="text" name="role" id="role" value="<%=
            session.getAttribute("newUserRole") %>" disabled class="mt-1 block
            w-full rounded-md border-gray-300 bg-gray-100 shadow-sm
            focus:border-indigo-300 focus:ring focus:ring-indigo-200
            focus:ring-opacity-50" />
          </div>
          <div class="mb-4">
            <label
              for="countryId"
              class="block text-sm font-medium text-gray-700"
              >Country</label
            >
            <select
              name="countryId"
              id="countryId"
              required
              class="mt-1 block w-full rounded-md border-gray-300 shadow-sm focus:border-indigo-300 focus:ring focus:ring-indigo-200 focus:ring-opacity-50"
            >
              <option value="">Select Country</option>
              <c:forEach var="country" items="${countries}">
                <option value="${country.countryId}">
                  ${country.countryName}
                </option>
              </c:forEach>
            </select>
          </div>
          <input type="hidden" name="action" value="selectCountry" />
          <div class="flex justify-end">
            <button
              type="submit"
              class="bg-blue-600 hover:bg-blue-700 text-white font-bold py-2 px-4 rounded"
            >
              Next
            </button>
          </div>
          <% } else if (step.equals("city")) { %>
          <div class="mb-4">
            <label
              for="username"
              class="block text-sm font-medium text-gray-700"
              >Username</label
            >
            <input type="text" name="username" id="username" value="<%=
            session.getAttribute("newUserUsername") %>" disabled class="mt-1
            block w-full rounded-md border-gray-300 bg-gray-100 shadow-sm
            focus:border-indigo-300 focus:ring focus:ring-indigo-200
            focus:ring-opacity-50" />
          </div>
          <div class="mb-4">
            <label
              for="password"
              class="block text-sm font-medium text-gray-700"
              >Password</label
            >
            <input type="password" name="password" id="password" value="<%=
            session.getAttribute("newUserPassword") %>" disabled class="mt-1
            block w-full rounded-md border-gray-300 bg-gray-100 shadow-sm
            focus:border-indigo-300 focus:ring focus:ring-indigo-200
            focus:ring-opacity-50" />
          </div>
          <div class="mb-4">
            <label for="role" class="block text-sm font-medium text-gray-700"
              >Role</label
            >
            <input type="text" name="role" id="role" value="<%=
            session.getAttribute("newUserRole") %>" disabled class="mt-1 block
            w-full rounded-md border-gray-300 bg-gray-100 shadow-sm
            focus:border-indigo-300 focus:ring focus:ring-indigo-200
            focus:ring-opacity-50" />
          </div>
          <div class="mb-4">
            <label for="country" class="block text-sm font-medium text-gray-700"
              >Country</label
            >
            <input type="text" name="country" id="country" value="<%=
            session.getAttribute("newUserCountryId") %>" disabled class="mt-1
            block w-full rounded-md border-gray-300 bg-gray-100 shadow-sm
            focus:border-indigo-300 focus:ring focus:ring-indigo-200
            focus:ring-opacity-50" />
          </div>
          <div class="mb-4">
            <label for="cityId" class="block text-sm font-medium text-gray-700"
              >City</label
            >
            <select
              name="cityId"
              id="cityId"
              required
              class="mt-1 block w-full rounded-md border-gray-300 shadow-sm focus:border-indigo-300 focus:ring focus:ring-indigo-200 focus:ring-opacity-50"
            >
              <option value="">Select City</option>
              <c:forEach var="city" items="${cities}">
                <option value="${city.cityId}">${city.cityName}</option>
              </c:forEach>
            </select>
          </div>
          <input type="hidden" name="action" value="selectCity" />
          <div class="flex justify-end">
            <button
              type="submit"
              class="bg-blue-600 hover:bg-blue-700 text-white font-bold py-2 px-4 rounded"
            >
              Next
            </button>
          </div>
          <% } else if (step.equals("location")) { %>
          <div class="mb-4">
            <label
              for="username"
              class="block text-sm font-medium text-gray-700"
              >Username</label
            >
            <input type="text" name="username" id="username" value="<%=
            session.getAttribute("newUserUsername") %>" disabled class="mt-1
            block w-full rounded-md border-gray-300 bg-gray-100 shadow-sm
            focus:border-indigo-300 focus:ring focus:ring-indigo-200
            focus:ring-opacity-50" />
          </div>
          <div class="mb-4">
            <label
              for="password"
              class="block text-sm font-medium text-gray-700"
              >Password</label
            >
            <input type="password" name="password" id="password" value="<%=
            session.getAttribute("newUserPassword") %>" disabled class="mt-1
            block w-full rounded-md border-gray-300 bg-gray-100 shadow-sm
            focus:border-indigo-300 focus:ring focus:ring-indigo-200
            focus:ring-opacity-50" />
          </div>
          <div class="mb-4">
            <label for="role" class="block text-sm font-medium text-gray-700"
              >Role</label
            >
            <input type="text" name="role" id="role" value="<%=
            session.getAttribute("newUserRole") %>" disabled class="mt-1 block
            w-full rounded-md border-gray-300 bg-gray-100 shadow-sm
            focus:border-indigo-300 focus:ring focus:ring-indigo-200
            focus:ring-opacity-50" />
          </div>
          <div class="mb-4">
            <label for="country" class="block text-sm font-medium text-gray-700"
              >Country</label
            >
            <input type="text" name="country" id="country" value="<%=
            session.getAttribute("newUserCountryId") %>" disabled class="mt-1
            block w-full rounded-md border-gray-300 bg-gray-100 shadow-sm
            focus:border-indigo-300 focus:ring focus:ring-indigo-200
            focus:ring-opacity-50" />
          </div>
          <div class="mb-4">
            <label for="city" class="block text-sm font-medium text-gray-700"
              >City</label
            >
            <input type="text" name="city" id="city" value="<%=
            session.getAttribute("newUserCityId") %>" disabled class="mt-1 block
            w-full rounded-md border-gray-300 bg-gray-100 shadow-sm
            focus:border-indigo-300 focus:ring focus:ring-indigo-200
            focus:ring-opacity-50" />
          </div>
          <div class="mb-4">
            <label
              for="locationId"
              class="block text-sm font-medium text-gray-700"
              ><%= request.getAttribute("locationType") %> Name</label
            >
            <select
              name="locationId"
              id="locationId"
              required
              class="mt-1 block w-full rounded-md border-gray-300 shadow-sm focus:border-indigo-300 focus:ring focus:ring-indigo-200 focus:ring-opacity-50"
            >
              <option value="">
                Select <%= request.getAttribute("locationType") %>
              </option>
              <c:if test="${locationType == 'Shop'}">
                <c:forEach var="location" items="${locations}">
                  <option value="${location.shopId}">
                    ${location.shopName}
                  </option>
                </c:forEach>
              </c:if>
              <c:if test="${locationType == 'Warehouse'}">
                <c:forEach var="location" items="${locations}">
                  <option value="${location.warehouseId}">
                    ${location.warehouseName}
                  </option>
                </c:forEach>
              </c:if>
            </select>
          </div>
          <input type="hidden" name="action" value="createUser" />
          <div class="flex justify-end">
            <button
              type="submit"
              class="bg-green-500 hover:bg-green-600 text-white font-bold py-2 px-4 rounded"
            >
              Create User
            </button>
          </div>
          <% } %>
        </form>
      </div>
    </div>
  </body>
</html>
