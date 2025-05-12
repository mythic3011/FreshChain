<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="ict.bean.FruitBean" %>
<%@ page import="java.util.ArrayList" %>
<%
    ict.bean.FruitBean editFruit = (ict.bean.FruitBean) request.getAttribute("editFruit");
    if (editFruit == null) {
        editFruit = new ict.bean.FruitBean();
    }
%>
<html>
<head>
    <title>Manage Fruits</title>
    <jsp:include page="common/header.jsp"></jsp:include>
</head>
<body class="bg-gray-100 font-sans min-h-screen flex flex-col">
<div class="container mx-auto px-4 py-8 flex-grow">
    <h2 class="text-2xl font-bold mb-6 text-center">Fruit Management</h2>

    <form action="adminFruit" method="post" class="flex flex-col w-80 mx-auto mb-8 bg-white p-6 rounded-lg shadow-md">
        <label class="block text-gray-700 mb-1">Fruit ID:</label>
        <input type="text" name="fruitId"
               value="<%= editFruit.getFruitId() %>" <%= (editFruit.getFruitId() != null && !editFruit.getFruitId().isEmpty()) ? "readonly" : "" %>
               required
               class="w-full px-3 py-2 mb-3 border border-gray-300 rounded focus:outline-none focus:ring-2 focus:ring-blue-500"/>

        <label class="block text-gray-700 mb-1">Fruit Name:</label>
        <input type="text" name="fruitName" value="<%= editFruit.getFruitName() %>" required
               class="w-full px-3 py-2 mb-3 border border-gray-300 rounded focus:outline-none focus:ring-2 focus:ring-blue-500"/>

        <label class="block text-gray-700 mb-1">Source Country ID:</label>
        <input type="text" name="sourceCountryId" value="<%= editFruit.getSourceCityId() %>" required
               class="w-full px-3 py-2 mb-3 border border-gray-300 rounded focus:outline-none focus:ring-2 focus:ring-blue-500"/>

        <% if (editFruit.getFruitId() != null && !editFruit.getFruitId().isEmpty()) { %>
        <input type="hidden" name="isEdit" value="true"/>
        <% } %>
        <input type="submit"
               value="<%= (editFruit.getFruitId() != null && !editFruit.getFruitId().isEmpty()) ? "Update" : "Add" %> Fruit"
               class="mt-3 px-4 py-2 bg-green-600 text-white rounded hover:bg-green-700 cursor-pointer"/>
    </form>

    <div class="bg-white p-4 rounded-lg shadow-md overflow-x-auto w-4/5 mx-auto">
        <table class="min-w-full">
            <thead>
            <tr class="bg-blue-600 text-white">
                <th class="px-4 py-2 text-center">ID</th>
                <th class="px-4 py-2 text-center">Name</th>
                <th class="px-4 py-2 text-center">Source City</th>
                <th class="px-4 py-2 text-center">Actions</th>
            </tr>
            </thead>
            <tbody>
            <%
                ArrayList<FruitBean> fruits = (ArrayList<FruitBean>) request.getAttribute("fruits");
                if (fruits != null) {
                    for (FruitBean fruit : fruits) {
            %>
            <tr class="border-b">
                <td class="px-4 py-2 text-center"><%= fruit.getFruitId() %>
                </td>
                <td class="px-4 py-2 text-center"><%= fruit.getFruitName() %>
                </td>
                <td class="px-4 py-2 text-center"><%= fruit.getSourceCityId() %>
                </td>
                <td class="px-4 py-2 text-center">
                    <a href="adminFruit?action=edit&id=<%= fruit.getFruitId() %>"
                       class="text-blue-600 hover:underline mr-2">Edit</a>
                    <a href="adminFruit?action=delete&id=<%= fruit.getFruitId() %>"
                       onclick="return confirm('Delete this fruit?');" class="text-red-600 hover:underline">Delete</a>
                </td>
            </tr>
            <% }
            } %>
            </tbody>
        </table>
    </div>
</div>
<jsp:include page="common/footer.jsp"></jsp:include>
</body>
</html>
