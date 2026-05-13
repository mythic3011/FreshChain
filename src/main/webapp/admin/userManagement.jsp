<%@ page pageEncoding="UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>User List | FreshChain</title>
    <link href="https://cdn.jsdelivr.net/npm/tailwindcss@2.2.19/dist/tailwind.min.css" rel="stylesheet">
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0-beta3/css/all.min.css" rel="stylesheet">
    <style>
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
    </style>
</head>
<body class="bg-gray-50 font-sans">
<%@ include file="/common/header.jsp" %>
<div class="max-w-8xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
    <div class="flex justify-between items-center mb-6">
        <h1 class="text-3xl font-bold text-gray-900">User Management</h1>
        <div class="flex space-x-3">
            <a href="${pageContext.request.contextPath}/user?action=add"
               class="flex items-center bg-blue-600 hover:bg-blue-700 text-white font-medium py-2 px-4 rounded-lg shadow-md transition-all duration-200">
                <i class="fas fa-user-plus mr-2"></i> Create New User
            </a>
            <form action="${pageContext.request.contextPath}/user" method="get" class="inline">
                <button type="submit"
                        class="flex items-center bg-green-600 hover:bg-green-700 text-white font-medium py-2 px-4 rounded-lg shadow-md transition-all duration-200">
                    <i class="fas fa-sync-alt mr-2"></i> Refresh
                </button>
            </form>
        </div>
    </div>
    <div class="bg-white rounded-lg shadow-lg overflow-hidden border border-gray-200">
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
                                <i class="fas fa-user mr-2"></i> Username
                            </div>
                        </th>
                        <th scope="col" class="px-6 py-4 text-left text-xs font-medium uppercase tracking-wider">
                            <div class="flex items-center">
                                <i class="fas fa-user-tag mr-2"></i> Role
                            </div>
                        </th>
                        <th scope="col" class="px-6 py-4 text-left text-xs font-medium uppercase tracking-wider">
                            <div class="flex items-center">
                                <i class="fas fa-store mr-2"></i> Store ID
                            </div>
                        </th>
                        <th scope="col" class="px-6 py-4 text-left text-xs font-medium uppercase tracking-wider">
                            <div class="flex items-center">
                                <i class="fas fa-shopping-bag mr-2"></i> Shop Name
                            </div>
                        </th>
                        <th scope="col" class="px-6 py-4 text-left text-xs font-medium uppercase tracking-wider">
                            <div class="flex items-center">
                                <i class="fas fa-warehouse mr-2"></i> Warehouse ID
                            </div>
                        </th>
                        <th scope="col" class="px-6 py-4 text-left text-xs font-medium uppercase tracking-wider">
                            <div class="flex items-center">
                                <i class="fas fa-building mr-2"></i> Warehouse
                            </div>
                        </th>
                        <th scope="col" class="px-6 py-4 text-left text-xs font-medium uppercase tracking-wider">
                            <div class="flex items-center">
                                <i class="fas fa-globe mr-2"></i> Country
                            </div>
                        </th>
                        <th scope="col" class="px-6 py-4 text-left text-xs font-medium uppercase tracking-wider">
                            <div class="flex items-center">
                                <i class="fas fa-city mr-2"></i> City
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
                    <c:forEach var="u" items="${userList}">
                        <tr class="table-row transition-colors duration-150">
                            <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-700 font-medium"><c:out
                                    value="${u.uid}"/></td>
                            <td class="px-6 py-4 whitespace-nowrap text-sm font-medium text-indigo-700"><c:out
                                    value="${u.username}"/></td>
                            <td class="px-6 py-4 whitespace-nowrap">
                        <span class="px-2 inline-flex text-xs leading-5 font-semibold rounded-full 
                            ${u.role == 'admin' ? 'bg-purple-100 text-purple-800' : 
                              u.role == 'store' ? 'bg-blue-100 text-blue-800' : 
                              u.role == 'warehouse' ? 'bg-green-100 text-green-800' : 'bg-gray-100 text-gray-800'}">
                            <c:out value="${u.role}"/>
                        </span>
                            </td>
                            <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-600"><c:out
                                    value="${u.store_id}"/></td>
                            <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-600"><c:out
                                    value="${u.shopName != null ? u.shopName : '-'}"/></td>
                            <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-600"><c:out
                                    value="${u.warehouse_id}"/></td>
                            <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-600"><c:out
                                    value="${u.warehouseName != null ? u.warehouseName : '-'}"/></td>
                            <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-600"><c:out
                                    value="${u.countryName != null ? u.countryName : '-'}"/></td>
                            <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-600"><c:out
                                    value="${u.cityName != null ? u.cityName : '-'}"/></td>
                            <td class="px-6 py-4 whitespace-nowrap text-sm font-medium">
                                <div class="flex space-x-3">
                                    <a href="${pageContext.request.contextPath}/user?action=edit&username=${u.username}"
                                       class="action-button flex items-center bg-indigo-500 text-white hover:bg-indigo-600 px-3 py-1.5 rounded-md shadow-sm">
                                        <i class="fas fa-edit mr-1.5"></i> Edit
                                    </a>
                                    <form action="${pageContext.request.contextPath}/user" method="post"
                                          class="inline-block">
              <input type="hidden" name="csrfToken" value="${csrfToken}" />
                                        <input type="hidden" name="action" value="delete">
                                        <input type="hidden" name="id" value="${u.uid}">
                                        <button type="submit"
                                                class="action-button flex items-center bg-red-500 text-white hover:bg-red-600 px-3 py-1.5 rounded-md shadow-sm"
                                                data-confirm="Are you sure you want to delete this user?">
                                            <i class="fas fa-trash-alt mr-1.5"></i> Delete
                                        </button>
                                    </form>
                                </div>
                            </td>
                        </tr>
                    </c:forEach></tbody>
                </table>
            </div>
            <div class="bg-gray-50 px-6 py-4 border-t border-gray-200">
                <div class="text-sm text-gray-500">
                    Showing <span class="font-medium text-gray-700">${userList.size()}</span> users in total
                </div>
            </div>
        </div>
    </div>
    <%@ include file="/common/footer.jsp" %>
<script src="${pageContext.request.contextPath}/admin/admin-ui-hooks.js"></script>
</body>
</html>
