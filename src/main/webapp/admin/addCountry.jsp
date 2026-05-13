<%@ page pageEncoding="UTF-8" %>
<%@ taglib
        uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8"/>
    <title>Add Country | FreshChain</title>
    <link
            href="https://cdn.jsdelivr.net/npm/tailwindcss@2.2.19/dist/tailwind.min.css"
            rel="stylesheet"
    />
    <link
            href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0-beta3/css/all.min.css"
            rel="stylesheet"
    />
    <style>
        .form-container {
            box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1),
            0 2px 4px -1px rgba(0, 0, 0, 0.06);
            border-radius: 0.5rem;
            overflow: hidden;
        }
    </style>
</head>
<body class="bg-gray-50 font-sans">
<%@ include file="/common/header.jsp" %>
<div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
    <div class="flex justify-between items-center mb-6 py-4">
        <h1 class="text-3xl font-bold text-gray-900">Add New Country</h1>
        <a
                href="${pageContext.request.contextPath}/country"
                class="flex items-center bg-gray-600 hover:bg-gray-700 text-white font-medium py-2 px-4 rounded-lg shadow-md transition-all duration-200"
        >
            <i class="fas fa-arrow-left mr-2"></i> Back to Countries
        </a>
    </div>
    <div class="bg-white form-container p-6">
        <form
                action="${pageContext.request.contextPath}/country"
                method="post"
                class="space-y-4"
        >
            <input type="hidden" name="csrfToken" value="${csrfToken}" />
            <input type="hidden" name="action" value="create"/>
            <div>
                <label
                        for="countryName"
                        class="block text-sm font-medium text-gray-700 mb-1"
                >Country Name</label
                >
                <input
                        type="text"
                        id="countryName"
                        name="countryName"
                        required
                        class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
                />
            </div>
            <div class="flex justify-end space-x-3">
                <button
                        type="submit"
                        class="bg-green-600 hover:bg-green-700 text-white font-medium py-2 px-4 rounded-lg shadow-md transition-all duration-200"
                >
                    <i class="fas fa-check mr-2"></i> Save Country
                </button>
                <a
                        href="${pageContext.request.contextPath}/country"
                        class="flex items-center bg-red-600 hover:bg-red-700 text-white font-medium py-2 px-4 rounded-lg shadow-md transition-all duration-200"
                >
                    <i class="fas fa-times mr-2"></i> Cancel
                </a>
            </div>
        </form>
    </div>
</div>
<%@ include file="/common/footer.jsp" %>
<script src="${pageContext.request.contextPath}/admin/admin-ui-hooks.js"></script>
</body>
</html>
