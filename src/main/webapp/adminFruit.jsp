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
<body class="bg-gray-50 font-sans min-h-screen flex flex-col">
<div class="container mx-auto px-4 py-10 flex-grow">
    <h2 class="text-3xl font-extrabold mb-8 text-center text-gray-800">Fruit Management</h2>
    
    <form action="adminFruit" method="get" class="mb-8 text-center">
        <input type="submit" value="Reload" class="px-6 py-2.5 bg-blue-500 text-white font-medium rounded-lg hover:bg-blue-600 transition-colors cursor-pointer shadow-sm"/>
    </form>

    <form action="adminFruit" method="post" class="flex flex-col w-full max-w-md mx-auto mb-10 bg-white p-8 rounded-xl shadow-lg">
        <label class="block text-gray-700 font-medium mb-2">Fruit ID:</label>
        <input type="text" name="fruitId"
               value="<%= editFruit.getFruitId() %>" <%= (editFruit.getFruitId() != null && !editFruit.getFruitId().isEmpty()) ? "readonly" : "" %>
               required
               class="w-full px-4 py-2.5 mb-4 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500 transition-colors"/>

        <label class="block text-gray-700 font-medium mb-2">Fruit Name:</label>
        <input type="text" name="fruitName" value="<%= editFruit.getFruitName() %>" required
               class="w-full px-4 py-2.5 mb-4 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500 transition-colors"/>

        <label class="block text-gray-700 font-medium mb-2">Source Country ID:</label>
        <input type="text" name="sourceCountryId" value="<%= editFruit.getSourceCityId() %>" required
               class="w-full px-4 py-2.5 mb-4 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500 transition-colors"/>

        <% if (editFruit.getFruitId() != null && !editFruit.getFruitId().isEmpty()) { %>
        <input type="hidden" name="isEdit" value="true"/>
        <% } %>
        <input type="submit"
               value="<%= (editFruit.getFruitId() != null && !editFruit.getFruitId().isEmpty()) ? "Update" : "Add" %> Fruit"
               class="mt-4 px-6 py-2.5 bg-green-500 text-white font-medium rounded-lg hover:bg-green-600 transition-colors cursor-pointer shadow-sm"/>
    </form>

    <div class="bg-white p-6 rounded-xl shadow-lg overflow-x-auto w-full max-w-5xl mx-auto">
        <table class="min-w-full border-separate border-spacing-y-2">
            <thead>
            <tr class="bg-blue-500 text-white">
                <th class="px-6 py-3 text-center font-semibold rounded-tl-lg rounded-bl-lg">ID</th>
                <th class="px-6 py-3 text-center font-semibold">Name</th>
                <th class="px-6 py-3 text-center font-semibold">Source City</th>
                <th class="px-6 py-3 text-center font-semibold rounded-tr-lg rounded-br-lg">Actions</th>
            </tr>
            </thead>
            <tbody>
            <%
                ArrayList<FruitBean> fruits = (ArrayList<FruitBean>) request.getAttribute("fruits");
                if (fruits != null) {
                    for (FruitBean fruit : fruits) {
            %>
            <tr class="bg-gray-50 hover:bg-gray-100 transition-colors">
                <td class="px-6 py-3 text-center"><%= fruit.getFruitId() %>
                </td>
                <td class="px-6 py-3 text-center"><%= fruit.getFruitName() %>
                </td>
                <td class="px-6 py-3 text-center"><%= fruit.getSourceCityId() %>
                </td>
                <td class="px-6 py-3 text-center">
                    <a href="adminFruit?action=edit&id=<%= fruit.getFruitId() %>"
                       class="text-blue-500 hover:text-blue-700 font-medium mr-3">Edit</a>
                    <a href="adminFruit?action=delete&id=<%= fruit.getFruitId() %>"
                       onclick="return confirm('Delete this fruit?');" class="text-red-500 hover:text-red-700 font-medium">Delete</a>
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
