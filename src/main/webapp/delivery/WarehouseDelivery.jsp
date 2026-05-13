<%@ page contentType="text/html;charset=UTF-8" language="java" %> <%@ page
import="java.util.*, com.freshchain.bean.ReserveBean, com.freshchain.bean.BorrowRequestBean" %> <%@
taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>

<!DOCTYPE html>
<html>
  <head>
    <title>Warehouse Delivery Management</title>
    <%@ include file="/common/header.jsp" %>
    <link
      href="https://cdn.jsdelivr.net/npm/tailwindcss@2.2.19/dist/tailwind.min.css"
      rel="stylesheet"
    />
    <link
      href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0-beta3/css/all.min.css"
      rel="stylesheet"
    />
  </head>
  <body class="bg-gray-100 font-sans min-h-screen flex flex-col">
    <div class="flex-grow">
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-6">
        <!-- Page Header -->
        <div class="mb-8">
          <div
            class="flex flex-col md:flex-row md:justify-between md:items-center"
          >
            <div>
              <h1 class="text-3xl font-bold text-gray-900 flex items-center">
                <i class="fas fa-truck-loading mr-3 text-indigo-600"></i>
                Warehouse Delivery Dashboard
              </h1>
              <p class="text-gray-500 mt-1">
                Manage and track all deliveries across warehouses and shops
              </p>
            </div>
            <div class="mt-4 md:mt-0 flex space-x-3">
              <form
                method="get"
                action="<%= request.getContextPath() %>/WarehouseDelivery"
                class="inline-block"
              >
                <button
                  type="submit"
                  class="px-4 py-2 bg-indigo-600 text-white rounded-lg hover:bg-indigo-700 shadow-md transition-all duration-200 flex items-center"
                >
                  <i class="fas fa-sync-alt mr-2"></i> Refresh Data
                </button>
              </form>
              <a
                href="<%= request.getContextPath() %>/warehouse/WarehouseStaffMain.jsp"
                class="px-4 py-2 bg-green-600 text-white rounded-lg hover:bg-green-700 shadow-md transition-all duration-200 flex items-center"
              >
                <i class="fas fa-warehouse mr-2"></i> Dashboard
              </a>
              <a
                href="<%= request.getContextPath() %>/common/dev_navigation.jsp"
                class="px-4 py-2 bg-gray-600 text-white rounded-lg hover:bg-gray-700 shadow-md transition-all duration-200 flex items-center"
              >
                <i class="fas fa-sitemap mr-2"></i> Navigation
              </a>
            </div>
          </div>
        </div>

        <!-- Status Messages -->
        <c:if test="${param.delivery == 'success'}">
          <div
            class="bg-green-100 border-l-4 border-green-500 text-green-700 p-4 mb-6 rounded shadow"
            role="alert"
          >
            <div class="flex items-center">
              <i class="fas fa-check-circle mr-3 text-green-500"></i>
              <p>Delivery marked as completed successfully!</p>
            </div>
          </div>
        </c:if>
        <c:if test="${param.delivery == 'fail'}">
          <div
            class="bg-red-100 border-l-4 border-red-500 text-red-700 p-4 mb-6 rounded shadow"
            role="alert"
          >
            <div class="flex items-center">
              <i class="fas fa-exclamation-circle mr-3 text-red-500"></i>
              <p>Failed to mark delivery as completed. Please try again.</p>
            </div>
          </div>
        </c:if>

        <h2 class="text-2xl font-bold text-gray-800 mb-4 flex items-center">
          <i class="fas fa-boxes mr-3 text-indigo-500"></i> Pending Reservations
        </h2>

        <c:choose>
          <c:when test="${not empty reservations}">
            <div class="overflow-x-auto bg-white rounded-lg shadow mb-8">
              <table class="min-w-full bg-white">
                <thead>
                  <tr
                    class="bg-gradient-to-r from-blue-600 to-blue-500 text-white"
                  >
                    <th class="px-4 py-3 text-left">Reservation ID</th>
                    <th class="px-4 py-3 text-left">Fruit ID</th>
                    <th class="px-4 py-3 text-left">Shop ID</th>
                    <th class="px-4 py-3 text-left">Quantity</th>
                    <th class="px-4 py-3 text-left">Reserve Date</th>
                    <th class="px-4 py-3 text-left">Status</th>
                    <th class="px-4 py-3 text-center">Action</th>
                  </tr>
                </thead>
                <tbody>
                  <c:forEach var="r" items="${reservations}" varStatus="status">
                    <tr
                      class="${status.count % 2 == 0 ? 'bg-gray-50' : 'bg-white'} hover:bg-blue-50 transition-colors duration-200"
                    >
                      <td class="px-4 py-3 border-t">${r.reservationId}</td>
                      <td class="px-4 py-3 border-t">${r.fruitId}</td>
                      <td class="px-4 py-3 border-t">${r.shopId}</td>
                      <td class="px-4 py-3 border-t">${r.quantity}</td>
                      <td class="px-4 py-3 border-t">${r.reserveDate}</td>
                      <td class="px-4 py-3 border-t">
                        <span
                          class="inline-flex items-center px-2.5 py-1 rounded-full text-xs font-medium ${r.status == 'Approved' ? 'bg-blue-100 text-blue-800' : 'bg-gray-100 text-gray-800'}"
                        >
                          ${r.status}
                        </span>
                      </td>
                      <td class="px-4 py-3 border-t text-center">
                        <form method="post" action="<%= request.getContextPath() %>/Delivery">
                          <input type="hidden" name="csrfToken" value="${csrfToken}" />
                          <input type="hidden" name="action" value="start" />
                          <input
                            type="hidden"
                            name="type"
                            value="Reservation"
                          />
                          <input
                            type="hidden"
                            name="referenceId"
                            value="${r.reservationId}"
                          />
                          <button
                            type="submit"
                            class="bg-blue-600 hover:bg-blue-700 text-white px-3 py-1 rounded-md transition-colors duration-200 flex items-center mx-auto"
                          >
                            <i class="fas fa-truck mr-2"></i> Start Delivery
                          </button>
                        </form>
                      </td>
                    </tr>
                  </c:forEach>
                </tbody>
              </table>
            </div>
          </c:when>
          <c:otherwise>
            <div class="bg-gray-50 p-6 rounded-lg shadow-sm mb-8 text-center">
              <i class="fas fa-info-circle text-gray-400 text-4xl mb-3"></i>
              <p class="text-gray-600">
                No pending reservations available at this time.
              </p>
            </div>
          </c:otherwise>
        </c:choose>

        <h2
          class="text-2xl font-bold text-gray-800 mb-4 mt-8 flex items-center"
        >
          <i class="fas fa-exchange-alt mr-3 text-indigo-500"></i> Approved
          Borrow Requests
        </h2>

        <c:choose>
          <c:when test="${not empty borrowRequests}">
            <div class="overflow-x-auto bg-white rounded-lg shadow mb-8">
              <table class="min-w-full bg-white">
                <thead>
                  <tr
                    class="bg-gradient-to-r from-indigo-600 to-indigo-500 text-white"
                  >
                    <th class="px-4 py-3 text-left">Request ID</th>
                    <th class="px-4 py-3 text-left">From Shop</th>
                    <th class="px-4 py-3 text-left">To Shop</th>
                    <th class="px-4 py-3 text-left">Fruit ID</th>
                    <th class="px-4 py-3 text-left">Quantity</th>
                    <th class="px-4 py-3 text-left">Status</th>
                    <th class="px-4 py-3 text-center">Action</th>
                  </tr>
                </thead>
                <tbody>
                  <c:forEach
                    var="b"
                    items="${borrowRequests}"
                    varStatus="status"
                  >
                    <tr
                      class="${status.count % 2 == 0 ? 'bg-gray-50' : 'bg-white'} hover:bg-indigo-50 transition-colors duration-200"
                    >
                      <td class="px-4 py-3 border-t">${b.requestId}</td>
                      <td class="px-4 py-3 border-t">${b.fromShopId}</td>
                      <td class="px-4 py-3 border-t">${b.toShopId}</td>
                      <td class="px-4 py-3 border-t">${b.fruitId}</td>
                      <td class="px-4 py-3 border-t">${b.quantity}</td>
                      <td class="px-4 py-3 border-t">
                        <span
                          class="inline-flex items-center px-2.5 py-1 rounded-full text-xs font-medium ${b.status == 'Approved' ? 'bg-green-100 text-green-800' : 'bg-yellow-100 text-yellow-800'}"
                        >
                          ${b.status}
                        </span>
                      </td>
                      <td class="px-4 py-3 border-t text-center">
                        <form method="post" action="<%= request.getContextPath() %>/Delivery">
                          <input type="hidden" name="csrfToken" value="${csrfToken}" />
                          <input type="hidden" name="action" value="start" />
                          <input type="hidden" name="type" value="Borrow" />
                          <input
                            type="hidden"
                            name="referenceId"
                            value="${b.requestId}"
                          />
                          <button
                            type="submit"
                            class="bg-indigo-600 hover:bg-indigo-700 text-white px-3 py-1 rounded-md transition-colors duration-200 flex items-center mx-auto"
                          >
                            <i class="fas fa-truck mr-2"></i> Start Delivery
                          </button>
                        </form>
                      </td>
                    </tr>
                  </c:forEach>
                </tbody>
              </table>
            </div>
          </c:when>
          <c:otherwise>
            <div class="bg-gray-50 p-6 rounded-lg shadow-sm mb-8 text-center">
              <i class="fas fa-info-circle text-gray-400 text-4xl mb-3"></i>
              <p class="text-gray-600">
                No approved borrow requests available at this time.
              </p>
            </div>
          </c:otherwise>
        </c:choose>

        <div class="flex flex-wrap gap-4 mt-8">
          <a
            href="<%= request.getContextPath() %>/warehouse/WarehouseStaffMain.jsp"
            class="bg-green-600 hover:bg-green-700 text-white px-4 py-2 rounded-md transition-colors duration-200 flex items-center"
          >
            <i class="fas fa-warehouse mr-2"></i> Back to Dashboard
          </a>
          <a
            href="<%= request.getContextPath() %>/delivery/ViewDeliveries.jsp"
            class="bg-blue-600 hover:bg-blue-700 text-white px-4 py-2 rounded-md transition-colors duration-200 flex items-center"
          >
            <i class="fas fa-clipboard-list mr-2"></i> View All Deliveries
          </a>
        </div>
      </div>
    </div>
    <%@ include file="/common/footer.jsp" %>
  </body>
</html>
