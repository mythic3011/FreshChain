<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<c:if test="${empty sessionScope.user or sessionScope.user.role != 'Admin'}">
  <c:redirect url="/login" />
</c:if>

<!DOCTYPE html>
<html>
<head>
  <meta charset="UTF-8"/>
  <title>Shop Management | FreshChain</title>
  <jsp:include page="/common/header.jsp"></jsp:include>
</head>
<body class="bg-gray-50 font-sans min-h-screen flex flex-col">
<div class="container mx-auto px-4 py-6 flex-grow">
  <div class="flex flex-col md:flex-row md:justify-between md:items-center mb-6">
    <div>
      <h1 class="text-3xl font-bold text-gray-900 flex items-center"><i class="fas fa-store mr-3 text-indigo-600"></i>Shop Management</h1>
    </div>
    <div class="flex flex-wrap gap-3 mt-4 md:mt-0">
      <a href="${pageContext.request.contextPath}/admin/AdminMain.jsp" class="flex items-center bg-gray-600 hover:bg-gray-700 text-white font-medium py-2 px-4 rounded-lg">Back to Admin</a>
      <button type="button" onclick="location.href='${pageContext.request.contextPath}/shop?action=add'" class="flex items-center bg-green-600 hover:bg-green-700 text-white font-medium py-2 px-4 rounded-lg">Add Shop</button>
      <form action="${pageContext.request.contextPath}/shop" method="get" class="inline-block"><button type="submit" class="flex items-center px-4 py-2 bg-blue-600 hover:bg-blue-700 text-white font-medium rounded-lg">Refresh Data</button></form>
    </div>
  </div>

  <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4 mb-6">
    <div class="bg-white rounded-lg p-4 shadow border-l-4 border-indigo-500">
      <p class="text-gray-500 text-sm">Total Shops</p>
      <p class="text-2xl font-bold text-gray-800">${fn:length(requestScope.shops)}</p>
    </div>
  </div>

  <div class="bg-white rounded-lg shadow p-4 mb-6">
    <form action="${pageContext.request.contextPath}/shop" method="get" class="flex flex-wrap gap-4">
      <div class="flex-grow">
        <input type="text" name="search" placeholder="Search shops by ID or name..." class="w-full border-2 border-gray-300 h-10 px-5 rounded-lg text-sm" value="${param.search}" />
      </div>
    </form>
  </div>

  <div class="bg-white rounded-lg shadow overflow-hidden">
    <div class="overflow-x-auto">
      <table class="min-w-full divide-y divide-gray-200">
        <thead class="bg-indigo-600 text-white">
          <tr>
            <th class="px-6 py-3 text-left text-xs font-medium uppercase tracking-wider">Shop ID</th>
            <th class="px-6 py-3 text-left text-xs font-medium uppercase tracking-wider">Shop Name</th>
            <th class="px-6 py-3 text-left text-xs font-medium uppercase tracking-wider">City</th>
            <th class="px-6 py-3 text-left text-xs font-medium uppercase tracking-wider">Country</th>
            <th class="px-6 py-3 text-left text-xs font-medium uppercase tracking-wider">Actions</th>
          </tr>
        </thead>
        <tbody class="bg-white divide-y divide-gray-200">
          <c:choose>
            <c:when test="${not empty requestScope.shops}">
              <c:forEach var="shop" items="${requestScope.shops}">
                <c:set var="cityId" value="${shop.cityId}" />
                <c:set var="cityName" value="${requestScope.cityMap[cityId]}" />
                <c:set var="countryId" value="${requestScope.cityCountryMap[cityId]}" />
                <c:set var="countryName" value="${requestScope.countryMap[countryId]}" />
                <tr class="hover:bg-gray-50">
                  <td class="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900"><c:out value="${shop.shopId}"/></td>
                  <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500"><c:out value="${shop.shopName}"/></td>
                  <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500"><c:out value="${empty cityName ? 'Unknown' : cityName}"/></td>
                  <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500"><c:out value="${empty countryName ? 'Unknown' : countryName}"/></td>
                  <td class="px-6 py-4 whitespace-nowrap text-sm font-medium">
                    <div class="flex space-x-2">
                      <a href="${pageContext.request.contextPath}/shop?action=edit&id=${shop.shopId}" class="text-indigo-600 hover:text-indigo-900">Edit</a>
                      <form action="${pageContext.request.contextPath}/shop" method="post" class="inline" data-confirm-delete="Are you sure you want to delete this shop?">
                        <input type="hidden" name="csrfToken" value="${csrfToken}" />
                        <input type="hidden" name="action" value="delete" />
                        <input type="hidden" name="id" value="${shop.shopId}" />
                        <button type="submit" class="text-red-600 hover:text-red-900">Delete</button>
                      </form>
                    </div>
                  </td>
                </tr>
              </c:forEach>
            </c:when>
            <c:otherwise>
              <tr><td colspan="5" class="px-6 py-4 text-center text-sm text-gray-500">No shops found.</td></tr>
            </c:otherwise>
          </c:choose>
        </tbody>
      </table>
    </div>
  </div>
</div>
<jsp:include page="/common/footer.jsp"></jsp:include>
<script src="${pageContext.request.contextPath}/store/store-ui-hooks.js"></script>
</body>
</html>
