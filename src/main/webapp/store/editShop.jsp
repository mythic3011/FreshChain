<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Edit Shop | FreshChain</title>
    <jsp:include page="/common/header.jsp"></jsp:include>
    <style>
        .form-container {
            background: linear-gradient(to bottom, #ffffff, #f9fafb);
            border-radius: 0.5rem;
            box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);
            border: 1px solid #e5e7eb;
        }
        .form-header {
            background: linear-gradient(to right, #4F46E5, #6366F1);
            color: white;
            border-top-left-radius: 0.5rem;
            border-top-right-radius: 0.5rem;
        }
    </style>
</head>
<body class="bg-gray-50 font-sans min-h-screen flex flex-col">
<div class="container mx-auto px-4 py-6 flex-grow">
    <c:if test="${empty sessionScope.user or sessionScope.user.role != 'Admin'}">
        <c:redirect url="/login" />
    </c:if>

    <div class="mb-6">
        <a href="${pageContext.request.contextPath}/shop" class="text-indigo-600 hover:text-indigo-800">
            <i class="fas fa-arrow-left mr-2"></i> Back to Shop Management
        </a>
    </div>

    <div class="form-container max-w-2xl mx-auto">
        <div class="form-header p-4">
            <h1 class="text-xl font-bold flex items-center"><i class="fas fa-edit mr-2"></i> Edit Shop</h1>
        </div>

        <div class="p-6">
            <c:if test="${not empty requestScope.error}">
                <div class="bg-red-100 border border-red-400 text-red-700 px-4 py-3 rounded relative mb-6" role="alert">
                    <strong class="font-bold">Error!</strong>
                    <span class="block sm:inline"><c:out value="${requestScope.error}" /></span>
                </div>
            </c:if>

            <c:choose>
                <c:when test="${not empty requestScope.editShop}">
                    <form action="${pageContext.request.contextPath}/shop" method="post">
                        <input type="hidden" name="csrfToken" value="${csrfToken}" />
                        <input type="hidden" name="action" value="update">
                        <input type="hidden" name="shopId" value="${requestScope.editShop.shopId}">

                        <div class="mb-6">
                            <label class="block text-gray-700 text-sm font-bold mb-2">Shop ID</label>
                            <p class="px-3 py-2 border border-gray-300 bg-gray-100 rounded-md text-gray-600">
                                <c:out value="${requestScope.editShop.shopId}" />
                            </p>
                        </div>

                        <div class="mb-6">
                            <label for="shopName" class="block text-gray-700 text-sm font-bold mb-2">Shop Name <span class="text-red-500">*</span></label>
                            <input type="text" name="shopName" id="shopName" value="${requestScope.editShop.shopName}"
                                   class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-indigo-500 focus:border-transparent"
                                   required>
                        </div>

                        <div class="mb-6">
                            <label for="countryId" class="block text-gray-700 text-sm font-bold mb-2">Country <span class="text-red-500">*</span></label>
                            <select name="countryId" id="countryId"
                                    class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-indigo-500 focus:border-transparent"
                                    required onchange="document.getElementById('changeCountryForm').submit();">
                                <option value="">Select Country</option>
                                <c:forEach var="country" items="${requestScope.countries}">
                                    <option value="${country.countryId}" ${requestScope.selectedCountryId == country.countryId ? 'selected' : ''}>
                                        <c:out value="${country.countryName}" />
                                    </option>
                                </c:forEach>
                            </select>
                        </div>

                        <div class="mb-6">
                            <label for="cityId" class="block text-gray-700 text-sm font-bold mb-2">City <span class="text-red-500">*</span></label>
                            <select name="cityId" id="cityId"
                                    class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-indigo-500 focus:border-transparent"
                                    required>
                                <option value="">Select City</option>
                                <c:forEach var="city" items="${requestScope.cities}">
                                    <c:if test="${city.countryId == requestScope.selectedCountryId}">
                                        <option value="${city.cityId}" ${requestScope.editShop.cityId == city.cityId ? 'selected' : ''}>
                                            <c:out value="${city.cityName}" />
                                        </option>
                                    </c:if>
                                </c:forEach>
                            </select>
                        </div>

                        <div class="flex justify-end">
                            <button type="button" onclick="location.href='${pageContext.request.contextPath}/shop'" class="bg-gray-500 hover:bg-gray-600 text-white font-medium py-2 px-4 rounded-lg mr-2">Cancel</button>
                            <button type="submit" class="bg-indigo-600 hover:bg-indigo-700 text-white font-medium py-2 px-4 rounded-lg">
                                <i class="fas fa-save mr-2"></i> Update Shop
                            </button>
                        </div>
                    </form>

                    <form id="changeCountryForm" action="${pageContext.request.contextPath}/shop" method="get" style="display:none;">
                        <input type="hidden" name="action" value="edit">
                        <input type="hidden" name="id" value="${requestScope.editShop.shopId}">
                        <input type="hidden" name="countryId" id="hiddenCountryId">
                    </form>
                    <script>
                        const countryEl = document.getElementById('countryId');
                        const hiddenCountryEl = document.getElementById('hiddenCountryId');
                        countryEl.addEventListener('change', function () {
                            hiddenCountryEl.value = countryEl.value;
                        });
                    </script>
                </c:when>
                <c:otherwise>
                    <div class="bg-yellow-100 border border-yellow-400 text-yellow-700 px-4 py-3 rounded relative mb-6" role="alert">
                        <strong class="font-bold">Warning!</strong>
                        <span class="block sm:inline">Shop not found.</span>
                    </div>
                    <div class="flex justify-center">
                        <button type="button" onclick="location.href='${pageContext.request.contextPath}/shop'" class="bg-blue-600 hover:bg-blue-700 text-white font-medium py-2 px-4 rounded-lg">
                            <i class="fas fa-arrow-left mr-2"></i> Return to Shop Management
                        </button>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</div>

<jsp:include page="/common/footer.jsp"></jsp:include>
</body>
</html>
