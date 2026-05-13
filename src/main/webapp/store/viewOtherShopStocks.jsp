<%@ page language="java" contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html>
<head>
  <title>Nearby Shop Inventory | FreshChain</title>
  <jsp:include page="/common/header.jsp"></jsp:include>
</head>
<body class="bg-gray-50 font-sans min-h-screen flex flex-col">
<div class="flex-grow">
  <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
    <h1 class="text-3xl font-bold text-gray-900 flex items-center"><i class="fas fa-store-alt mr-3 text-blue-600"></i>Nearby Shop Inventory</h1>

    <c:if test="${param.borrowRequest == 'success'}">
      <div class="bg-green-100 border-l-4 border-green-500 text-green-700 p-4 mb-6 rounded">Borrow request submitted successfully.</div>
    </c:if>
    <c:if test="${param.borrowRequest == 'fail'}">
      <div class="bg-red-100 border-l-4 border-red-500 text-red-700 p-4 mb-6 rounded">Failed to submit borrow request.</div>
    </c:if>

    <div class="grid grid-cols-1 md:grid-cols-3 gap-4 mb-8">
      <div class="bg-white shadow-md rounded-xl p-5"><p>Nearby Shops</p><p class="text-2xl font-bold">${requestScope.totalShops}</p></div>
      <div class="bg-white shadow-md rounded-xl p-5"><p>Fruit Types Available</p><p class="text-2xl font-bold">${requestScope.totalFruits}</p></div>
      <div class="bg-white shadow-md rounded-xl p-5"><p>Total Stock Items</p><p class="text-2xl font-bold">${requestScope.totalItems}</p></div>
    </div>

    <c:choose>
      <c:when test="${empty requestScope.groupedByShop}">
        <div class="bg-white p-12 text-center rounded-xl shadow-md">No nearby shops found.</div>
      </c:when>
      <c:otherwise>
        <div id="shopList">
          <c:forEach var="entry" items="${requestScope.groupedByShop}">
            <div class="shop-section mb-8 bg-white rounded-xl shadow-md overflow-hidden" data-shop-id="${entry.key}">
              <div class="p-5 bg-blue-600 text-white flex justify-between items-center">
                <h2 class="text-xl font-semibold">Shop: ${entry.key}</h2>
                <span class="bg-white text-blue-600 text-xs px-3 py-1 rounded-full font-medium">${entry.value.size()} Items</span>
              </div>
              <div class="overflow-x-auto">
                <table class="min-w-full divide-y divide-gray-200">
                  <thead class="bg-gray-50">
                    <tr><th class="px-6 py-3 text-left">Fruit ID</th><th class="px-6 py-3 text-left">Quantity</th><th class="px-6 py-3 text-left">Stock Level</th><th class="px-6 py-3 text-left">Borrow</th></tr>
                  </thead>
                  <tbody class="bg-white divide-y divide-gray-200">
                    <c:forEach var="stock" items="${entry.value}">
                      <tr>
                        <td class="px-6 py-4"><c:out value="${stock.fruitId}"/></td>
                        <td class="px-6 py-4"><c:out value="${stock.quantity}"/></td>
                        <td class="px-6 py-4"><c:out value="${stock.level}"/></td>
                        <td class="px-6 py-4">
                          <form method="post" action="${pageContext.request.contextPath}/createBorrowRequest" class="flex items-center">
                            <input type="hidden" name="csrfToken" value="${csrfToken}" />
                            <input type="hidden" name="fromShopId" value="${stock.locationId}"/>
                            <input type="hidden" name="fruitId" value="${stock.fruitId}"/>
                            <input type="number" name="quantity" min="1" max="${stock.quantity}" required class="px-3 py-2 border border-gray-300 rounded-md mr-2" placeholder="Qty">
                            <button type="submit" class="px-4 py-2 bg-blue-600 text-white rounded-md hover:bg-blue-700">Borrow</button>
                          </form>
                        </td>
                      </tr>
                    </c:forEach>
                  </tbody>
                </table>
              </div>
            </div>
          </c:forEach>
        </div>
      </c:otherwise>
    </c:choose>

    <div class="flex flex-wrap gap-4 mt-8">
      <a href="${pageContext.request.contextPath}/viewAllBorrowRequests" class="bg-indigo-600 hover:bg-indigo-700 text-white px-4 py-2 rounded-lg">View Borrow Requests</a>
      <a href="${pageContext.request.contextPath}/store/StoreStaffMain.jsp" class="bg-gray-600 hover:bg-gray-700 text-white px-4 py-2 rounded-lg">Back to Dashboard</a>
    </div>
  </div>
</div>
<jsp:include page="/common/footer.jsp"></jsp:include>
<script src="${pageContext.request.contextPath}/store/store-ui-hooks.js"></script>
</body>
</html>
