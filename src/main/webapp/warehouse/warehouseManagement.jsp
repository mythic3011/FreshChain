<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page import="com.freshchain.bean.WarehouseBean" %>
<%@ page import="com.freshchain.bean.UserBean" %>
<%@ page import="java.util.ArrayList" %>
<%@ page import="java.util.Map" %>
<%
    UserBean currentUser = (UserBean) session.getAttribute("user");
    if (currentUser == null || !"Admin".equals(currentUser.getRole())) {
        response.sendRedirect(request.getContextPath() + "/auth/login.jsp");
        return;
    }
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Warehouse Management | FreshChain</title>
    <jsp:include page="/common/header.jsp"></jsp:include>
    <style>
        .table-container {
            box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);
            border-radius: 0.5rem;
            overflow: hidden;
        }

        .table-header {
            background: linear-gradient(to right, #4F46E5, #6366F1);
            color: white;
        }

        .table-row:hover {
            background-color: #F9FAFB;
        }

        .action-button {
            transition: all 0.2s ease;
        }

        .action-button:hover {
            transform: translateY(-1px);
        }

        .badge {
            display: inline-flex;
            align-items: center;
            padding: 0.25rem 0.75rem;
            border-radius: 9999px;
            font-size: 0.8rem;
            font-weight: 500;
            text-transform: uppercase;
            letter-spacing: 0.025em;
            min-width: fit-content;
        }

        .badge-blue {
            background-color: #EBF5FF;
            color: #1E40AF;
            border: 1px solid #BFDBFE;
        }

        .badge-green {
            background-color: #ECFDF5;
            color: #065F46;
            border: 1px solid #A7F3D0;
        }

        .search-input:focus {
            box-shadow: 0 0 0 3px rgba(79, 70, 229, 0.2);
        }

        .filter-dropdown:focus {
            box-shadow: 0 0 0 3px rgba(79, 70, 229, 0.2);
        }

        .table-container {
            box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);
            border-radius: 0.5rem;
            overflow: hidden;
        }

        .table-header {
            background: linear-gradient(to right, #4F46E5, #6366F1);
            color: white;
        }

        .card-stats {
            transition: all 0.3s ease;
        }

        .card-stats:hover {
            transform: translateY(-5px);
        }

        .search-input:focus {
            box-shadow: 0 0 0 3px rgba(79, 70, 229, 0.2);
        }
    </style>
</head>
<body class="bg-gray-50 font-sans min-h-screen flex flex-col">
<div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-10">
    <div class="flex justify-between items-center mb-8">
        <div class="py-6">
            <h1 class="text-3xl font-bold text-gray-900 flex items-center">
                <i class="fas fa-warehouse mr-3 text-indigo-600"></i> Warehouse Management
            </h1>
            <p class="text-sm text-gray-500 mt-1">Manage warehouses in the FreshChain supply chain system</p>
        </div>
        <div class="flex space-x-3">
            <a href="${pageContext.request.contextPath}/warehouse?action=add"
               class="flex items-center bg-blue-600 hover:bg-blue-700 text-white font-medium py-2 px-4 rounded-lg shadow-md transition-all duration-200">
                <i class="fas fa-plus mr-2"></i> Add New Warehouse
            </a>
            <form action="${pageContext.request.contextPath}/warehouse" method="get" class="inline">
                <button type="submit"
                        class="flex items-center bg-green-600 hover:bg-green-700 text-white font-medium py-2 px-4 rounded-lg shadow-md transition-all duration-200">
                    <i class="fas fa-sync-alt mr-2"></i> Refresh
                </button>
            </form>
            <a href="${pageContext.request.contextPath}/AdminMain.jsp"
               class="flex items-center bg-gray-600 hover:bg-gray-700 text-white font-medium py-2 px-4 rounded-lg shadow-md transition-all duration-200">
                <i class="fas fa-arrow-left mr-2"></i> Back to Admin
            </a>
        </div>
    </div>
    <div class="bg-white p-6 rounded-lg shadow-md mb-8 flex flex-wrap items-center justify-between gap-4">
        <div class="flex items-center space-x-2">
            <span class="text-gray-700 font-medium">Filter by Type:</span>
            <form action="${pageContext.request.contextPath}/warehouse" method="get" class="flex">
                <select name="isCentral"
                        class="filter-dropdown rounded-l-md border-gray-300 shadow-sm focus:border-indigo-500 focus:ring-0 py-2">
                    <option value="">All Warehouses</option>
                    <option value="true" ${param.isCentral == 'true' ? 'selected' : ''}>Central Warehouses</option>
                    <option value="false" ${param.isCentral == 'false' ? 'selected' : ''}>Local Warehouses</option>
                </select>
                <button type="submit"
                        class="bg-indigo-600 text-white px-4 py-2 rounded-r-md hover:bg-indigo-700 transition-colors duration-200">
                    <i class="fas fa-filter"></i>
                </button>
            </form>
        </div>

        <div class="relative">
            <form action="${pageContext.request.contextPath}/warehouse" method="get" class="flex">
                <input type="text" name="search" placeholder="Search warehouses..." value="${param.search}"
                       class="search-input pr-10 pl-4 py-2 border border-gray-300 rounded-l-md focus:outline-none focus:border-indigo-500 focus:ring-0">
                <input type="hidden" name="isCentral" value="${param.isCentral}">
                <button type="submit"
                        class="bg-indigo-600 text-white px-4 py-2 rounded-r-md hover:bg-indigo-700 transition-colors duration-200">
                    <i class="fas fa-search"></i>
                </button>
            </form>
        </div>
    </div>

    <div class="grid grid-cols-1 sm:grid-cols-3 gap-6 mb-8">
        <div class="bg-white rounded-lg shadow-md p-4 border-l-4 border-indigo-500">
            <div class="flex items-center">
                <div class="rounded-full bg-indigo-100 p-3 mr-4">
                    <i class="fas fa-warehouse text-indigo-600 text-xl"></i>
                </div>
                <div>
                    <div class="text-xl font-bold text-gray-800">${warehouses.size()}</div>
                    <div class="text-sm text-gray-500">Total Warehouses</div>
                </div>
            </div>
        </div>

        <div class="bg-white rounded-lg shadow-md p-4 border-l-4 border-green-500">
            <div class="flex items-center">
                <div class="rounded-full bg-green-100 p-3 mr-4">
                    <i class="fas fa-building text-green-600 text-xl"></i>
                </div>
                <div>
                    <div class="text-xl font-bold text-gray-800">
                        <c:set var="centralCount" value="0"/>
                        <c:forEach var="w" items="${warehouses}">
                            <c:if test="${w.central}">
                                <c:set var="centralCount" value="${centralCount + 1}"/>
                            </c:if>
                        </c:forEach>
                        ${centralCount}
                    </div>
                    <div class="text-sm text-gray-500">Central Warehouses</div>
                </div>
            </div>
        </div>

        <div class="bg-white rounded-lg shadow-md p-4 border-l-4 border-blue-500">
            <div class="flex items-center">
                <div class="rounded-full bg-blue-100 p-3 mr-4">
                    <i class="fas fa-store text-blue-600 text-xl"></i>
                </div>
                <div>
                    <div class="text-xl font-bold text-gray-800">
                        <c:set var="localCount" value="0"/>
                        <c:forEach var="w" items="${warehouses}">
                            <c:if test="${!w.central}">
                                <c:set var="localCount" value="${localCount + 1}"/>
                            </c:if>
                        </c:forEach>
                        ${localCount}
                    </div>
                    <div class="text-sm text-gray-500">Local Warehouses</div>
                </div>
            </div>
        </div>
    </div>

    <div class="bg-white rounded-lg shadow-lg overflow-hidden border border-gray-200">
        <div class="overflow-x-auto">
            <table class="min-w-full divide-y divide-gray-200">
                <thead class="table-header">
                <tr>
                    <th scope="col" class="px-6 py-4 text-left text-xs font-medium uppercase tracking-wider">
                        <div class="flex items-center">
                            <i class="fas fa-id-card mr-2"></i> ID
                        </div>
                    </th>
                    <th scope="col" class="px-6 py-4 text-left text-xs font-medium uppercase tracking-wider">
                        <div class="flex items-center">
                            <i class="fas fa-warehouse mr-2"></i> Warehouse Name
                        </div>
                    </th>
                    <th scope="col" class="px-6 py-4 text-left text-xs font-medium uppercase tracking-wider">
                        <div class="flex items-center">
                            <i class="fas fa-city mr-2"></i> City
                        </div>
                    </th>
                    <th scope="col" class="px-6 py-4 text-left text-xs font-medium uppercase tracking-wider">
                        <div class="flex items-center">
                            <i class="fas fa-flag mr-2"></i> Country
                        </div>
                    </th>
                    <th scope="col" class="px-6 py-4 text-left text-xs font-medium uppercase tracking-wider">
                        <div class="flex items-center">
                            <i class="fas fa-building mr-2"></i> Type
                        </div>
                    </th>
                    <th scope="col" class="px-6 py-4 text-left text-xs font-medium uppercase tracking-wider">
                        <div class="flex items-center">
                            <i class="fas fa-cogs mr-2"></i> Actions
                        </div>
                    </th>
                </tr>
                </thead>
                <tbody class="bg-white divide-y divide-gray-200">
                <c:forEach var="w" items="${warehouses}">
                    <tr class="table-row transition-colors duration-150">
                        <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-700 font-medium"><c:out
                                value="${w.warehouseId}"/></td>
                        <td class="px-6 py-4 whitespace-nowrap text-sm font-medium text-indigo-700"><c:out
                                value="${w.warehouseName}"/></td>
                        <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-600"><c:out
                                value="${cityMap[w.cityId]}"/></td>
                        <td class="px-6 py-4 text-sm text-gray-600">
                            <div class="flex items-center">
                                <span class="badge badge-blue mr-2">
                                    <c:choose>
                                        <c:when test="${not empty countryMap[w.countryId]}">
                                            ${countryMap[w.countryId]}
                                        </c:when>
                                        <c:otherwise>
                                            Unknown Country (ID: ${w.countryId})
                                        </c:otherwise>
                                    </c:choose>
                                </span>
                            </div>
                        </td>
                        <td class="px-6 py-4 text-sm text-gray-600">
                            <div class="flex items-center">
                                <span class="badge badge-green mr-2">
                                        <c:out value="${w.isCentral ? 'Central' : 'Local'}"/>
                                </span>
                            </div>
                        </td>
                        <td class="px-6 py-4 whitespace-nowrap text-sm font-medium">
                            <div class="flex space-x-3">
                                <a href="${pageContext.request.contextPath}/warehouse?action=edit&id=${w.warehouseId}"
                                   class="action-button flex items-center bg-indigo-500 text-white hover:bg-indigo-600 px-3 py-1.5 rounded-md shadow-sm">
                                    <i class="fas fa-edit mr-1.5"></i> Edit
                                </a>
                                <form action="${pageContext.request.contextPath}/warehouse" method="post"
                                      class="inline-block">
              <input type="hidden" name="csrfToken" value="${csrfToken}" />
                                    <input type="hidden" name="action" value="delete">
                                    <input type="hidden" name="id" value="${w.warehouseId}">
                                    <button type="submit"
                                            class="action-button flex items-center bg-red-500 text-white hover:bg-red-600 px-3 py-1.5 rounded-md shadow-sm"
                                            onclick="return confirm('Are you sure you want to delete this warehouse?')">
                                        <i class="fas fa-trash-alt mr-1.5"></i> Delete
                                    </button>
                                </form>
                            </div>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
        <div class="bg-gray-50 px-6 py-4 border-t border-gray-200">
            <div class="text-sm text-gray-500">
                Showing <span class="font-medium text-gray-700">${warehouses.size()}</span> warehouses in total
                <c:if test="${not empty param.isCentral}">
                    (Filtered by Type: <span
                        class="font-medium text-indigo-700">${param.isCentral == 'true' ? 'Central' : 'Local'}</span>)
                </c:if>
            </div>
        </div>
    </div>
</div>

<jsp:include page="/common/footer.jsp"></jsp:include>
</body>
</html>
