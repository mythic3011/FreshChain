<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
  <head>
    <title>Developer Navigation - FreshChain</title>
    <%@ include file="common/header.jsp" %>
  </head>
  <body class="bg-gray-100 font-sans">
    <div class="container mx-auto p-4">
      <h1 class="text-3xl font-bold mb-6 text-center">
        Developer Navigation Hub
      </h1>
      <p class="text-gray-600 mb-6 text-center">
        Use this page to navigate to all available pages in the FreshChain
        system for development and testing purposes.
      </p>

      <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
        <div class="bg-blue-50 p-4 rounded-lg shadow-md">
          <h2 class="text-xl font-semibold mb-4 text-blue-800">Admin Pages</h2>
          <ul class="space-y-2">
            <li>
              <a href="admin/admin/AdminMain.jsp" class="text-blue-600 hover:underline"
                ><i class="fas fa-tachometer-alt mr-2"></i>Admin Dashboard</a
              >
            </li>
            <li>
              <a href="adminFruit" class="text-blue-600 hover:underline"
                ><i class="fas fa-apple-alt mr-2"></i>Manage Fruits</a
              >
            </li>
            <li>
              <a href="shop" class="text-blue-600 hover:underline"
                ><i class="fas fa-store mr-2"></i>Manage Shops</a
              >
            </li>
            <li>
              <a href="warehouse" class="text-blue-600 hover:underline"
                ><i class="fas fa-warehouse mr-2"></i>Manage Warehouses</a
              >
            </li>
            <li>
              <a href="admin/admin/userManagement.jsp" class="text-blue-600 hover:underline"
                ><i class="fas fa-users mr-2"></i>User Management</a
              >
            </li>
            <li>
              <a
                href="admin/admin/countryManagement.jsp"
                class="text-blue-600 hover:underline"
                ><i class="fas fa-globe mr-2"></i>Manage Countries</a
              >
            </li>
            <li>
              <a href="admin/admin/cityManagement.jsp" class="text-blue-600 hover:underline"
                ><i class="fas fa-city mr-2"></i>Manage Cities</a
              >
            </li>
            <li>
              <a href="reports/reports/report.jsp" class="text-blue-600 hover:underline"
                ><i class="fas fa-chart-bar mr-2"></i>Reports & Analytics</a
              >
              <ul class="ml-6 mt-1 space-y-1">
                <li>
                  <a
                    href="reports/reports/reserveNeeds.jsp"
                    class="text-blue-500 hover:underline"
                    ><i class="fas fa-boxes mr-2"></i>Reserve Needs</a
                  >
                </li>
                <li>
                  <a
                    href="reports/reports/consumptionReport.jsp"
                    class="text-blue-500 hover:underline"
                    ><i class="fas fa-chart-line mr-2"></i>Consumption Report</a
                  >
                </li>
              </ul>
            </li>
          </ul>
        </div>

        <div class="bg-green-50 p-4 rounded-lg shadow-md">
          <h2 class="text-xl font-semibold mb-4 text-green-800">
            Shop Staff Pages
          </h2>
          <ul class="space-y-2">
            <li>
              <a
                href="store/store/StoreStaffMain.jsp"
                class="text-green-600 hover:underline"
                ><i class="fas fa-store mr-2"></i>Shop Dashboard</a
              >
            </li>
            <li>
              <a href="store/store/storeStock.jsp" class="text-green-600 hover:underline"
                ><i class="fas fa-boxes mr-2"></i>Stock Levels</a
              >
            </li>
            <li>
              <a
                href="requests/requests/createReservation.jsp"
                class="text-green-600 hover:underline"
                ><i class="fas fa-calendar-check mr-2"></i>Create Reservation</a
              >
            </li>
            <li>
              <a
                href="requests/requests/viewReservation.jsp"
                class="text-green-600 hover:underline"
                ><i class="fas fa-list-alt mr-2"></i>View Reservations</a
              >
            </li>
            <li>
              <a href="requests/requests/borrowFruit.jsp" class="text-green-600 hover:underline"
                ><i class="fas fa-hand-holding mr-2"></i>Borrow Fruits</a
              >
            </li>
            <li>
              <a
                href="store/store/viewOtherShopStocks.jsp"
                class="text-green-600 hover:underline"
                ><i class="fas fa-store-alt mr-2"></i>Other Shop Stocks</a
              >
            </li>
          </ul>
        </div>

        <div class="bg-yellow-50 p-4 rounded-lg shadow-md">
          <h2 class="text-xl font-semibold mb-4 text-yellow-800">
            Warehouse Staff Pages
          </h2>
          <ul class="space-y-2">
            <li>
              <a
                href="warehouse/warehouse/WarehouseStaffMain.jsp"
                class="text-yellow-600 hover:underline"
                ><i class="fas fa-warehouse mr-2"></i>Warehouse Dashboard</a
              >
            </li>
            <li>
              <a
                href="fruitLocation.jsp"
                class="text-yellow-600 hover:underline"
                ><i class="fas fa-map-marker-alt mr-2"></i>Fruit Locations</a
              >
            </li>
            <li>
              <a
                href="requests/requests/manageBorrowRequests.jsp"
                class="text-yellow-600 hover:underline"
                ><i class="fas fa-exchange-alt mr-2"></i>Manage Borrow
                Requests</a
              >
            </li>
            <li>
              <a href="warehouse" class="text-yellow-600 hover:underline"
                ><i class="fas fa-building mr-2"></i>Warehouse Management</a
              >
            </li>
            <li>
              <a
                href="warehouse?action=add"
                class="text-yellow-600 hover:underline"
                ><i class="fas fa-plus-circle mr-2"></i>Add New Warehouse</a
              >
            </li>
            <li>
              <a
                href="warehouse/warehouse/warehouseManagement.jsp"
                class="text-yellow-600 hover:underline"
                ><i class="fas fa-cubes mr-2"></i>View All Warehouses</a
              >
            </li>
            <li>
              <a
                href="delivery/delivery/WarehouseDelivery.jsp"
                class="text-yellow-600 hover:underline"
                ><i class="fas fa-truck mr-2"></i>Warehouse Deliveries</a
              >
            </li>
            <li>
              <a
                href="delivery/delivery/ViewDeliveries.jsp"
                class="text-yellow-600 hover:underline"
                ><i class="fas fa-clipboard-list mr-2"></i>View All
                Deliveries</a
              >
            </li>
          </ul>
        </div>
      </div>

      <div class="mt-8 bg-gray-50 p-4 rounded-lg shadow-md">
        <h2 class="text-xl font-semibold mb-4 text-gray-800">General Pages</h2>
        <ul class="space-y-2">
          <li>
            <a href="auth/auth/login.jsp" class="text-gray-600 hover:underline"
              ><i class="fas fa-sign-in-alt mr-2"></i>Login Page</a
            >
          </li>
          <li>
            <a href="pages/pages/main.jsp" class="text-gray-600 hover:underline"
              ><i class="fas fa-home mr-2"></i>Main/Home Page</a
            >
          </li>
        </ul>
      </div>
    </div>
    <%@ include file="common/footer.jsp" %>
  </body>
</html>
