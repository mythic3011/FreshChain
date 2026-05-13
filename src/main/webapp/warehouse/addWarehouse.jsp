<%@ page pageEncoding="UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page import="com.freshchain.bean.CountryBean" %>
<%@ page import="com.freshchain.bean.CityBean" %>
<%@ page import="java.util.ArrayList" %>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Add New Warehouse | FreshChain</title>
    <link href="https://cdn.jsdelivr.net/npm/tailwindcss@2.2.19/dist/tailwind.min.css" rel="stylesheet">
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0-beta3/css/all.min.css" rel="stylesheet">
    <style>
        .form-container {
            box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);
            border-radius: 0.5rem;
            border: 1px solid #E5E7EB;
        }

        .form-input:focus {
            box-shadow: 0 0 0 3px rgba(79, 70, 229, 0.2);
            border-color: #4F46E5;
        }

        .form-select:focus {
            box-shadow: 0 0 0 3px rgba(79, 70, 229, 0.2);
            border-color: #4F46E5;
        }

        .submit-button {
            transition: all 0.2s ease;
        }

        .submit-button:hover {
            transform: translateY(-1px);
        }
    </style>
</head>
<body class="bg-gray-50 font-sans">
<%@ include file="/common/header.jsp" %>
<div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
    <div class="mb-6">
        <h1 class="text-3xl font-bold text-gray-900 flex items-center">
            <i class="fas fa-warehouse mr-3 text-indigo-600"></i> Add New Warehouse
        </h1>
        <p class="text-sm text-gray-500 mt-1">Create a new warehouse in the FreshChain supply chain system</p>
    </div>

    <div class="form-container bg-white p-6">
        <form action="${pageContext.request.contextPath}/warehouse" method="post" class="space-y-6">
              <input type="hidden" name="csrfToken" value="${csrfToken}" />
            <input type="hidden" name="action" value="create">

            <div class="grid grid-cols-1 gap-6 md:grid-cols-2">
                <div>
                    <label for="warehouseName" class="block text-sm font-medium text-gray-700 mb-1">Warehouse
                        Name</label>
                    <input type="text" id="warehouseName" name="warehouseName" required
                           class="form-input w-full px-4 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-0"
                           placeholder="Enter warehouse name">
                </div>

                <div>
                    <label for="countryId" class="block text-sm font-medium text-gray-700 mb-1">Country</label>
                    <select id="countryId" name="countryId" required
                            class="form-select w-full px-4 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-0"
                            onchange="this.form.action='${pageContext.request.contextPath}/warehouse?action=add'; this.form.method='get'; this.form.submit();">
                        <option value="">Select a Country</option>
                        <c:forEach var="country" items="${countries}">
                            <option value="${country.countryId}" ${param.countryId == country.countryId ? 'selected' : ''}>
                                <c:out value="${country.countryName} (${country.countryId})"/>
                            </option>
                        </c:forEach>
                    </select>
                </div>

                <c:if test="${not empty param.countryId}">
                    <div>
                        <label for="cityId" class="block text-sm font-medium text-gray-700 mb-1">City</label>
                        <select id="cityId" name="cityId" required
                                class="form-select w-full px-4 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-0">
                            <option value="">Select a City</option>
                            <c:forEach var="city" items="${cities}">
                                <option value="${city.cityId}" ${param.cityId == city.cityId ? 'selected' : ''}>
                                    <c:out value="${city.cityName} (${city.cityId})"/>
                                </option>
                            </c:forEach>
                        </select>
                    </div>

                    <div>
                        <label for="isCentral" class="block text-sm font-medium text-gray-700 mb-1">Warehouse
                            Type</label>
                        <select id="isCentral" name="isCentral" required
                                class="form-select w-full px-4 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-0">
                            <option value="">Select Type</option>
                            <option value="true">Central (Country-wide Management)</option>
                            <option value="false">Local (City-specific)</option>
                        </select>
                    </div>
                </c:if>
            </div>

            <c:if test="${not empty error}">
                <div class="bg-red-50 border-l-4 border-red-400 p-4 text-red-700">
                        ${error}
                </div>
            </c:if>

            <div class="flex justify-end space-x-3 pt-4 border-t border-gray-200">
                <a href="${pageContext.request.contextPath}/warehouse"
                   class="flex items-center bg-gray-200 text-gray-700 font-medium py-2 px-4 rounded-lg hover:bg-gray-300 transition-all duration-200">
                    <i class="fas fa-times mr-2"></i> Cancel
                </a>
                <c:if test="${not empty param.countryId}">
                    <button type="submit"
                            class="submit-button flex items-center bg-indigo-600 text-white font-medium py-2 px-4 rounded-lg shadow-md hover:bg-indigo-700">
                        <i class="fas fa-save mr-2"></i> Save Warehouse
                    </button>
                </c:if>
            </div>
        </form>
    </div>
</div>

<%@ include file="/common/footer.jsp" %>
</body>
</html>
