<%@ page import="ict.bean.BorrowRequestBean" %>
<%@ page import="java.util.List"
%>
<% List<BorrowRequestBean>
        sentRequests = (List<BorrowRequestBean
        >) request.getAttribute("sentRequests");
    List<BorrowRequestBean>
            receivedRequests = (List<BorrowRequestBean
            >) request.getAttribute("receivedRequests");
    String currentShopId =
            (String) request.getAttribute("currentShopId"); %>
<!DOCTYPE html>
<html>
<head>
    <title>Manage Borrow Requests</title>
    <jsp:include page="common/header.jsp"></jsp:include>
</head>
<body class="bg-gray-100 font-sans min-h-screen flex flex-col">
<div class="container mx-auto px-4 py-8 flex-grow">
    <div class="bg-white p-6 rounded-lg shadow-lg max-w-5xl mx-auto">
        <h1 class="text-2xl font-bold mb-6 text-center text-gray-800">
            Borrow Request Management
        </h1>

        <h2
                class="text-xl font-semibold mb-4 text-gray-700 border-b-2 border-gray-200 pb-2"
        >
            Sent Requests
        </h2>
        <div class="overflow-x-auto mb-8">
            <table class="min-w-full">
                <thead>
                <tr class="bg-blue-600 text-white">
                    <th class="px-4 py-2 text-center">Request ID</th>
                    <th class="px-4 py-2 text-center">To Shop</th>
                    <th class="px-4 py-2 text-center">Fruit ID</th>
                    <th class="px-4 py-2 text-center">Quantity</th>
                    <th class="px-4 py-2 text-center">Status</th>
                    <th class="px-4 py-2 text-center">Requested At</th>
                </tr>
                </thead>
                <tbody>
                <% if (sentRequests != null && !sentRequests.isEmpty()) {
                    for (BorrowRequestBean req : sentRequests) { %>
                <tr class="border-b odd:bg-white even:bg-gray-50">
                    <td class="px-4 py-2 text-center">
                        <%= req.getRequestId() %>
                    </td>
                    <td class="px-4 py-2 text-center">
                        <%= req.getToShopId() %>
                    </td>
                    <td class="px-4 py-2 text-center">
                        <%= req.getFruitId() %>
                    </td>
                    <td class="px-4 py-2 text-center">
                        <%= req.getQuantity() %>
                    </td>
                    <td class="px-4 py-2 text-center">
                        <%= req.getStatus() %>
                    </td>
                    <td class="px-4 py-2 text-center">
                        <%= req.getCreatedAt() %>
                    </td>
                </tr>
                <% }
                } else { %>
                <tr>
                    <td
                            colspan="6"
                            class="px-4 py-2 text-center text-gray-600"
                    >
                        No sent requests found.
                    </td>
                </tr>
                <% } %>
                </tbody>
            </table>
        </div>

        <h2
                class="text-xl font-semibold mb-4 text-gray-700 border-b-2 border-gray-200 pb-2"
        >
            Received Requests
        </h2>
        <div class="overflow-x-auto mb-8">
            <table class="min-w-full">
                <thead>
                <tr class="bg-blue-600 text-white">
                    <th class="px-4 py-2 text-center">Request ID</th>
                    <th class="px-4 py-2 text-center">From Shop</th>
                    <th class="px-4 py-2 text-center">Fruit ID</th>
                    <th class="px-4 py-2 text-center">Quantity</th>
                    <th class="px-4 py-2 text-center">Status</th>
                    <th class="px-4 py-2 text-center">Requested At</th>
                    <th class="px-4 py-2 text-center">Action</th>
                </tr>
                </thead>
                <tbody>
                <% if (receivedRequests != null &&
                        !receivedRequests.isEmpty()) {
                    for (BorrowRequestBean req
                            : receivedRequests) { %>
                <tr class="border-b odd:bg-white even:bg-gray-50">
                    <td class="px-4 py-2 text-center">
                        <%= req.getRequestId() %>
                    </td>
                    <td class="px-4 py-2 text-center">
                        <%= req.getFromShopId() %>
                    </td>
                    <td class="px-4 py-2 text-center">
                        <%= req.getFruitId() %>
                    </td>
                    <td class="px-4 py-2 text-center">
                        <%= req.getQuantity() %>
                    </td>
                    <td class="px-4 py-2 text-center">
                        <%= req.getStatus() %>
                    </td>
                    <td class="px-4 py-2 text-center">
                        <%= req.getCreatedAt() %>
                    </td>
                    <td class="px-4 py-2 text-center">
                        <% if ("Pending".equals(req.getStatus())) { %>
                        <form
                                method="post"
                                action="processBorrowRequest"
                                style="display: inline"
                        >
                            <input
                                    type="hidden"
                                    name="requestId"
                                    value="<%= req.getRequestId() %>"
                            />
                            <button
                                    type="submit"
                                    name="action"
                                    value="approve"
                                    class="px-3 py-1 bg-green-600 text-white rounded hover:bg-green-700 mr-2"
                            >
                                ✓ Approve
                            </button>
                            <button
                                    type="submit"
                                    name="action"
                                    value="reject"
                                    class="px-3 py-1 bg-red-600 text-white rounded hover:bg-red-700"
                            >
                                ✗ Reject
                            </button>
                        </form>
                        <% } else { %> N/A <% } %>
                    </td>
                </tr>
                <% }
                } else { %>
                <tr>
                    <td
                            colspan="7"
                            class="px-4 py-2 text-center text-gray-600"
                    >
                        No received requests found.
                    </td>
                </tr>
                <% } %>
                </tbody>
            </table>
        </div>

        <div class="text-center mt-6">
            <a
                    href="StoreStaffMain.jsp"
                    class="px-5 py-2 bg-blue-600 text-white rounded hover:bg-blue-700 font-bold"
            >⬅ Back to Dashboard</a
            >
        </div>
    </div>
</div>

<jsp:include page="common/footer.jsp"></jsp:include>
</body>
</html>
</BorrowRequestBean></BorrowRequestBean></BorrowRequestBean
></BorrowRequestBean>
