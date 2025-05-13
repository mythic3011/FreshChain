<%@ page language="java" contentType="text/html; charset=UTF-8" %>
<!DOCTYPE html>
<html>
  <head>
    <title>Reports & Analytics | FreshChain</title>
    <% String role = (String) session.getAttribute("role"); if (role != null) {
    if (role.equals("admin")) { %>
    <jsp:include page="common/adminNavbar.jsp"></jsp:include>
    <% } else if (role.equals("shop")) { %>
    <jsp:include page="common/storeStaffNavbar.jsp"></jsp:include>
    <% } else if (role.equals("warehouse")) { %>
    <jsp:include page="common/warehouseStaffNavbar.jsp"></jsp:include>
    <% } } else { %>
    <jsp:include page="common/navbar.jsp"></jsp:include>
    <% } %>
    <link
      href="https://cdn.jsdelivr.net/npm/tailwindcss@2.2.19/dist/tailwind.min.css"
      rel="stylesheet"
    />
    <link
      href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0-beta3/css/all.min.css"
      rel="stylesheet"
    />
    <style>
      .dashboard-card {
        border-radius: 1rem;
        overflow: hidden;
        transition: transform 0.3s ease, box-shadow 0.3s ease;
      }
      .dashboard-card:hover {
        transform: translateY(-5px);
        box-shadow: 0 10px 15px -3px rgba(0, 0, 0, 0.1),
          0 4px 6px -2px rgba(0, 0, 0, 0.05);
      }
      .card-header {
        background: linear-gradient(135deg, #4f46e5, #6366f1);
        color: white;
        border-bottom: 1px solid rgba(255, 255, 255, 0.1);
      }
      .report-link {
        transition: all 0.3s ease;
      }
      .report-link:hover {
        transform: translateY(-3px);
        background-color: #4f46e5;
        color: white;
      }
    </style>
  </head>
  <body class="bg-gray-50 font-sans min-h-screen flex flex-col">
    <div class="flex-grow">
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-6">
        <!-- Page Header -->
        <div class="mb-8">
          <div
            class="flex flex-col md:flex-row md:justify-between md:items-center"
          >
            <div>
              <h1 class="text-3xl font-bold text-gray-900 flex items-center">
                <i class="fas fa-chart-bar mr-3 text-indigo-600"></i>
                Reports & Analytics
              </h1>
              <p class="text-gray-500 mt-1">
                Access various reports and analytics for FreshChain operations
              </p>
            </div>
            <div class="mt-4 md:mt-0 flex space-x-3">
              <a
                href="AdminMain.jsp"
                class="px-4 py-2 bg-gray-600 text-white rounded-lg hover:bg-gray-700 shadow-md transition-all duration-200 flex items-center"
              >
                <i class="fas fa-arrow-left mr-2"></i> Back to Dashboard
              </a>
            </div>
          </div>
        </div>

        <!-- Reports Overview -->
        <div
          class="bg-white rounded-xl shadow-lg overflow-hidden dashboard-card"
        >
          <div class="p-5 card-header flex justify-between items-center">
            <h2 class="text-xl font-semibold text-white flex items-center">
              <i class="fas fa-analytics mr-2"></i> Available Reports
            </h2>
          </div>
          <div class="p-5">
            <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
              <div class="bg-indigo-50 p-6 rounded-lg shadow-md report-link">
                <h3
                  class="text-xl font-bold text-indigo-800 mb-2 flex items-center"
                >
                  <i class="fas fa-boxes mr-3"></i> Reserve Needs Report
                </h3>
                <p class="text-gray-600 mb-4">
                  View aggregated reserve needs for shops, cities, or countries
                  with detailed data and visualizations.
                </p>
                <a
                  href="reserveNeeds.jsp"
                  class="inline-block px-4 py-2 bg-indigo-600 text-white rounded-lg hover:bg-indigo-700"
                >
                  Access Report
                </a>
              </div>
              <div class="bg-green-50 p-6 rounded-lg shadow-md report-link">
                <h3
                  class="text-xl font-bold text-green-800 mb-2 flex items-center"
                >
                  <i class="fas fa-chart-line mr-3"></i> Consumption Report
                </h3>
                <p class="text-gray-600 mb-4">
                  Analyze consumption records by location and season, including
                  forecasts for 1 SKU delivery targets.
                </p>
                <a
                  href="consumptionReport.jsp"
                  class="inline-block px-4 py-2 bg-green-600 text-white rounded-lg hover:bg-green-700"
                >
                  Access Report
                </a>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <jsp:include page="common/footer.jsp"></jsp:include>
  </body>
</html>
