<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<c:if test="${empty sessionScope.shopId}">
  <c:redirect url="/login" />
</c:if>

<c:set var="totalItems" value="${fn:length(requestScope.stocks)}" />
<c:set var="lowStockCount" value="0" />
<c:set var="mediumStockCount" value="0" />
<c:set var="highStockCount" value="0" />
<c:forEach var="s" items="${requestScope.stocks}">
  <c:if test="${s.level == 'Low'}"><c:set var="lowStockCount" value="${lowStockCount + 1}" /></c:if>
  <c:if test="${s.level == 'Medium'}"><c:set var="mediumStockCount" value="${mediumStockCount + 1}" /></c:if>
  <c:if test="${s.level == 'High'}"><c:set var="highStockCount" value="${highStockCount + 1}" /></c:if>
</c:forEach>

<!DOCTYPE html>
<html>
<head>
  <title>Store Stock Manager | FreshChain</title>
  <jsp:include page="/common/header.jsp"></jsp:include>
</head>
<body class="bg-gray-50 font-sans min-h-screen flex flex-col">
<div class="flex-grow">
  <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-6">
    <div class="mb-6">
      <h1 class="text-3xl font-bold text-gray-900 flex items-center"><i class="fas fa-boxes mr-3 text-indigo-600"></i>Store Stock Manager</h1>
      <p class="text-gray-500 mt-1">Managing inventory for shop <span class="font-semibold"><c:out value="${sessionScope.shopId}"/></span></p>
    </div>

    <div class="grid grid-cols-1 md:grid-cols-4 gap-4 mb-6">
      <div class="bg-white shadow-md rounded-xl p-5"><p>Total</p><p class="text-2xl font-bold">${totalItems}</p></div>
      <div class="bg-white shadow-md rounded-xl p-5"><p>High</p><p class="text-2xl font-bold">${highStockCount}</p></div>
      <div class="bg-white shadow-md rounded-xl p-5"><p>Medium</p><p class="text-2xl font-bold">${mediumStockCount}</p></div>
      <div class="bg-white shadow-md rounded-xl p-5"><p>Low</p><p class="text-2xl font-bold">${lowStockCount}</p></div>
    </div>

    <div class="grid grid-cols-1 lg:grid-cols-3 gap-6">
      <div class="bg-white rounded-xl shadow-lg overflow-hidden">
        <div class="p-5 bg-indigo-600 text-white">
          <h2 class="text-xl font-semibold">${empty requestScope.editStock ? 'Add New Stock' : 'Update Stock Item'}</h2>
        </div>
        <div class="p-6">
          <form action="${pageContext.request.contextPath}/stock" method="post" class="space-y-5">
            <input type="hidden" name="csrfToken" value="${csrfToken}" />
            <input type="hidden" name="isEdit" value="${empty requestScope.editStock ? '' : 'true'}"/>
            <input type="text" id="stockId" name="stockId" maxlength="5" required value="${empty requestScope.editStock ? '' : requestScope.editStock.stockId}" ${empty requestScope.editStock ? '' : 'readonly'} class="w-full border rounded p-2" placeholder="Stock ID"/>
            <input type="text" id="fruitId" name="fruitId" maxlength="5" required value="${empty requestScope.editStock ? '' : requestScope.editStock.fruitId}" class="w-full border rounded p-2" placeholder="Fruit ID"/>
            <input type="number" id="quantity" name="quantity" min="0" required value="${empty requestScope.editStock ? '' : requestScope.editStock.quantity}" class="w-full border rounded p-2" placeholder="Quantity"/>
            <button type="submit" class="w-full bg-indigo-600 text-white py-2 rounded">${empty requestScope.editStock ? 'Add Stock' : 'Update Stock'}</button>
          </form>
        </div>
      </div>

      <div class="lg:col-span-2">
        <div class="bg-white rounded-xl shadow-lg overflow-hidden">
          <div class="p-5 bg-indigo-600 text-white flex justify-between"><h2 class="text-xl font-semibold">Current Inventory</h2><span>${totalItems} Items</span></div>
          <div class="overflow-x-auto">
            <c:choose>
              <c:when test="${empty requestScope.stocks}">
                <div class="p-8 text-center text-gray-500">No stock items found.</div>
              </c:when>
              <c:otherwise>
                <table class="min-w-full divide-y divide-gray-200" id="stockTable">
                  <thead class="bg-gray-50"><tr><th class="px-6 py-3 text-left">Stock ID</th><th class="px-6 py-3 text-left">Fruit ID</th><th class="px-6 py-3 text-left">Quantity</th><th class="px-6 py-3 text-left">Level</th><th class="px-6 py-3 text-left">Actions</th></tr></thead>
                  <tbody class="bg-white divide-y divide-gray-200">
                    <c:forEach var="s" items="${requestScope.stocks}">
                      <tr>
                        <td class="px-6 py-4"><c:out value="${s.stockId}"/></td>
                        <td class="px-6 py-4"><c:out value="${s.fruitId}"/></td>
                        <td class="px-6 py-4"><c:out value="${s.quantity}"/></td>
                        <td class="px-6 py-4"><span class="status-badge"><c:out value="${s.level}"/></span></td>
                        <td class="px-6 py-4">
                          <a href="${pageContext.request.contextPath}/stock?action=edit&stockId=${s.stockId}" class="text-indigo-600">Edit</a>
                          <form action="${pageContext.request.contextPath}/stock" method="post" class="inline ml-3" data-confirm-delete="Are you sure you want to delete this stock item?">
                            <input type="hidden" name="csrfToken" value="${csrfToken}" />
                            <input type="hidden" name="action" value="delete" />
                            <input type="hidden" name="stockId" value="${s.stockId}" />
                            <button type="submit" class="text-red-600">Delete</button>
                          </form>
                        </td>
                      </tr>
                    </c:forEach>
                  </tbody>
                </table>
              </c:otherwise>
            </c:choose>
          </div>
        </div>
      </div>
    </div>
  </div>
</div>
<jsp:include page="/common/footer.jsp"></jsp:include>
<script src="${pageContext.request.contextPath}/store/store-ui-hooks.js"></script>
</body>
</html>
