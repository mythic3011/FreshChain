<%@ page pageEncoding="UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>User List | FreshChain</title>
    <link href="https://cdn.jsdelivr.net/npm/tailwindcss@2.2.19/dist/tailwind.min.css" rel="stylesheet">
</head>
<body class="bg-gray-100 font-sans">
<%@ include file="common/header.jsp" %>
<div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-6">
    <h1 class="text-3xl font-bold text-gray-900 mb-6">User Management</h1>
    <div class="mb-4 flex space-x-2">
        <a href="${pageContext.request.contextPath}/user?action=add"
           class="bg-blue-600 hover:bg-blue-700 text-white font-bold py-2 px-4 rounded">Create New User</a>
        <form action="${pageContext.request.contextPath}/user" method="get" class="inline">
            <button type="submit" class="bg-green-600 hover:bg-green-700 text-white font-bold py-2 px-4 rounded">Reload List</button>
        </form>
    </div>
    <div class="bg-white shadow overflow-hidden sm:rounded-md">
        <table class="min-w-full divide-y divide-gray-200">
            <thead class="bg-gray-50">
            <tr>
                <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    ID
                </th>
                <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Username
                </th>
                <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Role
                </th>
                <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Store ID
                </th>
                <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Shop Name
                </th>
                <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Warehouse ID
                </th>
                <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Warehouse
                </th>
                <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Country
                </th>
                <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    City
                </th>
                <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Actions
                </th>
            </tr>
            </thead>
            <tbody class="bg-white divide-y divide-gray-200">
            <c:forEach var="u" items="${userList}">
                <tr>
                    <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500"><c:out value="${u.uid}"/></td>
                    <td class="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900"><c:out
                            value="${u.username}"/></td>
                    <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500"><c:out value="${u.role}"/></td>
                    <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500"><c:out value="${u.store_id}"/></td>
                    <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500"><c:out value="${u.shopName != null ? u.shopName : 'N/A'}"/></td>
                    <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500"><c:out value="${u.warehouse_id}"/></td>
                    <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500"><c:out value="${u.warehouseName != null ? u.warehouseName : 'N/A'}"/></td>
                    <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500"><c:out value="${u.countryName != null ? u.countryName : 'N/A'}"/></td>
                    <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500"><c:out value="${u.cityName != null ? u.cityName : 'N/A'}"/></td>
                    <td class="px-6 py-4 whitespace-nowrap text-sm font-medium">
                        <a href="${pageContext.request.contextPath}/user?action=edit&username=${u.username}"
                           class="text-indigo-600 hover:text-indigo-900 mr-2">Edit</a>
                        <form action="${pageContext.request.contextPath}/user" method="post" class="inline">
                            <input type="hidden" name="action" value="delete">
                            <input type="hidden" name="id" value="${u.uid}">
                            <button type="submit" class="text-red-600 hover:text-red-900"
                                    onclick="return confirm('Are you sure you want to delete this user?')">Delete
                            </button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</div>
<%@ include file="common/footer.jsp" %>
</body>
</html>
