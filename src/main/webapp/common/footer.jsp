<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<c:set var="currentUser" value="${sessionScope.user}" />
<c:set var="userRole" value="${currentUser.role}" />

</div>
<footer class="bg-gray-800 text-white py-8 mt-10">
  <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
    <div class="grid grid-cols-1 md:grid-cols-3 gap-8">
      <div>
        <h2 class="font-bold text-2xl flex items-center"><i class="fas fa-bread-slice text-yellow-400 mr-2"></i> Acer International Bakery</h2>
        <p class="text-gray-400 mt-2">AIB operates in major cities across Japan, USA, and Hong Kong.</p>
        <c:if test="${not empty userRole}">
          <div class="mt-4 bg-gray-700 bg-opacity-50 rounded-lg p-3 inline-flex items-center">
            <c:choose>
              <c:when test="${userRole == 'Admin'}"><span class="px-2 py-1 text-xs text-white rounded mr-2 bg-blue-600">Admin</span></c:when>
              <c:when test="${userRole == 'StoreStaff'}"><span class="px-2 py-1 text-xs text-white rounded mr-2 bg-green-600">Store Staff</span></c:when>
              <c:otherwise><span class="px-2 py-1 text-xs text-white rounded mr-2 bg-yellow-600">Warehouse Staff</span></c:otherwise>
            </c:choose>
            <span class="text-gray-300 text-sm">Logged in as: <c:out value="${currentUser.username}" /></span>
          </div>
        </c:if>
      </div>

      <div>
        <h3 class="font-semibold text-lg border-b border-gray-600 pb-2 mb-3">Quick Links</h3>
        <ul class="space-y-2">
          <li><a href="${pageContext.request.contextPath}/main.jsp" class="text-gray-400 hover:text-white">Home</a></li>
          <c:if test="${empty userRole}">
            <li><a href="${pageContext.request.contextPath}/auth/login.jsp" class="text-gray-400 hover:text-white">Login</a></li>
          </c:if>
          <c:if test="${userRole == 'Admin'}">
            <li><a href="${pageContext.request.contextPath}/admin/AdminMain.jsp" class="text-gray-400 hover:text-white">Admin Dashboard</a></li>
          </c:if>
          <c:if test="${userRole == 'StoreStaff'}">
            <li><a href="${pageContext.request.contextPath}/store/StoreStaffMain.jsp" class="text-gray-400 hover:text-white">Store Dashboard</a></li>
          </c:if>
          <c:if test="${userRole == 'WarehouseStaff'}">
            <li><a href="${pageContext.request.contextPath}/warehouse/WarehouseStaffMain.jsp" class="text-gray-400 hover:text-white">Warehouse Dashboard</a></li>
          </c:if>
        </ul>
      </div>

      <div>
        <h3 class="font-semibold text-lg border-b border-gray-600 pb-2 mb-3">Contact</h3>
        <ul class="space-y-2 text-gray-400">
          <li>support@aibakery.com</li>
          <li>+852 2606 6227</li>
          <li>Sha Tin, New Territories, Hong Kong</li>
        </ul>
        <c:if test="${not empty userRole}">
          <div class="mt-4">
            <form action="${pageContext.request.contextPath}/login" method="post" class="inline">
              <input type="hidden" name="csrfToken" value="${csrfToken}" />
              <input type="hidden" name="action" value="logout"/>
              <button type="submit" class="text-sm bg-red-600 hover:bg-red-700 text-white px-3 py-1 rounded">Logout</button>
            </form>
          </div>
        </c:if>
      </div>
    </div>

    <div class="border-t border-gray-700 mt-8 pt-6">
      <p class="text-gray-400">&copy; 2026 Acer International Bakery. All rights reserved.</p>
      <c:if test="${userRole == 'Admin'}">
        <div class="mt-4 text-center">
          <a href="${pageContext.request.contextPath}/common/dev_navigation.jsp" class="text-xs text-gray-600 hover:text-gray-400">Developer Navigation</a>
        </div>
      </c:if>
    </div>
  </div>
</footer>
