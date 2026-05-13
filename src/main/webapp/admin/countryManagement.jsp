<%@ page pageEncoding="UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page import="com.freshchain.bean.CountryBean" %>
<%@ page import="java.util.ArrayList" %>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Country Management | FreshChain</title>
    <link href="https://cdn.jsdelivr.net/npm/tailwindcss@2.2.19/dist/tailwind.min.css" rel="stylesheet">
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0-beta3/css/all.min.css" rel="stylesheet">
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
            padding: 0.125rem 0.625rem;
            border-radius: 9999px;
            font-size: 0.75rem;
            font-weight: 500;
            text-transform: uppercase;
            letter-spacing: 0.025em;
        }

        .badge-green {
            background-color: #ECFDF5;
            color: #065F46;
            border: 1px solid #A7F3D0;
        }

        .search-input:focus {
            box-shadow: 0 0 0 3px rgba(79, 70, 229, 0.2);
        }
    </style>
</head>
<body class="bg-gray-50 font-sans">
<%@ include file="/common/header.jsp" %>
<div class="max-w-9xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
    <div class="flex justify-between items-center mb-6">
        <div class="py-4">
            <h1 class="text-3xl font-bold text-gray-900 flex items-center">
                <i class="fas fa-globe mr-3 text-indigo-600"></i> Country Management
            </h1>
            <p class="text-sm text-gray-500 mt-1">Manage countries in the FreshChain supply chain system</p>
        </div>
        <div class="flex space-x-3">
            <a href="${pageContext.request.contextPath}/country?action=add"
               class="flex items-center bg-blue-600 hover:bg-blue-700 text-white font-medium py-2 px-4 rounded-lg shadow-md transition-all duration-200">
                <i class="fas fa-plus mr-2"></i> Add New Country
            </a>
            <form action="${pageContext.request.contextPath}/country" method="get" class="inline">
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

    <div class="mb-6 flex flex-wrap gap-4 items-center justify-between">
        <div class="relative">
            <form action="${pageContext.request.contextPath}/country" method="get" class="flex">
                <input type="text" name="search" placeholder="Search countries..." value="${param.search}"
                       class="search-input pr-10 pl-4 py-2 border border-gray-300 rounded-l-md focus:outline-none focus:border-indigo-500 focus:ring-0">
                <button type="submit"
                        class="bg-indigo-600 text-white px-4 py-2 rounded-r-md hover:bg-indigo-700 transition-colors duration-200">
                    <i class="fas fa-search"></i>
                </button>
            </form>
        </div>

        <div class="bg-white rounded-lg shadow-sm p-3 flex items-center space-x-2">
            <div class="w-10 h-10 rounded-full bg-indigo-100 flex items-center justify-center">
                <i class="fas fa-globe text-indigo-600"></i>
            </div>
            <div>
                <div class="text-xs text-gray-500">Total Countries</div>
                <div class="text-xl font-bold">${countries.size()}</div>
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
                            <i class="fas fa-flag mr-2"></i> Country Name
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
                <c:forEach var="country" items="${countries}">
                    <tr class="table-row transition-colors duration-150">
                        <td class="px-6 py-4 whitespace-nowrap">
                            <span class="badge badge-green">
                                <c:out value="${country.countryId}"/>
                            </span>
                        </td>
                        <td class="px-6 py-4 whitespace-nowrap text-sm font-medium text-indigo-700">
                            <div class="flex items-center">
                                <i class="fas fa-flag-checkered mr-2 text-gray-400"></i>
                                <c:out value="${country.countryName}"/>
                            </div>
                        </td>
                        <td class="px-6 py-4 whitespace-nowrap text-sm font-medium">
                            <div class="flex space-x-3">
                                <a href="${pageContext.request.contextPath}/country?action=edit&id=${country.countryId}"
                                   class="action-button flex items-center bg-indigo-500 text-white hover:bg-indigo-600 px-3 py-1.5 rounded-md shadow-sm">
                                    <i class="fas fa-edit mr-1.5"></i> Edit
                                </a>
                                <form action="${pageContext.request.contextPath}/country" method="post"
                                      class="inline-block">
              <input type="hidden" name="csrfToken" value="${csrfToken}" />
                                    <input type="hidden" name="action" value="delete">
                                    <input type="hidden" name="id" value="${country.countryId}">
                                    <button type="submit"
                                            class="action-button flex items-center bg-red-500 text-white hover:bg-red-600 px-3 py-1.5 rounded-md shadow-sm"
                                            data-confirm="Are you sure you want to delete this country?">
                                        <i class="fas fa-trash-alt mr-1.5"></i> Delete
                                    </button>
                                </form>
                                <a href="${pageContext.request.contextPath}/city?countryId=${country.countryId}"
                                   class="action-button flex items-center bg-green-500 text-white hover:bg-green-600 px-3 py-1.5 rounded-md shadow-sm">
                                    <i class="fas fa-city mr-1.5"></i> View Cities
                                </a>
                            </div>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
        <div class="bg-gray-50 px-6 py-4 border-t border-gray-200">
            <div class="text-sm text-gray-500">
                Showing <span class="font-medium text-gray-700">${countries.size()}</span> countries in total
            </div>
        </div>
    </div>
</div>

<%@ include file="/common/footer.jsp" %>
<script src="${pageContext.request.contextPath}/admin/admin-ui-hooks.js"></script>
</body>
</html>
