<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.freshchain.bean.ReserveBean" %>
<%@ page import="java.util.ArrayList" %>
<%@ page session="true" %>
<% ArrayList<ReserveBean> reservations = (ArrayList<ReserveBean>) request.getAttribute("reservations"); %>
<!DOCTYPE html>
<html>
<head>
    <title>My Reservations</title>
    <jsp:include page="/common/header.jsp"></jsp:include>
</head>
<body class="bg-gray-50 font-sans min-h-screen flex flex-col">
<div class="container mx-auto px-4 py-8 flex-grow">
    <div class="flex flex-col items-center mb-8">
        <h2 class="text-3xl font-bold text-gray-900 flex items-center">
            <i class="fas fa-calendar-check mr-3 text-blue-600"></i> My Reservations
        </h2>
        <p class="text-gray-500 text-sm mt-2">View and manage your fruit reservations</p>
    </div>

    <% if (reservations == null || reservations.isEmpty()) { %>
    <div class="flex flex-col items-center justify-center text-gray-500 py-8 bg-white rounded-lg shadow-md mb-6">
        <i class="fas fa-calendar-times text-4xl mb-3"></i>
        <p class="text-lg font-medium">No reservations found for your shop</p>
        <p class="text-sm mt-1">Create a new reservation to get started</p>
    </div>
    <% } else { %>
    <div class="bg-white p-6 rounded-lg shadow-md overflow-x-auto mb-6">
        <div class="flex items-center mb-4">
            <i class="fas fa-list-alt text-blue-600 text-xl mr-3"></i>
            <h3 class="text-xl font-semibold text-gray-800">Reservation List</h3>
        </div>
        <table class="min-w-full">
            <thead>
            <tr class="bg-blue-600 text-white">
                <th class="px-4 py-3 text-center font-semibold">Reservation ID</th>
                <th class="px-4 py-3 text-center font-semibold">Fruit ID</th>
                <th class="px-4 py-3 text-center font-semibold">Quantity</th>
                <th class="px-4 py-3 text-center font-semibold">Reserve Date</th>
                <th class="px-4 py-3 text-center font-semibold">Status</th>
            </tr>
            </thead>
            <tbody>
            <% for (ReserveBean r : reservations) { %>
            <tr class="border-b hover:bg-gray-50 transition-colors">
                <td class="px-4 py-3 text-center"><%= r.getReservationId() %>
                </td>
                <td class="px-4 py-3 text-center"><%= r.getFruitId() %>
                </td>
                <td class="px-4 py-3 text-center"><%= r.getQuantity() %>
                </td>
                <td class="px-4 py-3 text-center"><%= r.getReserveDate() %>
                </td>
                <td class="px-4 py-3 text-center">
                    <span class="px-2 py-1 rounded-full text-xs font-medium <%= r.getStatus().equals("Pending") ? "bg-yellow-100 text-yellow-800" : r.getStatus().equals("Approved") ? "bg-green-100 text-green-800" : "bg-red-100 text-red-800" %>">
                        <%= r.getStatus() %>
                    </span>
                </td>
            </tr>
            <% } %>
            </tbody>
        </table>
    </div>
    <% } %>

    <div class="flex justify-center space-x-4 mt-6">
        <form action="${pageContext.request.contextPath}/reserve" method="get" style="display: inline">
            <button type="submit"
                    class="flex items-center px-4 py-3 bg-blue-600 hover:bg-blue-700 text-white font-medium rounded-lg shadow-md transition-all duration-200">
                <i class="fas fa-sync-alt mr-2"></i> Refresh
            </button>
        </form>
        <a href="<%= request.getContextPath() %>/requests/createReservation.jsp"
           class="flex items-center px-4 py-3 bg-green-600 hover:bg-green-700 text-white font-medium rounded-lg shadow-md transition-all duration-200">
            <i class="fas fa-plus-circle mr-2"></i> Create New Reservation
        </a>
        <a href="<%= request.getContextPath() %>/store/StoreStaffMain.jsp"
           class="flex items-center px-4 py-3 bg-gray-600 hover:bg-gray-700 text-white font-medium rounded-lg shadow-md transition-all duration-200">
            <i class="fas fa-arrow-left mr-2"></i> Back to Dashboard
        </a>
    </div>
</div>
<jsp:include page="/common/footer.jsp"></jsp:include>
</body>
</html>
