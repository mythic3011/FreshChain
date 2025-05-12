<%-- Document : viewReservation Created on : Apr 24, 2025, 6:56:14?PM Author :
denys --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@
        page import="ict.bean.ReserveBean" %>
<%@ page import="java.util.ArrayList" %>
<%@ page session="true" %>
<% ArrayList<ReserveBean>
        reservations = (ArrayList<ReserveBean
        >) request.getAttribute("reservations"); %>
<!DOCTYPE html>
<html>
<head>
    <title>My Reservations</title>
    <jsp:include page="common/header.jsp"></jsp:include>
</head>
<body class="bg-gray-100 font-sans min-h-screen flex flex-col">
<div class="container mx-auto px-4 py-8 flex-grow">
    <h2 class="text-2xl font-bold mb-6 text-center">My Reservations</h2>

    <% if (reservations == null || reservations.isEmpty()) { %>
    <p class="text-gray-600 text-center">
        No reservations found for your shop.
    </p>
    <% } else { %>
    <div class="bg-white p-4 rounded-lg shadow-md overflow-x-auto mb-6">
        <table class="min-w-full">
            <thead>
            <tr class="bg-blue-600 text-white">
                <th class="px-4 py-2 text-center">Reservation ID</th>
                <th class="px-4 py-2 text-center">Fruit ID</th>
                <th class="px-4 py-2 text-center">Quantity</th>
                <th class="px-4 py-2 text-center">Reserve Date</th>
                <th class="px-4 py-2 text-center">Status</th>
            </tr>
            </thead>
            <tbody>
            <% for (ReserveBean r : reservations) { %>
            <tr class="border-b">
                <td class="px-4 py-2 text-center">
                    <%= r.getReservationId() %>
                </td>
                <td class="px-4 py-2 text-center"><%= r.getFruitId() %>
                </td>
                <td class="px-4 py-2 text-center"><%= r.getQuantity() %>
                </td>
                <td class="px-4 py-2 text-center">
                    <%= r.getReserveDate() %>
                </td>
                <td class="px-4 py-2 text-center"><%= r.getStatus() %>
                </td>
            </tr>
            <% } %>
            </tbody>
        </table>
    </div>
    <% } %>

    <div class="flex justify-center space-x-4 mt-6">
        <form action="ReserveServlet" method="get" style="display: inline">
            <button
                    type="submit"
                    class="px-4 py-2 bg-blue-600 text-white rounded hover:bg-blue-700"
            >
                🔄 Refresh
            </button>
        </form>

        <a
                href="createReservation.jsp"
                class="px-4 py-2 bg-green-600 text-white rounded hover:bg-green-700"
        >➕ Create New Reservation</a
        >
        <a
                href="StoreStaffMain.jsp"
                class="px-4 py-2 bg-gray-600 text-white rounded hover:bg-gray-700"
        >⬅ Back to Dashboard</a
        >
    </div>
</div>
<jsp:include page="common/footer.jsp"></jsp:include>
</body>
</html>
</ReserveBean
></ReserveBean>
