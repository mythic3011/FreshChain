<%-- Document : fruitLocation Created on : Apr 25, 2025, 1:13:18 AM Author :
denys --%>
<%@ page language="java" contentType="text/html; charset=UTF-8" %>
<%@ page import="ict.bean.FruitLocationBean" %>
<%@ page
        import="java.util.ArrayList" %>
<% ArrayList<FruitLocationBean>
        fruitLocations = (ArrayList<FruitLocationBean
        >) request.getAttribute("fruitLocations"); %>
<!DOCTYPE html>
<html>
<head>
    <title>Fruit Location Viewer</title>
    <jsp:include page="common/header.jsp"></jsp:include>
</head>
<body class="bg-gray-100 font-sans min-h-screen flex flex-col">
<div class="container mx-auto px-4 py-8 flex-grow">
    <div class="flex justify-between items-center mb-6">
        <h2 class="text-2xl font-bold text-gray-800">
            🍇 Fruit Locations (City & Country)
        </h2>
        <form action="fruitLocation" method="get">
            <button
                    type="submit"
                    class="px-4 py-2 bg-cyan-600 text-white rounded hover:bg-cyan-700 font-bold"
            >
                🔄 Refresh
            </button>
        </form>
    </div>

    <div class="bg-white p-4 rounded-lg shadow-md overflow-x-auto">
        <table class="min-w-full">
            <thead>
            <tr class="bg-blue-600 text-white">
                <th class="px-4 py-2 text-center">Fruit ID</th>
                <th class="px-4 py-2 text-center">Fruit Name</th>
                <th class="px-4 py-2 text-center">Source City</th>
                <th class="px-4 py-2 text-center">Country</th>
            </tr>
            </thead>
            <tbody>
            <% if (fruitLocations != null && !fruitLocations.isEmpty()) {
                for (FruitLocationBean f : fruitLocations) { %>
            <tr class="border-b odd:bg-white even:bg-gray-50">
                <td class="px-4 py-2 text-center"><%= f.getFruitId() %>
                </td>
                <td class="px-4 py-2 text-center"><%= f.getFruitName() %>
                </td>
                <td class="px-4 py-2 text-center"><%= f.getCityName() %>
                </td>
                <td class="px-4 py-2 text-center">
                    <%= f.getCountryName() %>
                </td>
            </tr>
            <% }
            } else { %>
            <tr>
                <td colspan="4" class="px-4 py-2 text-center text-gray-600">
                    No fruit data available.
                </td>
            </tr>
            <% } %>
            </tbody>
        </table>
    </div>

    <div class="mt-6 text-center">
        <a
                href="StoreStaffMain.jsp"
                class="px-4 py-2 bg-blue-600 text-white rounded hover:bg-blue-700"
        >⬅ Back to Dashboard</a
        >
    </div>
</div>
<jsp:include page="common/footer.jsp"></jsp:include>
</body>
</html>
</FruitLocationBean></FruitLocationBean>
