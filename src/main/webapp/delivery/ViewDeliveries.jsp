<%@ page import="java.util.*, com.freshchain.bean.DeliveryBean" %>
<%@ page import="com.freshchain.db.DeliveryDB" %>
<%@ page import="com.freshchain.db.StockDB" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    String dbUrl = application.getInitParameter("dbUrl");
    String dbUser = application.getInitParameter("dbUser");
    String dbPassword = application.getInitParameter("dbPassword");
    DeliveryDB deliveryDB = new DeliveryDB(dbUrl, dbUser, dbPassword);
    List<DeliveryBean> deliveries = deliveryDB.getAllDeliveries();
    StockDB stockDB = new StockDB(dbUrl, dbUser, dbPassword);
    String contextPath = request.getContextPath();
%>
<!DOCTYPE html>
<html>
  <head>
    <title>Deliveries</title>
    <%@ include file="/common/header.jsp" %>
  </head>
  <body class="bg-slate-50 font-sans min-h-screen flex flex-col">
    <div class="flex-grow">
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-6">
        <div class="mb-8">
          <div class="flex flex-col gap-4 md:flex-row md:justify-between md:items-center">
            <div>
              <p class="text-sm font-semibold uppercase tracking-wide text-indigo-600">Warehouse delivery</p>
              <h1 class="text-3xl font-bold text-gray-900 flex items-center gap-3">
                <i class="fas fa-truck text-indigo-600"></i>
                Delivery Records
              </h1>
              <p class="text-gray-500 mt-1">Track deliveries that are still moving and review the ones already completed.</p>
            </div>
            <div class="flex flex-wrap gap-3">
              <a href="<%= contextPath %>/WarehouseDelivery" class="px-4 py-2 bg-indigo-600 text-white rounded-lg hover:bg-indigo-700 shadow-sm transition-colors flex items-center gap-2">
                <i class="fas fa-sync-alt"></i>
                Refresh
              </a>
              <a href="<%= contextPath %>/warehouse/WarehouseStaffMain.jsp" class="px-4 py-2 bg-emerald-600 text-white rounded-lg hover:bg-emerald-700 shadow-sm transition-colors flex items-center gap-2">
                <i class="fas fa-warehouse"></i>
                Dashboard
              </a>
            </div>
          </div>
        </div>

        <div class="grid grid-cols-1 lg:grid-cols-2 gap-6 mb-8">
          <div class="rounded-2xl bg-white shadow-sm border border-slate-200 p-5">
            <p class="text-sm font-semibold text-amber-600 uppercase tracking-wide">In progress</p>
            <h2 class="text-xl font-bold text-slate-900 mt-1">Deliveries currently moving</h2>
            <p class="text-sm text-slate-500 mt-1">Complete these once the stock reaches its destination.</p>
          </div>
          <div class="rounded-2xl bg-white shadow-sm border border-slate-200 p-5">
            <p class="text-sm font-semibold text-emerald-600 uppercase tracking-wide">Completed</p>
            <h2 class="text-xl font-bold text-slate-900 mt-1">Finished delivery history</h2>
            <p class="text-sm text-slate-500 mt-1">Review delivered records and timestamps.</p>
          </div>
        </div>

        <div class="overflow-x-auto bg-white rounded-2xl shadow-sm border border-slate-200 mb-8">
          <table class="min-w-full">
            <thead>
              <tr class="bg-amber-500 text-white">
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
              <%
                boolean hasPending = false;
                for (DeliveryBean d : deliveries) {
                    String status = "";
                    String type = d.getType();
                    String refId = d.getReferenceId();
                    if ("Reservation".equalsIgnoreCase(type)) {
                        status = stockDB.getReservationStatus(refId);
                    } else if ("Borrow".equalsIgnoreCase(type)) {
                        status = stockDB.getBorrowStatus(refId);
                    }
                    if ("Delivering".equalsIgnoreCase(status)) {
                        hasPending = true;
              %>
              <tr class="hover:bg-amber-50 transition-colors">
                <td class="px-4 py-3 border-t"><%= d.getDeliveryId() %></td>
                <td class="px-4 py-3 border-t"><%= d.getFruitId() %></td>
                <td class="px-4 py-3 border-t"><%= d.getType() %></td>
                <td class="px-4 py-3 border-t"><%= d.getReferenceId() %></td>
                <td class="px-4 py-3 border-t"><%= d.getFromLocation() %></td>
                <td class="px-4 py-3 border-t"><%= d.getToLocation() %></td>
                <td class="px-4 py-3 border-t"><%= d.getDeliveredAt() %></td>
                <td class="px-4 py-3 border-t text-center">
                  <form method="post" action="<%= contextPath %>/Delivery">
                    <input type="hidden" name="csrfToken" value="${csrfToken}" />
                    <input type="hidden" name="action" value="finish" />
                    <input type="hidden" name="type" value="<%= d.getType() %>" />
                    <input type="hidden" name="referenceId" value="<%= d.getReferenceId() %>" />
                    <button type="submit" class="inline-flex items-center gap-2 rounded-lg bg-emerald-600 px-3 py-2 text-sm font-semibold text-white hover:bg-emerald-700">
                      <i class="fas fa-check"></i>
                      Complete
                    </button>
                  </form>
                </td>
              </tr>
              <%
                    }
                }
                if (!hasPending) {
              %>
              <tr>
                <td colspan="8" class="px-4 py-10 text-center text-slate-500">
                  No deliveries are currently in progress.
                </td>
              </tr>
              <%
                }
              %>
            </tbody>
          </table>
        </div>

        <div class="overflow-x-auto bg-white rounded-2xl shadow-sm border border-slate-200 mb-8">
          <table class="min-w-full">
            <thead>
              <tr class="bg-emerald-600 text-white">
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
              <%
                boolean hasDone = false;
                for (DeliveryBean d : deliveries) {
                    String status = "";
                    String type = d.getType();
                    String refId = d.getReferenceId();
                    if ("Reservation".equalsIgnoreCase(type)) {
                        status = stockDB.getReservationStatus(refId);
                    } else if ("Borrow".equalsIgnoreCase(type)) {
                        status = stockDB.getBorrowStatus(refId);
                    }
                    if ("Delivered".equalsIgnoreCase(status)) {
                        hasDone = true;
              %>
              <tr class="hover:bg-emerald-50 transition-colors">
                <td class="px-4 py-3 border-t"><%= d.getDeliveryId() %></td>
                <td class="px-4 py-3 border-t"><%= d.getFruitId() %></td>
                <td class="px-4 py-3 border-t"><%= d.getType() %></td>
                <td class="px-4 py-3 border-t"><%= d.getReferenceId() %></td>
                <td class="px-4 py-3 border-t"><%= d.getFromLocation() %></td>
                <td class="px-4 py-3 border-t"><%= d.getToLocation() %></td>
                <td class="px-4 py-3 border-t"><%= d.getDeliveredAt() %></td>
                <td class="px-4 py-3 border-t">
                  <span class="inline-flex items-center rounded-full bg-emerald-100 px-2.5 py-1 text-xs font-semibold text-emerald-800">
                    <%= d.getDeliveredTime() != null ? d.getDeliveredTime() : "-" %>
                  </span>
                </td>
              </tr>
              <%
                    }
                }
                if (!hasDone) {
              %>
              <tr>
                <td colspan="8" class="px-4 py-10 text-center text-slate-500">
                  No completed deliveries yet.
                </td>
              </tr>
              <%
                }
              %>
            </tbody>
          </table>
        </div>

        <div class="flex flex-wrap gap-4 mt-8">
          <a href="<%= contextPath %>/WarehouseDelivery" class="inline-flex items-center gap-2 rounded-lg bg-indigo-600 px-4 py-2 text-white hover:bg-indigo-700">
            <i class="fas fa-truck-loading"></i>
            Manage Deliveries
          </a>
          <a href="<%= contextPath %>/warehouse/WarehouseStaffMain.jsp" class="inline-flex items-center gap-2 rounded-lg bg-emerald-600 px-4 py-2 text-white hover:bg-emerald-700">
            <i class="fas fa-warehouse"></i>
            Dashboard
          </a>
        </div>
      </div>
    </div>
    <%@ include file="/common/footer.jsp" %>
  </body>
</html>
