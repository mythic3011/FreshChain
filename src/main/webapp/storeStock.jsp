<%-- Document : stockStore Created on : Apr 24, 2025, 10:02:49 PM Author : denys
--%> <%@ page contentType="text/html;charset=UTF-8" language="java" %> <%@ page
import="ict.bean.StockBean" %> <%@ page import="java.util.ArrayList" %> <%
String shopId = (String) session.getAttribute("shopId"); if (shopId == null) {
response.sendRedirect("login.jsp"); return; } ArrayList<StockBean>
  stocks = (ArrayList<StockBean
    >) request.getAttribute("stocks"); StockBean editStock = (StockBean)
    request.getAttribute("editStock"); %>
    <!DOCTYPE html>
    <html>
      <head>
        <title>Store Stock Management</title>
        <jsp:include page="common/header.jsp"></jsp:include>
      </head>
      <body class="bg-gray-100 font-sans min-h-screen flex flex-col">
        <div class="container mx-auto px-4 py-8 flex-grow">
          <div class="flex justify-between items-center mb-6">
            <h2 class="text-2xl font-bold text-gray-800">
              Store Stock Management - Shop ID: <%= shopId %>
            </h2>
            <button
              class="px-4 py-2 bg-cyan-600 text-white rounded hover:bg-cyan-700 font-bold"
              onclick="location.reload();"
            >
              🔄 Refresh
            </button>
          </div>

          <form
            action="stock"
            method="post"
            class="bg-white p-6 rounded-lg shadow-md max-w-md mx-auto mb-8"
          >
            <input type="hidden" name="isEdit" value="<%= (editStock != null) ?
            "true" : "" %>"/>
            <div class="mb-4">
              <label class="block text-gray-700 mb-1">Stock ID:</label>
              <input type="text" name="stockId" maxlength="5" required
              value="<%= (editStock != null) ? editStock.getStockId() : "" %>"
              <%= (editStock != null) ? "readonly" : "" %> class="w-full px-3
              py-2 border border-gray-300 rounded focus:outline-none
              focus:ring-2 focus:ring-blue-500"/>
            </div>
            <div class="mb-4">
              <label class="block text-gray-700 mb-1">Fruit ID:</label>
              <input type="text" name="fruitId" maxlength="5" required
              value="<%= (editStock != null) ? editStock.getFruitId() : "" %>"
              class="w-full px-3 py-2 border border-gray-300 rounded
              focus:outline-none focus:ring-2 focus:ring-blue-500"/>
            </div>
            <div class="mb-4">
              <label class="block text-gray-700 mb-1">Quantity:</label>
              <input type="number" name="quantity" min="0" required value="<%=
              (editStock != null) ? editStock.getQuantity() : "" %>"
              class="w-full px-3 py-2 border border-gray-300 rounded
              focus:outline-none focus:ring-2 focus:ring-blue-500"/>
            </div>
            <input type="submit" value="<%= (editStock != null) ? "Update Stock" : "Add Stock" %>" class="w-full px-4 py-2 bg-green-600 text-white
            rounded hover:bg-green-700 cursor-pointer font-bold"/>
          </form>

          <h3 class="text-xl font-semibold mb-4 text-gray-800 text-center">
            Your Stock
          </h3>
          <% if (stocks == null || stocks.isEmpty()) { %>
          <p class="text-gray-600 text-center">No stock found.</p>
          <% } else { %>
          <div class="bg-white p-4 rounded-lg shadow-md overflow-x-auto mb-8">
            <table class="min-w-full">
              <thead>
                <tr class="bg-blue-600 text-white">
                  <th class="px-4 py-2 text-center">Stock ID</th>
                  <th class="px-4 py-2 text-center">Fruit ID</th>
                  <th class="px-4 py-2 text-center">Quantity</th>
                  <th class="px-4 py-2 text-center">Level</th>
                  <th class="px-4 py-2 text-center">Actions</th>
                </tr>
              </thead>
              <tbody>
                <% for (StockBean s : stocks) { %>
                <tr class="border-b odd:bg-white even:bg-gray-50">
                  <td class="px-4 py-2 text-center"><%= s.getStockId() %></td>
                  <td class="px-4 py-2 text-center"><%= s.getFruitId() %></td>
                  <td class="px-4 py-2 text-center"><%= s.getQuantity() %></td>
                  <td class="px-4 py-2 text-center"><%= s.getLevel() %></td>
                  <td class="px-4 py-2 text-center">
                    <a
                      href="stock?action=edit&stockId=<%= s.getStockId() %>"
                      class="px-3 py-1 bg-blue-600 text-white rounded hover:bg-blue-700 mr-2"
                      >Edit</a
                    >
                    <a
                      href="stock?action=delete&stockId=<%= s.getStockId() %>"
                      onclick="return confirm('Are you sure you want to delete this stock?');"
                      class="px-3 py-1 bg-red-600 text-white rounded hover:bg-red-700"
                      >Delete</a
                    >
                  </td>
                </tr>
                <% } %>
              </tbody>
            </table>
          </div>
          <% } %>

          <div class="text-center mt-6">
            <a
              href="StoreStaffMain.jsp"
              class="px-5 py-2 bg-gray-600 text-white rounded hover:bg-gray-700 font-bold"
              >⬅️ Back to Dashboard</a
            >
          </div>
        </div>

        <jsp:include page="common/footer.jsp"></jsp:include>
      </body>
    </html> </StockBean
></StockBean>
