<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="ict.bean.UserBean" %>

<% 
    UserBean currentUser = (UserBean) session.getAttribute("user");
    String userRole = (currentUser != null) ? currentUser.getRole() : null;
%>

</div>
<footer class="bg-gray-800 text-white py-8 mt-10">
    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div class="grid grid-cols-1 md:grid-cols-3 gap-8">
            <div>
                <h2 class="font-bold text-2xl flex items-center">
                    <i class="fas fa-bread-slice text-yellow-400 mr-2"></i> Acer International Bakery
                </h2>
                <p class="text-gray-400 mt-2">
                    Acer International Bakery (AIB) operates in major cities across Japan, USA, and Hong Kong. Our
                    primary business is bakery with international fruits as major materials. We aim to improve the
                    efficiency of materials delivery from source cities to bakery shops worldwide through innovative IT
                    solutions.
                </p>
                <% if (userRole != null) { %>
                <div class="mt-4 bg-gray-700 bg-opacity-50 rounded-lg p-3 inline-flex items-center">
                    <% if (userRole.equals("Admin")) { %>
                        <span class="px-2 py-1 bg-blue-600 text-xs text-white rounded mr-2">Admin</span>
                    <% } else if (userRole.equals("StoreStaff")) { %>
                        <span class="px-2 py-1 bg-green-600 text-xs text-white rounded mr-2">Store Staff</span>
                    <% } else if (userRole.equals("WarehouseStaff")) { %>
                        <span class="px-2 py-1 bg-yellow-600 text-xs text-white rounded mr-2">Warehouse Staff</span>
                    <% } %>
                    <span class="text-gray-300 text-sm">Logged in as: <%= currentUser.getUsername() %></span>
                </div>
                <% } %>
            </div>

            <div>
                <h3 class="font-semibold text-lg border-b border-gray-600 pb-2 mb-3">Quick Links</h3>
                <ul class="space-y-2">
                    <% if (userRole == null) { %>
                        <li>
                            <a href="${pageContext.request.contextPath}/main.jsp"
                               class="text-gray-400 hover:text-white transition-colors duration-200">
                                <i class="fas fa-home mr-2"></i> Dashboard
                            </a>
                        </li>
                        <li>
                            <a href="${pageContext.request.contextPath}/login.jsp"
                               class="text-gray-400 hover:text-white transition-colors duration-200">
                                <i class="fas fa-sign-in-alt mr-2"></i> Login
                            </a>
                        </li>
                    <% } else if (userRole.equals("Admin")) { %>
                        <li>
                            <a href="${pageContext.request.contextPath}/AdminMain.jsp"
                               class="text-gray-400 hover:text-white transition-colors duration-200">
                                <i class="fas fa-tachometer-alt mr-2"></i> Admin Dashboard
                            </a>
                        </li>
                        <li>
                            <a href="${pageContext.request.contextPath}/adminFruit"
                               class="text-gray-400 hover:text-white transition-colors duration-200">
                                <i class="fas fa-apple-alt mr-2"></i> Manage Fruits
                            </a>
                        </li>
                        <li>
                            <a href="${pageContext.request.contextPath}/userManagement.jsp"
                               class="text-gray-400 hover:text-white transition-colors duration-200">
                                <i class="fas fa-users-cog mr-2"></i> User Management
                            </a>
                        </li>
                        <li>
                            <a href="${pageContext.request.contextPath}/consumptionReport.jsp"
                               class="text-gray-400 hover:text-white transition-colors duration-200">
                                <i class="fas fa-chart-line mr-2"></i> Reports
                            </a>
                        </li>
                    <% } else if (userRole.equals("StoreStaff")) { %>
                        <li>
                            <a href="${pageContext.request.contextPath}/StoreStaffMain.jsp"
                               class="text-gray-400 hover:text-white transition-colors duration-200">
                                <i class="fas fa-store mr-2"></i> Store Dashboard
                            </a>
                        </li>
                        <li>
                            <a href="${pageContext.request.contextPath}/stock"
                               class="text-gray-400 hover:text-white transition-colors duration-200">
                                <i class="fas fa-boxes mr-2"></i> Stock Levels
                            </a>
                        </li>
                        <li>
                            <a href="${pageContext.request.contextPath}/createReservation.jsp"
                               class="text-gray-400 hover:text-white transition-colors duration-200">
                                <i class="fas fa-calendar-check mr-2"></i> Create Reservation
                            </a>
                        </li>
                        <li>
                            <a href="${pageContext.request.contextPath}/viewOtherShopStocks"
                               class="text-gray-400 hover:text-white transition-colors duration-200">
                                <i class="fas fa-store-alt mr-2"></i> Other Shop Stocks
                            </a>
                        </li>
                    <% } else if (userRole.equals("WarehouseStaff")) { %>
                        <li>
                            <a href="${pageContext.request.contextPath}/WarehouseStaffMain.jsp"
                               class="text-gray-400 hover:text-white transition-colors duration-200">
                                <i class="fas fa-warehouse mr-2"></i> Warehouse Dashboard
                            </a>
                        </li>
                        <li>
                            <a href="${pageContext.request.contextPath}/fruitLocation.jsp"
                               class="text-gray-400 hover:text-white transition-colors duration-200">
                                <i class="fas fa-map-marker-alt mr-2"></i> Fruit Locations
                            </a>
                        </li>
                        <li>
                            <a href="${pageContext.request.contextPath}/WarehouseDelivery.jsp"
                               class="text-gray-400 hover:text-white transition-colors duration-200">
                                <i class="fas fa-truck mr-2"></i> Deliveries
                            </a>
                        </li>
                        <li>
                            <a href="${pageContext.request.contextPath}/viewAllBorrowRequests"
                               class="text-gray-400 hover:text-white transition-colors duration-200">
                                <i class="fas fa-exchange-alt mr-2"></i> Borrow Requests
                            </a>
                        </li>
                    <% } %>
                </ul>
            </div>

            <div>
                <h3 class="font-semibold text-lg border-b border-gray-600 pb-2 mb-3">Contact</h3>
                <ul class="space-y-2 text-gray-400">
                    <li class="flex items-center">
                        <i class="fas fa-envelope mr-2 w-5 text-center"></i> support@aibakery.com
                    </li>
                    <li class="flex items-center">
                        <i class="fas fa-phone mr-2 w-5 text-center"></i> +852 2606 6227
                    </li>
                    <li class="flex items-center">
                        <i class="fas fa-map-marker-alt mr-2 w-5 text-center"></i> Sha Tin, New Territories, Hong Kong,
                        China <a href="https://goo.gl/maps/RcSTjcPgU5sJDk3eA" target="_blank" class="text-blue-300 hover:underline">(Map)</a>
                    </li>
                </ul>
                
                <% if (userRole != null) { %>
                <div class="mt-4">
                    <form action="login" method="post" class="inline">
                        <input type="hidden" name="action" value="logout"/>
                        <button type="submit" class="text-sm bg-red-600 hover:bg-red-700 text-white px-3 py-1 rounded transition-colors duration-200 flex items-center">
                            <i class="fas fa-sign-out-alt mr-1"></i> Logout
                        </button>
                    </form>
                </div>
                <% } %>
            </div>
        </div>

        <div class="border-t border-gray-700 mt-8 pt-6">
            <div class="flex flex-col md:flex-row justify-between items-center">
                <p class="text-gray-400 mb-4 md:mb-0">
                    &copy; <%= new java.text.SimpleDateFormat("yyyy").format(new java.util.Date()) %> Acer International
                    Bakery. All rights reserved.
                </p>
                <div class="flex text-sm text-gray-500 space-x-6">
                    <a href="#" class="hover:text-gray-300 transition-colors duration-200">Privacy Policy</a>
                    <a href="#" class="hover:text-gray-300 transition-colors duration-200">Terms of Service</a>
                    <a href="#" class="hover:text-gray-300 transition-colors duration-200">Contact Us</a>
                </div>
            </div>
            
            <% if (userRole != null && userRole.equals("Admin")) { %>
            <div class="mt-4 text-center">
                <a href="<%= request.getContextPath() %>/common/dev_navigation.jsp" class="text-xs text-gray-600 hover:text-gray-400 transition-colors duration-200">
                    <i class="fas fa-code mr-1"></i> Developer Navigation
                </a>
            </div>
            <% } %>
        </div>
    </div>
</footer>
