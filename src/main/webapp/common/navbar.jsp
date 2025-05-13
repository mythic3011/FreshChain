<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page
        import="ict.bean.UserBean" %>
<% UserBean user = (UserBean)
        session.getAttribute("user");
    String role = (user != null) ? user.getRole() :
            null;
    String username = (user != null) ? user.getUsername() : null; %>

<nav class="bg-gradient-to-r from-indigo-700 to-blue-600 text-white shadow-lg">
    <div class="container mx-auto px-4 sm:px-6 lg:px-8">
        <div class="flex justify-between h-16">
            <div class="flex items-center">
                <a
                        href="${pageContext.request.contextPath}/main.jsp"
                        class="flex-shrink-0 flex items-center"
                >
                    <i class="fas fa-leaf text-green-300 mr-2 text-2xl"></i>
                    <span class="text-xl font-bold">FreshChain</span>
                </a>
                <div class="hidden md:flex items-center ml-6 text-sm">
                    <span class="text-gray-300 mx-2">/</span>
                    <% if (pageName.equals("cityManagement.jsp")) { %>
                    <a
                            href="${pageContext.request.contextPath}/country"
                            class="text-gray-300 hover:text-white"
                    >Countries</a
                    >
                    <span class="text-gray-300 mx-2">/</span>
                    <span class="text-white">Cities</span>
                    <% } else if (pageName.equals("countryManagement.jsp")) { %>
                    <span class="text-white">Countries</span>
                    <% } else if (pageName.equals("addCity.jsp")) { %>
                    <a
                            href="${pageContext.request.contextPath}/country"
                            class="text-gray-300 hover:text-white"
                    >Countries</a
                    >
                    <span class="text-gray-300 mx-2">/</span>
                    <a
                            href="${pageContext.request.contextPath}/city"
                            class="text-gray-300 hover:text-white"
                    >Cities</a
                    >
                    <span class="text-gray-300 mx-2">/</span>
                    <span class="text-white">Add City</span>
                    <% } else if (pageName.equals("editCity.jsp")) { %>
                    <a
                            href="${pageContext.request.contextPath}/country"
                            class="text-gray-300 hover:text-white"
                    >Countries</a
                    >
                    <span class="text-gray-300 mx-2">/</span>
                    <a
                            href="${pageContext.request.contextPath}/city"
                            class="text-gray-300 hover:text-white"
                    >Cities</a
                    >
                    <span class="text-gray-300 mx-2">/</span>
                    <span class="text-white">Edit City</span>
                    <% } else if (pageName.equals("addCountry.jsp")) { %>
                    <a
                            href="${pageContext.request.contextPath}/country"
                            class="text-gray-300 hover:text-white"
                    >Countries</a
                    >
                    <span class="text-gray-300 mx-2">/</span>
                    <span class="text-white">Add Country</span>
                    <% } else if (pageName.equals("editCountry.jsp")) { %>
                    <a
                            href="${pageContext.request.contextPath}/country"
                            class="text-gray-300 hover:text-white"
                    >Countries</a
                    >
                    <span class="text-gray-300 mx-2">/</span>
                    <span class="text-white">Edit Country</span>
                    <% } else if (pageName.equals("adminFruit.jsp")) { %>
                    <span class="text-white">Fruit Management</span>
                    <% } %>
                </div>
            </div>

            <div class="flex items-center space-x-4">
                <div class="relative">
                    <button class="p-1 text-gray-200 hover:text-white focus:outline-none">
                        <i class="fas fa-bell"></i>
                        <span
                                class="absolute top-0 right-0 -mt-1 -mr-1 bg-red-500 text-xs rounded-full h-4 w-4 flex items-center justify-center"
                        >3</span
                        >
                    </button>
                </div>

                <% if (role != null) { %>
                <div class="relative group">
                    <button
                            class="flex items-center space-x-2 text-sm focus:outline-none"
                    >
                        <div
                                class="w-8 h-8 bg-gray-200 rounded-full flex items-center justify-center text-indigo-700"
                        >
                            <% if (username != null && !username.isEmpty()) { %> <%=
                        username.substring(0, 1).toUpperCase() %> <% } else { %>
                            <i class="fas fa-user"></i>
                            <% } %>
                        </div>
                        <div class="hidden md:block">
                            <div class="text-sm font-medium">
                                <%= username != null ? username : "User" %>
                            </div>
                            <div class="text-xs text-indigo-200"><%= role %>
                            </div>
                        </div>
                        <i class="fas fa-chevron-down text-xs"></i>
                    </button>

                    <div
                            class="absolute right-0 mt-2 w-48 bg-white rounded-md shadow-lg py-1 z-10 hidden group-hover:block"
                    >
                        <a
                                href="${pageContext.request.contextPath}/userManagement.jsp"
                                class="block px-4 py-2 text-sm text-gray-700 hover:bg-gray-100"
                        >
                            <i class="fas fa-user-circle mr-2"></i> Profile
                        </a>
                        <a
                                href="#"
                                class="block px-4 py-2 text-sm text-gray-700 hover:bg-gray-100"
                        >
                            <i class="fas fa-cog mr-2"></i> Settings
                        </a>
                        <div class="border-t border-gray-200 my-1"></div>
                        <form
                                action="${pageContext.request.contextPath}/login"
                                method="post"
                                class="block"
                        >
                            <input type="hidden" name="action" value="logout"/>
                            <button
                                    type="submit"
                                    class="w-full text-left px-4 py-2 text-sm text-red-600 hover:bg-gray-100"
                            >
                                <i class="fas fa-sign-out-alt mr-2"></i> Logout
                            </button>
                        </form>
                    </div>
                </div>

                <% if (role.equals("Admin")) { %>
                <%@ include file="adminNavbar.jsp" %>
                <% } else if (role.equals("StoreStaff")) { %>
                <%@ include
                        file="storeStaffNavbar.jsp" %>
                <% } else if
                (role.equals("WarehouseStaff")) { %>
                <%@ include
                        file="warehouseStaffNavbar.jsp" %>
                <% } %> <% } else { %>
                <a
                        href="${pageContext.request.contextPath}/login.jsp"
                        class="flex items-center bg-blue-500 hover:bg-blue-600 text-white py-1 px-3 rounded shadow transition duration-150"
                >
                    <i class="fas fa-sign-in-alt mr-2"></i>
                    <span>Login</span>
                </a>
                <% } %>
            </div>
        </div>
    </div>
</nav>
