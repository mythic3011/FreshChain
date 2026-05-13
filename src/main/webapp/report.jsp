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
        position: relative;
        overflow: hidden;
        z-index: 1;
      }
      .report-link::before {
        content: '';
        position: absolute;
        top: 0;
        left: 0;
        width: 0;
        height: 100%;
        background-color: rgba(99, 102, 241, 0.1);
        transition: width 0.3s ease;
        z-index: -1;
      }
      .report-link:hover {
        transform: translateY(-3px);
        box-shadow: 0 10px 15px -3px rgba(0, 0, 0, 0.1),
          0 4px 6px -2px rgba(0, 0, 0, 0.05);
      }
      .report-link:hover::before {
        width: 100%;
      }
      .stat-card {
        transition: all 0.3s ease;
      }
      .stat-card:hover {
        transform: translateY(-5px);
        box-shadow: 0 10px 15px -3px rgba(0, 0, 0, 0.1);
      }
      .animated-icon {
        animation: pulse 2s infinite;
      }
      @keyframes pulse {
        0% { transform: scale(1); }
        50% { transform: scale(1.05); }
        100% { transform: scale(1); }
      }
    </style>
  </head>
  <body class="bg-gray-100 font-sans min-h-screen flex flex-col">
    <div class="flex-grow">
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        <div class="bg-gradient-to-r from-indigo-600 to-purple-600 rounded-2xl shadow-xl mb-8 overflow-hidden">
          <div class="px-8 py-10 text-white">
            <div class="flex flex-col md:flex-row md:justify-between md:items-center">
              <div>
                <h1 class="text-4xl font-bold flex items-center">
                  <i class="fas fa-chart-bar mr-3 animated-icon"></i>
                  Reports & Analytics
                </h1>
              </div>
              <div class="mt-6 md:mt-0">
                <a
                  href="<%= role != null && role.equals("admin") ? "admin/admin/AdminMain.jsp" : 
                       (role != null && role.equals("shop") ? "store/store/StoreStaffMain.jsp" : 
                       (role != null && role.equals("warehouse") ? "warehouse/warehouse/WarehouseStaffMain.jsp" : "pages/pages/main.jsp")) %>"
                  class="px-6 py-3 bg-white text-indigo-700 rounded-lg hover:bg-indigo-50 shadow-md transition-all duration-200 flex items-center font-semibold"
                >
                  <i class="fas fa-arrow-left mr-2"></i> Return to Dashboard
                </a>
              </div>
            </div>
          </div>
        </div>
        
        <div class="bg-white rounded-2xl shadow-lg overflow-hidden dashboard-card mb-8">
          <div class="p-6 card-header flex justify-between items-center">
            <h2 class="text-xl font-semibold text-white flex items-center">
              <i class="fas fa-file-alt mr-2"></i> Available Reports
            </h2>
          </div>
          <div class="p-6">
            <div class="grid grid-cols-1 md:grid-cols-2 gap-8">
              <div class="bg-gradient-to-br from-indigo-50 to-blue-50 p-6 rounded-xl shadow-md report-link border border-indigo-100">
                <div class="flex justify-between items-start mb-4">
                  <h3 class="text-xl font-bold text-indigo-800 flex items-center">
                    <i class="fas fa-boxes text-indigo-600 mr-3"></i> Reserve Needs Report
                  </h3>
                  <span class="bg-indigo-600 text-white text-xs px-2 py-1 rounded-full uppercase font-semibold tracking-wide">Real-time</span>
                </div>
                <p class="text-gray-700 mb-6 h-20">
                  View reserve needs for shops, cities, or countries
                </p>
                <div class="flex justify-between items-center">
                  <a href="reserveReport" class="inline-block px-5 py-2.5 bg-indigo-600 text-white rounded-lg hover:bg-indigo-700 shadow transition-all duration-200 font-medium">
                    View Report
                  </a>
                  <div class="text-indigo-500 flex items-center">
                    <i class="fas fa-chart-bar mr-1"></i>
                    <span class="text-sm">Stock analytics</span>
                  </div>
                </div>
              </div>
              
              <div class="bg-gradient-to-br from-emerald-50 to-green-50 p-6 rounded-xl shadow-md report-link border border-green-100">
                <div class="flex justify-between items-start mb-4">
                  <h3 class="text-xl font-bold text-green-800 flex items-center">
                    <i class="fas fa-chart-line text-green-600 mr-3"></i> Consumption Report
                  </h3>
                  <span class="bg-green-600 text-white text-xs px-2 py-1 rounded-full uppercase font-semibold tracking-wide">Seasonal</span>
                </div>                <p class="text-gray-700 mb-6 h-20">
                  Analyze consumption records for shops, cities, or countries across different seasons
                </p><div class="flex justify-between items-center">
                  <a href="consumptionReport" class="inline-block px-5 py-2.5 bg-green-600 text-white rounded-lg hover:bg-green-700 shadow transition-all duration-200 font-medium">
                    View Report
                  </a>
                  <div class="text-green-500 flex items-center">
                    <i class="fas fa-chart-pie mr-1"></i>
                    <span class="text-sm">Consumption trends</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

      </div>
    </div>

    <jsp:include page="common/footer.jsp"></jsp:include>
  </body>
</html>
