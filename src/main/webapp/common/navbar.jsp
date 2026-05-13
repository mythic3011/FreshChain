<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<c:set var="currentUser" value="${sessionScope.user}" />
<c:set var="role" value="${currentUser.role}" />
<c:set var="username" value="${currentUser.username}" />

<nav class="bg-gradient-to-r from-indigo-700 to-blue-600 text-white shadow-lg">
  <div class="container mx-auto px-4 sm:px-6 lg:px-8">
    <div class="flex justify-between h-16">
      <div class="flex items-center">
        <button id="mobileSidebarToggle" data-ui-mobile-open class="md:hidden flex items-center mr-3 text-white">
          <i class="fas fa-bars text-xl"></i>
        </button>
        <a href="${pageContext.request.contextPath}/main.jsp" class="flex-shrink-0 flex items-center">
          <i class="fas fa-leaf text-green-300 mr-2 text-2xl"></i>
          <span class="text-xl font-bold">Acer International Bakery (AIB)</span>
        </a>
        <div class="hidden md:flex items-center ml-6 text-sm"
             data-ui-breadcrumb
             data-page-name="${pageContext.request.requestURI}"
             data-context-path="${pageContext.request.contextPath}"></div>
      </div>

      <div class="flex items-center space-x-4">
        <div class="hidden sm:flex items-center mr-4">
          <span id="currentDate" class="text-xs text-indigo-200"></span>
        </div>

        <div class="relative">
          <button class="p-1 text-gray-200 hover:text-white focus:outline-none" id="notificationsBtn" data-ui-notifications-btn>
            <i class="fas fa-bell"></i>
            <span class="absolute top-0 right-0 -mt-1 -mr-1 bg-red-500 text-xs rounded-full h-4 w-4 flex items-center justify-center">3</span>
          </button>
          <div id="notificationsDropdown" data-ui-notifications-menu class="absolute right-0 mt-2 w-72 bg-white rounded-md shadow-lg py-1 z-10 hidden">
            <div class="px-4 py-2 border-b border-gray-100">
              <div class="text-sm font-semibold text-gray-700">Notifications</div>
            </div>
            <div class="max-h-64 overflow-y-auto">
              <a href="#" class="block px-4 py-2 hover:bg-gray-100 border-b border-gray-100"><div class="text-sm text-gray-700">New delivery arrived</div></a>
              <a href="#" class="block px-4 py-2 hover:bg-gray-100 border-b border-gray-100"><div class="text-sm text-gray-700">Fruit inventory running low</div></a>
              <a href="#" class="block px-4 py-2 hover:bg-gray-100"><div class="text-sm text-gray-700">New user registered</div></a>
            </div>
          </div>
        </div>

        <c:choose>
          <c:when test="${not empty currentUser}">
            <div class="relative dropdown-container" data-ui-dropdown-container>
              <button id="userDropdownBtn" data-ui-user-dropdown-btn class="flex items-center space-x-2 text-sm focus:outline-none">
                <div class="w-8 h-8 bg-gray-200 rounded-full flex items-center justify-center text-indigo-700">
                  <c:choose>
                    <c:when test="${not empty username}">${fn:toUpperCase(fn:substring(username,0,1))}</c:when>
                    <c:otherwise><i class="fas fa-user"></i></c:otherwise>
                  </c:choose>
                </div>
                <div class="hidden md:block">
                  <div class="text-sm font-medium"><c:out value="${username}" default="User" /></div>
                  <div class="text-xs text-indigo-200"><c:out value="${role}" /></div>
                </div>
                <i class="fas fa-chevron-down text-xs"></i>
              </button>

              <div id="userDropdownMenu" data-ui-user-dropdown-menu class="absolute right-0 mt-2 w-56 bg-white rounded-md shadow-lg py-1 z-10 hidden transform transition-all duration-300">
                <div class="px-4 py-3 border-b border-gray-100">
                  <div class="text-sm font-semibold text-gray-700">User Information</div>
                  <div class="text-xs text-gray-500">Logged in as <c:out value="${role}" /></div>
                </div>
                <div class="border-t border-gray-200 my-1"></div>
                <form action="${pageContext.request.contextPath}/login" method="post" class="block">
                  <input type="hidden" name="csrfToken" value="${csrfToken}" />
                  <input type="hidden" name="action" value="logout" />
                  <button type="submit" class="w-full text-left px-4 py-2 text-sm text-red-600 hover:bg-gray-100">
                    <i class="fas fa-sign-out-alt mr-2"></i> Logout
                  </button>
                </form>
              </div>
            </div>

            <c:choose>
              <c:when test="${role == 'Admin'}"><jsp:include page="/common/adminNavbar.jsp" /></c:when>
              <c:when test="${role == 'StoreStaff'}"><jsp:include page="/common/storeStaffNavbar.jsp" /></c:when>
              <c:when test="${role == 'WarehouseStaff'}"><jsp:include page="/common/warehouseStaffNavbar.jsp" /></c:when>
            </c:choose>
          </c:when>
          <c:otherwise>
            <a href="${pageContext.request.contextPath}/auth/login.jsp" class="flex items-center bg-blue-500 hover:bg-blue-600 text-white py-1 px-3 rounded shadow transition duration-150">
              <i class="fas fa-sign-in-alt mr-2"></i><span>Login</span>
            </a>
          </c:otherwise>
        </c:choose>
      </div>
    </div>
  </div>
</nav>

<div class="fixed inset-0 bg-gray-900 bg-opacity-50 z-40 hidden mobile-sidebar-overlay" data-ui-mobile-overlay></div>
<div class="fixed inset-y-0 left-0 max-w-xs w-full bg-indigo-800 overflow-y-auto z-50 transform -translate-x-full transition-transform duration-300 ease-in-out mobile-sidebar" data-ui-mobile-sidebar>
  <div class="p-6 flex flex-col h-full">
    <div class="flex items-center justify-between mb-8">
      <div class="flex items-center"><i class="fas fa-leaf text-green-300 mr-2 text-2xl"></i><span class="text-xl font-bold text-white">FreshChain</span></div>
      <button class="text-white focus:outline-none" id="closeSidebar" data-ui-mobile-close><i class="fas fa-times"></i></button>
    </div>

    <c:choose>
      <c:when test="${not empty currentUser}">
        <div class="mb-6 text-center">
          <div class="w-20 h-20 bg-white rounded-full mx-auto flex items-center justify-center text-indigo-700 text-2xl mb-2">
            <c:choose>
              <c:when test="${not empty username}">${fn:toUpperCase(fn:substring(username,0,1))}</c:when>
              <c:otherwise><i class="fas fa-user"></i></c:otherwise>
            </c:choose>
          </div>
          <div class="text-white font-medium"><c:out value="${username}" default="User"/></div>
          <div class="text-indigo-200 text-sm"><c:out value="${role}"/></div>
        </div>
      </c:when>
    </c:choose>

    <div class="py-3 border-t border-indigo-700">
      <a href="${pageContext.request.contextPath}/main.jsp" class="flex items-center py-2 px-4 text-white hover:bg-indigo-700 rounded">
        <i class="fas fa-home mr-3"></i><span>Home</span>
      </a>
      <c:if test="${empty currentUser}">
        <a href="${pageContext.request.contextPath}/auth/login.jsp" class="flex items-center py-2 px-4 text-white hover:bg-indigo-700 rounded">
          <i class="fas fa-sign-in-alt mr-3"></i><span>Login</span>
        </a>
      </c:if>
    </div>

    <div class="mt-auto text-center text-xs text-indigo-300 py-4">
      <p>Acer International Bakery Fresh Chain &copy; 2025</p>
      <p class="mt-1">Version 1.0.0</p>
    </div>
  </div>
</div>
