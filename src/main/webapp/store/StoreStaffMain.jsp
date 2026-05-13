<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="t" uri="http://example.com/store-tags" %>

<c:if test="${empty sessionScope.user or sessionScope.user.role != 'StoreStaff'}">
  <c:redirect url="/login" />
</c:if>
<c:set var="shopId" value="${sessionScope.user.store_id}" scope="session" />

<!DOCTYPE html>
<html>
  <head>
    <title>Store Staff Dashboard</title>
    <jsp:include page="/common/header.jsp"></jsp:include>
  </head>
  <body class="bg-gray-100 font-sans min-h-screen flex flex-col">
    <div class="container mx-auto px-4 py-8 flex-grow">
      <div class="flex flex-col items-center mb-8">
        <h1 class="text-3xl font-bold text-gray-900 flex items-center">
          <i class="fas fa-store mr-3 text-blue-600"></i> Welcome, <c:out value="${sessionScope.user.username}" /> 👋
        </h1>
        <p class="text-gray-500 text-sm mt-2">
          You're logged in as store staff of
          <strong>Store #<c:out value="${sessionScope.user.store_id}" /></strong>.
        </p>
      </div>

      <div class="bg-white rounded-lg p-6 shadow-md max-w-4xl mx-auto">
        <div class="flex items-center mb-6">
          <i class="fas fa-tachometer-alt text-blue-600 text-xl mr-3"></i>
          <h2 class="text-xl font-semibold text-gray-800">Store Dashboard</h2>
        </div>
        <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          <t:storeDashboard />
        </div>
      </div>

      <div class="mt-10 flex justify-center">
        <form class="logout-form" action="${pageContext.request.contextPath}/login" method="post">
          <input type="hidden" name="csrfToken" value="${csrfToken}" />
          <input type="hidden" name="action" value="logout" />
          <button
            type="submit"
            class="flex items-center px-6 py-3 bg-red-600 hover:bg-red-700 text-white font-medium rounded-lg shadow-md transition-all duration-200"
          >
            <i class="fas fa-sign-out-alt mr-2"></i> Logout
          </button>
        </form>
      </div>
    </div>

    <jsp:include page="/common/footer.jsp"></jsp:include>
  </body>
</html>
