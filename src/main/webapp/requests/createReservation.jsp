<%@ page language="java" contentType="text/html; charset=UTF-8" %>
<%@ page session="true" %>
<% String shopId = (String)
        session.getAttribute("shopId");
    if (shopId == null) {
        response.sendRedirect(request.getContextPath() + "/auth/login.jsp");
        return;
    } %>
<!DOCTYPE html>
<html>
<head>
    <title>Create Reservation</title>
    <jsp:include page="/common/header.jsp"></jsp:include>
</head>
<body class="bg-gray-100 font-sans min-h-screen flex flex-col">
<div class="container mx-auto px-4 py-8 flex-grow">
    <h2 class="text-2xl font-bold mb-6 text-center">Create Reservation</h2>

    <form
            action="<%= request.getContextPath() %>/reserve"
            method="post"
            class="bg-white p-6 rounded-lg shadow-md max-w-md mx-auto mb-6"
    >
        <input type="hidden" name="csrfToken" value="${csrfToken}" />
        <input type="hidden" name="action" value="add"/>
        <div class="mb-4">
            <label for="reservationId" class="block text-gray-700 mb-1"
            >Reservation ID:</label
            >
            <input
                    type="text"
                    name="reservationId"
                    required
                    maxlength="5"
                    class="w-full px-3 py-2 border border-gray-300 rounded focus:outline-none focus:ring-2 focus:ring-blue-500"
            />
        </div>
        <div class="mb-4">
            <label for="fruitId" class="block text-gray-700 mb-1"
            >Fruit ID:</label
            >
            <input
                    type="text"
                    name="fruitId"
                    required
                    maxlength="5"
                    class="w-full px-3 py-2 border border-gray-300 rounded focus:outline-none focus:ring-2 focus:ring-blue-500"
            />
        </div>
        <div class="mb-4">
            <label for="quantity" class="block text-gray-700 mb-1"
            >Quantity:</label
            >
            <input
                    type="number"
                    name="quantity"
                    required
                    min="1"
                    class="w-full px-3 py-2 border border-gray-300 rounded focus:outline-none focus:ring-2 focus:ring-blue-500"
            />
        </div>
        <div class="mb-4">
            <label for="reserveDate" class="block text-gray-700 mb-1"
            >Reserve Date:</label
            >
            <input
                    type="date"
                    name="reserveDate"
                    required
                    class="w-full px-3 py-2 border border-gray-300 rounded focus:outline-none focus:ring-2 focus:ring-blue-500"
            />
        </div>
        <div class="mb-4">
            <label for="status" class="block text-gray-700 mb-1">Status:</label>
            <select
                    name="status"
                    class="w-full px-3 py-2 border border-gray-300 rounded focus:outline-none focus:ring-2 focus:ring-blue-500"
            >
                <option value="Pending">Pending</option>
                <option value="Confirmed">Confirmed</option>
                <option value="Cancelled">Cancelled</option>
            </select>
        </div>
        <input
                type="submit"
                value="Create Reservation"
                class="w-full px-4 py-2 bg-green-600 text-white rounded hover:bg-green-700 cursor-pointer"
        />
    </form>

    <div class="text-green-600 text-center mb-6">
        <%= request.getAttribute("message") != null ?
                request.getAttribute("message") : "" %>
    </div>

    <div class="flex justify-center space-x-4">
        <a
                href="<%= request.getContextPath() %>/reserve"
                class="px-4 py-2 bg-blue-600 text-white rounded hover:bg-blue-700"
        >📄 View My Reservations</a
        >
        <a
                href="<%= request.getContextPath() %>/store/StoreStaffMain.jsp"
                class="px-4 py-2 bg-gray-600 text-white rounded hover:bg-gray-700"
        >⬅ Back to Dashboard</a
        >
        <a
                href="<%= request.getContextPath() %>/fruitLocation"
                class="px-4 py-2 bg-cyan-600 text-white rounded hover:bg-cyan-700"
        >🍉 View Fruit Locations</a
        >
    </div>
</div>

<jsp:include page="/common/footer.jsp"></jsp:include>
</body>
</html>
