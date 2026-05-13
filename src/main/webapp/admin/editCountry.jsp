<%@ page pageEncoding="UTF-8" %>
<%@ taglib
        uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page
        import="com.freshchain.bean.CountryBean" %>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8"/>
    <title>Edit Country | FreshChain</title>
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
            transition: all 0.3s ease;
        }

        .input-field:focus {
            box-shadow: 0 0 0 3px rgba(79, 70, 229, 0.2);
        }

        .form-button {
            transition: all 0.2s ease;
        }

        .form-button:hover {
            transform: translateY(-2px);
            box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1);
        }

        .form-header {
            background: linear-gradient(to right, #4f46e5, #6366f1);
            color: white;
        }
    </style>
</head>
<body class="bg-gray-50 font-sans">
<%@ include file="/common/header.jsp" %>
<div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
    <div class="flex justify-between items-center mb-6">
        <h1 class="text-3xl font-bold text-gray-900 flex items-center">
            <i class="fas fa-globe mr-3 text-indigo-600"></i>
            Edit Country
        </h1>
        <a
                href="${pageContext.request.contextPath}/country"
                class="flex items-center text-indigo-600 hover:text-indigo-800"
        >
            <i class="fas fa-arrow-left mr-2"></i> Back to Countries
        </a>
    </div>

    <div
            class="bg-white rounded-lg shadow-lg overflow-hidden border border-gray-200 form-container"
    >
        <% String error = (String) request.getAttribute("error");
            if (error !=
                    null) { %>
        <div class="bg-red-50 border-l-4 border-red-500 p-4 mb-6" role="alert">
            <div class="flex items-center">
                <div class="flex-shrink-0">
                    <i class="fas fa-exclamation-circle text-red-500 text-lg"></i>
                </div>
                <div class="ml-3">
                    <p class="text-sm text-red-700">
                        <span class="font-medium">Error:</span> <%= error %>
                    </p>
                </div>
            </div>
        </div>
        <% } %>

        <div class="p-6">
            <div class="form-header p-4 mb-6 rounded-t-lg">
                <h2 class="text-xl font-bold">Update Country Details</h2>
                <p class="text-sm opacity-80 mt-1">Edit the country information</p>
            </div>

            <% CountryBean country = (CountryBean)
                    request.getAttribute("editCountry");
                if (country != null) { %>

            <!-- Summary Panel -->
            <div
                    class="bg-indigo-50 rounded-lg p-4 mb-6 border-l-4 border-indigo-400"
            >
                <h3 class="text-md font-medium text-indigo-800 mb-2">
                    Country Information
                </h3>
                <div>
              <span
                      class="block text-xs text-indigo-600 uppercase tracking-wide"
              >Country ID</span
              >
                    <span class="block text-sm font-medium text-gray-900 mt-1"
                    >${editCountry.countryId}</span
                    >
                </div>
            </div>

            <form
                    action="${pageContext.request.contextPath}/country"
                    method="post"
            >
                <input type="hidden" name="csrfToken" value="${csrfToken}" />
                <input type="hidden" name="action" value="update"/>

                <div class="mb-5">
                    <label
                            for="countryId"
                            class="block text-sm font-medium text-gray-700 mb-1 flex items-center"
                    >
                        <i class="fas fa-fingerprint mr-2 text-indigo-500"></i>Country
                        ID
                    </label>
                    <input
                            type="text"
                            id="countryId"
                            name="countryId"
                            value="${editCountry.countryId}"
                            readonly
                            class="input-field mt-1 block w-full rounded-md border-gray-300 shadow-sm px-4 py-2 bg-gray-100 focus:bg-gray-100 focus:border-indigo-500 focus:ring-0"
                    />
                    <p class="text-xs text-gray-500 mt-1">
                        Country ID cannot be changed
                    </p>
                </div>

                <div class="mb-5">
                    <label
                            for="countryName"
                            class="block text-sm font-medium text-gray-700 mb-1 flex items-center"
                    >
                        <i class="fas fa-globe mr-2 text-indigo-500"></i>Country Name
                    </label>
                    <input
                            type="text"
                            id="countryName"
                            name="countryName"
                            value="${editCountry.countryName}"
                            required
                            class="input-field mt-1 block w-full rounded-md border-gray-300 shadow-sm px-4 py-2 bg-gray-50 focus:bg-white focus:border-indigo-500 focus:ring-0"
                    />
                </div>

                <div class="flex justify-between pt-2">
                    <a
                            href="${pageContext.request.contextPath}/country"
                            class="form-button flex items-center px-4 py-2 bg-gray-600 text-white rounded-md hover:bg-gray-700 transition-all duration-200"
                    >
                        <i class="fas fa-times mr-2"></i> Cancel
                    </a>
                    <button
                            type="submit"
                            class="form-button flex items-center bg-green-600 hover:bg-green-700 text-white font-medium px-6 py-2 rounded-md shadow transition-all duration-200"
                    >
                        <i class="fas fa-save mr-2"></i> Update Country
                    </button>
                </div>
            </form>
            <% } else { %>
            <div
                    class="bg-red-50 border-l-4 border-red-500 p-6 rounded-lg shadow-md mb-6"
                    role="alert"
            >
                <div class="flex items-center">
                    <div class="flex-shrink-0">
                        <i class="fas fa-exclamation-circle text-red-500 text-2xl"></i>
                    </div>
                    <div class="ml-4">
                        <h3 class="text-lg font-medium text-red-800">
                            Country Not Found
                        </h3>
                        <p class="text-red-700 mt-1">
                            The requested country could not be found in the system. Please
                            check that the country ID is correct and try again.
                        </p>
                    </div>
                </div>
                <div class="mt-4 flex justify-center">
                    <a
                            href="${pageContext.request.contextPath}/country"
                            class="flex items-center text-red-600 hover:text-red-800 font-medium border border-red-600 hover:border-red-800 rounded-md px-4 py-2 transition-all duration-200"
                    >
                        <i class="fas fa-arrow-left mr-2"></i> Return to Country
                        Management
                    </a>
                </div>
            </div>
            <% } %>
        </div>
    </div>
</div>
<%@ include file="/common/footer.jsp" %>
<script src="${pageContext.request.contextPath}/admin/admin-ui-hooks.js"></script>
</body>
</html>
