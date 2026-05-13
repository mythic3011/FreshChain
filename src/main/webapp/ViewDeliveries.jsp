<%@ page import="java.util.*, ict.bean.DeliveryBean" %> <%@ page
import="ict.db.DeliveryDB" %> <%@ page import="ict.db.StockDB" %> <%@ page
contentType="text/html;charset=UTF-8" language="java" %> <% String dbUrl =
application.getInitParameter("dbUrl"); String dbUser =
application.getInitParameter("dbUser"); String dbPassword =
application.getInitParameter("dbPassword"); DeliveryDB deliveryDB = new
DeliveryDB(dbUrl, dbUser, dbPassword); List<DeliveryBean>
  deliveries = deliveryDB.getAllDeliveries(); StockDB stockDB = new
  StockDB(dbUrl, dbUser, dbPassword); %>
  <!DOCTYPE html>
  <html>
    <head>
      <title>Deliveries</title>
      <%@ include file="common/header.jsp" %>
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
                  <i class="fas fa-truck mr-3 text-indigo-600"></i>
                  Delivery Records
                </h1>
                <p class="text-gray-500 mt-1">
                  Track and manage all fruit deliveries across the FreshChain
                  system
                </p>
              </div>
              <div class="mt-4 md:mt-0 flex space-x-3">
                <form
                  method="get"
                  action="delivery/delivery/ViewDeliveries.jsp"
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
                  href="warehouse/warehouse/WarehouseStaffMain.jsp"
                  class="px-4 py-2 bg-green-600 text-white rounded-lg hover:bg-green-700 shadow-md transition-all duration-200 flex items-center"
                >
                  <i class="fas fa-warehouse mr-2"></i> Dashboard
                </a>
                <a
                  href="common/common/dev_navigation.jsp"
                  class="px-4 py-2 bg-gray-600 text-white rounded-lg hover:bg-gray-700 shadow-md transition-all duration-200 flex items-center"
                >
                  <i class="fas fa-sitemap mr-2"></i> Navigation
                </a>
              </div>
            </div>
          </div>

          <h2 class="text-2xl font-bold text-gray-800 mb-4 flex items-center">
            <i class="fas fa-shipping-fast mr-3 text-yellow-500"></i> Deliveries
            In Progress
          </h2>

          <div class="overflow-x-auto bg-white rounded-lg shadow mb-8">
            <table class="min-w-full bg-white">
              <thead>
                <tr
                  class="bg-gradient-to-r from-yellow-500 to-yellow-400 text-white"
                >
                  <th class="px-4 py-3 text-left">ID</th>
                  <th class="px-4 py-3 text-left">Fruit ID</th>
                  <th class="px-4 py-3 text-left">Type</th>
                  <th class="px-4 py-3 text-left">Reference</th>
                  <th class="px-4 py-3 text-left">From</th>
                  <th class="px-4 py-3 text-left">To</th>
                  <th class="px-4 py-3 text-left">Created At</th>
                  <th class="px-4 py-3 text-center">Action</th>
                </tr>
              </thead>
              <tbody>
                <% for (DeliveryBean d : deliveries) { String status = "";
                String type = d.getType(); String refId = d.getReferenceId(); if
                ("Reservation".equalsIgnoreCase(type)) { status =
                stockDB.getReservationStatus(refId); } else if
                ("Borrow".equalsIgnoreCase(type)) { status =
                stockDB.getBorrowStatus(refId); } if
                ("Delivering".equalsIgnoreCase(status)) { %>
                <tr class="hover:bg-yellow-50 transition-colors duration-200">
                  <td class="px-4 py-3 border-t"><%= d.getDeliveryId() %></td>
                  <td class="px-4 py-3 border-t"><%= d.getFruitId() %></td>
                  <td class="px-4 py-3 border-t"><%= d.getType() %></td>
                  <td class="px-4 py-3 border-t"><%= d.getReferenceId() %></td>
                  <td class="px-4 py-3 border-t"><%= d.getFromLocation() %></td>
                  <td class="px-4 py-3 border-t"><%= d.getToLocation() %></td>
                  <td class="px-4 py-3 border-t"><%= d.getDeliveredAt() %></td>
                  <td class="px-4 py-3 border-t text-center">
                    <form method="post" action="Delivery">
                      <input type="hidden" name="action" value="finish" />
                      <input
                        type="hidden"
                        name="type"
                        value="<%= d.getType() %>"
                      />
                      <input
                        type="hidden"
                        name="referenceId"
                        value="<%= d.getReferenceId() %>"
                      />
                      <button
                        type="submit"
                        class="bg-green-500 hover:bg-green-600 text-white px-3 py-1 rounded-md transition-colors duration-200 flex items-center mx-auto"
                      >
                        <i class="fas fa-check mr-2"></i> Complete
                      </button>
                    </form>
                  </td>
                </tr>
                <% } } %>
              </tbody>
            </table>
          </div>

          <h2
            class="text-2xl font-bold text-gray-800 mb-4 mt-8 flex items-center"
          >
            <i class="fas fa-check-circle mr-3 text-green-500"></i> Completed
            Deliveries
          </h2>

          <div class="overflow-x-auto bg-white rounded-lg shadow mb-8">
            <table class="min-w-full bg-white">
              <thead>
                <tr
                  class="bg-gradient-to-r from-green-600 to-green-500 text-white"
                >
                  <th class="px-4 py-3 text-left">ID</th>
                  <th class="px-4 py-3 text-left">Fruit ID</th>
                  <th class="px-4 py-3 text-left">Type</th>
                  <th class="px-4 py-3 text-left">Reference</th>
                  <th class="px-4 py-3 text-left">From</th>
                  <th class="px-4 py-3 text-left">To</th>
                  <th class="px-4 py-3 text-left">Created At</th>
                  <th class="px-4 py-3 text-left">Delivered Time</th>
                </tr>
              </thead>
              <tbody>
                <% for (DeliveryBean d : deliveries) { String status = "";
                String type = d.getType(); String refId = d.getReferenceId(); if
                ("Reservation".equalsIgnoreCase(type)) { status =
                stockDB.getReservationStatus(refId); } else if
                ("Borrow".equalsIgnoreCase(type)) { status =
                stockDB.getBorrowStatus(refId); } if
                ("Delivered".equalsIgnoreCase(status)) { %>
                <tr class="hover:bg-green-50 transition-colors duration-200">
                  <td class="px-4 py-3 border-t"><%= d.getDeliveryId() %></td>
                  <td class="px-4 py-3 border-t"><%= d.getFruitId() %></td>
                  <td class="px-4 py-3 border-t"><%= d.getType() %></td>
                  <td class="px-4 py-3 border-t"><%= d.getReferenceId() %></td>
                  <td class="px-4 py-3 border-t"><%= d.getFromLocation() %></td>
                  <td class="px-4 py-3 border-t"><%= d.getToLocation() %></td>
                  <td class="px-4 py-3 border-t"><%= d.getDeliveredAt() %></td>
                  <td class="px-4 py-3 border-t">
                    <span
                      class="inline-flex items-center px-2.5 py-1 rounded-full text-xs font-medium bg-green-100 text-green-800"
                    >
                      <%= d.getDeliveredTime() != null ? d.getDeliveredTime() :
                      "-" %>
                    </span>
                  </td>
                </tr>
                <% } } %>
              </tbody>
            </table>
          </div>

          <div class="flex flex-wrap gap-4 mt-8">
            <a
              href="delivery/delivery/WarehouseDelivery.jsp"
              class="bg-indigo-600 hover:bg-indigo-700 text-white px-4 py-2 rounded-md transition-colors duration-200 flex items-center"
            >
              <i class="fas fa-truck-loading mr-2"></i> Manage Deliveries
            </a>
            <a
              href="warehouse/warehouse/WarehouseStaffMain.jsp"
              class="bg-green-600 hover:bg-green-700 text-white px-4 py-2 rounded-md transition-colors duration-200 flex items-center"
            >
              <i class="fas fa-warehouse mr-2"></i> Dashboard
            </a>
          </div>
        </div>
      </div>
      <%@ include file="common/footer.jsp" %>
    </body>
  </html></DeliveryBean
>
