<%@ page contentType="text/html;charset=UTF-8" language="java" %> <%@ page
import="ict.bean.UserBean" %> <% UserBean user = (UserBean)
session.getAttribute("user"); String role = (user != null) ? user.getRole() :
null; String username = (user != null) ? user.getUsername() : null; String uri =
request.getRequestURI(); String pageName = uri.substring(uri.lastIndexOf("/") +
1); %>

<nav class="bg-gradient-to-r from-indigo-700 to-blue-600 text-white shadow-lg">
  <div class="container mx-auto px-4 sm:px-6 lg:px-8">
    <div class="flex justify-between h-16">
      <div class="flex items-center">
        <button
          id="mobileSidebarToggle"
          class="md:hidden flex items-center mr-3 text-white"
        >
          <i class="fas fa-bars text-xl"></i>
        </button>
        <a
          href="${pageContext.request.contextPath}/main.jsp"
          class="flex-shrink-0 flex items-center"
        >
          <i class="fas fa-leaf text-green-300 mr-2 text-2xl"></i>
          <span class="text-xl font-bold">Acer International Bakery (AIB)</span>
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
          <span class="text-white">Add Country</span> <% } else if
          (pageName.equals("editCountry.jsp")) { %>
          <a
            href="${pageContext.request.contextPath}/country"
            class="text-gray-300 hover:text-white"
            >Countries</a
          >
          <span class="text-gray-300 mx-2">/</span>
          <span class="text-white">Edit Country</span>
          <% } else if (pageName.equals("adminFruit.jsp")) { %>
          <span class="text-white">Fruit Management</span>
          <% } else if (pageName.equals("shopManagement.jsp")) { %>
          <span class="text-white">Shop Management</span>
          <% } else if (pageName.equals("addShop.jsp")) { %>
          <a
            href="${pageContext.request.contextPath}/shop"
            class="text-gray-300 hover:text-white"
            >Shops</a
          >
          <span class="text-gray-300 mx-2">/</span>
          <span class="text-white">Add Shop</span> <% } else if
          (pageName.equals("editShop.jsp")) { %>
          <a
            href="${pageContext.request.contextPath}/shop"
            class="text-gray-300 hover:text-white"
            >Shops</a
          >
          <span class="text-gray-300 mx-2">/</span>
          <span class="text-white">Edit Shop</span>
          <% } else if (pageName.equals("warehouseManagement.jsp")) { %>
          <span class="text-white">Warehouse Management</span>
          <% } else if (pageName.equals("addWarehouse.jsp")) { %>
          <a
            href="${pageContext.request.contextPath}/warehouse"
            class="text-gray-300 hover:text-white"
            >Warehouses</a
          >
          <span class="text-gray-300 mx-2">/</span>
          <span class="text-white">Add Warehouse</span>
          <% } else if (pageName.equals("editWarehouse.jsp")) { %>
          <a
            href="${pageContext.request.contextPath}/warehouse"
            class="text-gray-300 hover:text-white"
            >Warehouses</a
          >
          <span class="text-gray-300 mx-2">/</span>
          <span class="text-white">Edit Warehouse</span>
          <% } %>
        </div>
      </div>
      <div class="flex items-center space-x-4">
        <div class="hidden sm:flex items-center mr-4">
          <span id="currentDate" class="text-xs text-indigo-200"></span>
        </div>
        <div class="relative">
          <button
            class="p-1 text-gray-200 hover:text-white focus:outline-none"
            id="notificationsBtn"
          >
            <i class="fas fa-bell"></i>
            <span
              class="absolute top-0 right-0 -mt-1 -mr-1 bg-red-500 text-xs rounded-full h-4 w-4 flex items-center justify-center"
              >3</span
            >
          </button>
          <div
            id="notificationsDropdown"
            class="absolute right-0 mt-2 w-72 bg-white rounded-md shadow-lg py-1 z-10 hidden"
          >
            <div class="px-4 py-2 border-b border-gray-100">
              <div class="text-sm font-semibold text-gray-700">
                Notifications
              </div>
            </div>
            <div class="max-h-64 overflow-y-auto">
              <a
                href="#"
                class="block px-4 py-2 hover:bg-gray-100 border-b border-gray-100"
              >
                <div class="flex items-start">
                  <div class="flex-shrink-0">
                    <i class="fas fa-truck-loading text-blue-500"></i>
                  </div>
                  <div class="ml-2">
                    <p class="text-sm text-gray-700">
                      New delivery arrived at the warehouse
                    </p>
                    <p class="text-xs text-gray-500">10 minutes ago</p>
                  </div>
                </div>
              </a>
              <a
                href="#"
                class="block px-4 py-2 hover:bg-gray-100 border-b border-gray-100"
              >
                <div class="flex items-start">
                  <div class="flex-shrink-0">
                    <i class="fas fa-apple-alt text-red-500"></i>
                  </div>
                  <div class="ml-2">
                    <p class="text-sm text-gray-700">
                      Fruit inventory running low
                    </p>
                    <p class="text-xs text-gray-500">2 hours ago</p>
                  </div>
                </div>
              </a>
              <a href="#" class="block px-4 py-2 hover:bg-gray-100">
                <div class="flex items-start">
                  <div class="flex-shrink-0">
                    <i class="fas fa-user-plus text-green-500"></i>
                  </div>
                  <div class="ml-2">
                    <p class="text-sm text-gray-700">New user registered</p>
                    <p class="text-xs text-gray-500">Yesterday</p>
                  </div>
                </div>
              </a>
            </div>
            <div class="px-4 py-2 text-center border-t border-gray-100">
              <a href="#" class="text-sm text-blue-600 hover:text-blue-800"
                >View all notifications</a
              >
            </div>
          </div>
        </div>
        <% if (role != null) { %>
        <div class="relative dropdown-container">
          <button
            id="userDropdownBtn"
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
              <div class="text-xs text-indigo-200"><%= role %></div>
            </div>
            <i class="fas fa-chevron-down text-xs"></i>
          </button>

          <div
            id="userDropdownMenu"
            class="absolute right-0 mt-2 w-56 bg-white rounded-md shadow-lg py-1 z-10 hidden transform transition-all duration-300"
          >
            <div class="px-4 py-3 border-b border-gray-100">
              <div class="text-sm font-semibold text-gray-700">
                User Information
              </div>
              <div class="text-xs text-gray-500">Logged in as <%= role %></div>
            </div>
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
              <input type="hidden" name="action" value="logout" />
              <button
                type="submit"
                class="w-full text-left px-4 py-2 text-sm text-red-600 hover:bg-gray-100"
              >
                <i class="fas fa-sign-out-alt mr-2"></i> Logout
              </button>
            </form>
          </div>
        </div>

        <% if (role.equals("Admin")) { %> <%@ include file="adminNavbar.jsp" %>
        <% } else if (role.equals("StoreStaff")) { %> <%@ include
        file="storeStaffNavbar.jsp" %> <% } else if
        (role.equals("WarehouseStaff")) { %> <%@ include
        file="warehouseStaffNavbar.jsp" %> <% } %> <% } else { %>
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

<!-- Mobile Sidebar -->
<div
  class="fixed inset-0 bg-gray-900 bg-opacity-50 z-40 hidden mobile-sidebar-overlay"
></div>
<div
  class="fixed inset-y-0 left-0 max-w-xs w-full bg-indigo-800 overflow-y-auto z-50 transform -translate-x-full transition-transform duration-300 ease-in-out mobile-sidebar"
>
  <div class="p-6 flex flex-col h-full">
    <div class="flex items-center justify-between mb-8">
      <div class="flex items-center">
        <i class="fas fa-leaf text-green-300 mr-2 text-2xl"></i>
        <span class="text-xl font-bold text-white">FreshChain</span>
      </div>
      <button class="text-white focus:outline-none" id="closeSidebar">
        <i class="fas fa-times"></i>
      </button>
    </div>

    <% if (role != null) { %>
    <div class="mb-6 text-center">
      <div
        class="w-20 h-20 bg-white rounded-full mx-auto flex items-center justify-center text-indigo-700 text-2xl mb-2"
      >
        <% if (username != null && !username.isEmpty()) { %> <%=
        username.substring(0, 1).toUpperCase() %> <% } else { %>
        <i class="fas fa-user"></i>
        <% } %>
      </div>
      <div class="text-white font-medium">
        <%= username != null ? username : "User" %>
      </div>
      <div class="text-indigo-200 text-sm"><%= role %></div>
    </div>

    <div class="py-3 border-t border-indigo-700">
      <a
        href="${pageContext.request.contextPath}/main.jsp"
        class="flex items-center py-2 px-4 text-white hover:bg-indigo-700 rounded"
      >
        <i class="fas fa-home mr-3"></i>
        <span>Home</span>
      </a>

      <% if (role.equals("Admin")) { %>
      <a
        href="${pageContext.request.contextPath}/AdminMain.jsp"
        class="flex items-center py-2 px-4 text-white hover:bg-indigo-700 rounded"
      >
        <i class="fas fa-tachometer-alt mr-3"></i>
        <span>Dashboard</span>
      </a>
      <a
        href="${pageContext.request.contextPath}/adminFruit"
        class="flex items-center py-2 px-4 text-white hover:bg-indigo-700 rounded"
      >
        <i class="fas fa-apple-alt mr-3"></i>
        <span>Manage Fruits</span>
      </a>
      <a
        href="${pageContext.request.contextPath}/userManagement.jsp"
        class="flex items-center py-2 px-4 text-white hover:bg-indigo-700 rounded"
      >
        <i class="fas fa-users mr-3"></i>
        <span>Users</span>
      </a>
      <% } else if (role.equals("StoreStaff")) { %>
      <a
        href="${pageContext.request.contextPath}/StoreStaffMain.jsp"
        class="flex items-center py-2 px-4 text-white hover:bg-indigo-700 rounded"
      >
        <i class="fas fa-store mr-3"></i>
        <span>Dashboard</span>
      </a>
      <a
        href="${pageContext.request.contextPath}/storeStock.jsp"
        class="flex items-center py-2 px-4 text-white hover:bg-indigo-700 rounded"
      >
        <i class="fas fa-boxes mr-3"></i>
        <span>Stock</span>
      </a>
      <% } else if (role.equals("WarehouseStaff")) { %>
      <a
        href="${pageContext.request.contextPath}/WarehouseStaffMain.jsp"
        class="flex items-center py-2 px-4 text-white hover:bg-indigo-700 rounded"
      >
        <i class="fas fa-warehouse mr-3"></i>
        <span>Dashboard</span>
      </a>
      <a
        href="${pageContext.request.contextPath}/fruitLocation.jsp"
        class="flex items-center py-2 px-4 text-white hover:bg-indigo-700 rounded"
      >
        <i class="fas fa-map-marker-alt mr-3"></i>
        <span>Fruit Locations</span>
      </a>
      <% } %>
    </div>
    <% } else { %>
    <div class="py-3 border-t border-indigo-700">
      <a
        href="${pageContext.request.contextPath}/login.jsp"
        class="flex items-center py-2 px-4 text-white hover:bg-indigo-700 rounded"
      >
        <i class="fas fa-sign-in-alt mr-3"></i>
        <span>Login</span>
      </a>
    </div>
    <% } %>

    <div class="mt-auto text-center text-xs text-indigo-300 py-4">
      <p>Acer International Bakery Fresh Chain &copy; 2025</p>
      <p class="mt-1">Version 1.0.0</p>
    </div>
  </div>
</div>
