<%@ page language="java" contentType="text/html; charset=UTF-8" %> <%@ page
import="com.freshchain.bean.DeliveryBean" %> <%@ page import="java.util.ArrayList" %> <%@
page import="java.util.HashMap" %> <% ArrayList<DeliveryBean>
  consumptionRecords = (ArrayList<DeliveryBean
    >) request.getAttribute("consumptionRecords"); %> <% HashMap<String,
      Integer
    >
      seasonalConsumption = (HashMap<String, Integer
        >) request.getAttribute("seasonalConsumption"); %> <% HashMap<String,
          Double
        >
          skuForecast = (HashMap<String, Double
            >) request.getAttribute("skuForecast"); %>
            <!DOCTYPE html>
            <html>
              <head>
                <title>Consumption Report | FreshChain</title>
                <% String role = (String) session.getAttribute("role"); if (role
                != null) { if (role.equals("admin")) { %>
                <jsp:include page="common/adminNavbar.jsp"></jsp:include>
                <% } else if (role.equals("shop")) { %>
                <jsp:include page="common/storeStaffNavbar.jsp"></jsp:include>
                <% } else if (role.equals("warehouse")) { %>
                <jsp:include
                  page="common/warehouseStaffNavbar.jsp"
                ></jsp:include>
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

                  .table-container {
                    border-radius: 0.5rem;
                    overflow: hidden;
                    box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1),
                      0 2px 4px -1px rgba(0, 0, 0, 0.06);
                  }

                  .table-header {
                    background: linear-gradient(to right, #4f46e5, #6366f1);
                    color: white;
                  }

                  .table-row:hover {
                    background-color: #f9fafb;
                  }

                  .search-input {
                    transition: all 0.3s ease;
                  }

                  .search-input:focus {
                    box-shadow: 0 0 0 3px rgba(79, 70, 229, 0.2);
                    border-color: #4f46e5;
                  }

                  .bar-chart {
                    height: 300px;
                    display: flex;
                    align-items: flex-end;
                    justify-content: space-between;
                  }

                  .bar {
                    width: 40px;
                    background-color: #6366f1;
                    margin: 0 10px;
                    display: flex;
                    flex-direction: column;
                    justify-content: flex-end;
                    align-items: center;
                    border-radius: 0.25rem 0.25rem 0 0;
                  }

                  .bar-label {
                    margin-top: 5px;
                    font-size: 0.75rem;
                    text-align: center;
                    max-width: 60px;
                    overflow: hidden;
                    text-overflow: ellipsis;
                    white-space: nowrap;
                  }

                  .bar-value {
                    font-size: 0.75rem;
                    color: white;
                    background-color: rgba(0, 0, 0, 0.6);
                    padding: 0.125rem 0.25rem;
                    border-radius: 0.25rem;
                    margin-bottom: 0.25rem;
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
                          <h1
                            class="text-3xl font-bold text-gray-900 flex items-center"
                          >
                            <i
                              class="fas fa-chart-line mr-3 text-indigo-600"
                            ></i>
                            Consumption Report
                          </h1>
                          <p class="text-gray-500 mt-1">
                            View consumption records by shop, city, or country
                            across seasons
                          </p>
                        </div>
                        <div class="mt-4 md:mt-0 flex space-x-3">
                          <form action="consumptionReport" method="get">
                            <button
                              type="submit"
                              class="px-4 py-2 bg-indigo-600 text-white rounded-lg hover:bg-indigo-700 shadow-md transition-all duration-200 flex items-center"
                            >
                              <i class="fas fa-sync-alt mr-2"></i> Refresh Data
                            </button>
                          </form>
                          <form action="consumptionReport" method="get">
                            <input
                              type="hidden"
                              name="action"
                              value="downloadCsv"
                            />
                            <button
                              type="submit"
                              class="px-4 py-2 bg-green-600 text-white rounded-lg hover:bg-green-700 shadow-md transition-all duration-200 flex items-center"
                            >
                              <i class="fas fa-download mr-2"></i> Download CSV
                            </button>
                          </form>
                          <a
                            href="AdminMain.jsp"
                            class="px-4 py-2 bg-gray-600 text-white rounded-lg hover:bg-gray-700 shadow-md transition-all duration-200 flex items-center"
                          >
                            <i class="fas fa-arrow-left mr-2"></i> Back to
                            Dashboard
                          </a>
                        </div>
                      </div>
                    </div>

                    <!-- Filter Bar -->
                    <div class="bg-white p-4 rounded-xl shadow-md mb-6">
                      <div
                        class="flex flex-col md:flex-row items-center justify-between gap-4"
                      >
                        <div class="relative flex-grow">
                          <form action="consumptionReport" method="get">
                            <div class="flex flex-col md:flex-row gap-4">
                              <select
                                name="filterType"
                                class="border border-gray-300 rounded-lg p-2 focus:outline-none focus:ring-2 focus:ring-indigo-500"
                              >
                                <option value="shop">Shop</option>
                                <option value="city">City</option>
                                <option value="country">Country</option>
                              </select>
                              <input
                                type="text"
                                name="filterValue"
                                placeholder="Enter shop, city or country name..."
                                class="search-input p-2 border border-gray-300 rounded-lg focus:outline-none w-full"
                                value='<%= request.getParameter("filterValue") != null ? request.getParameter("filterValue") : "" %>'
                              />
                              <select
                                name="season"
                                class="border border-gray-300 rounded-lg p-2 focus:outline-none focus:ring-2 focus:ring-indigo-500"
                              >
                                <option value="all">All Seasons</option>
                                <option value="spring">Spring</option>
                                <option value="summer">Summer</option>
                                <option value="fall">Fall</option>
                                <option value="winter">Winter</option>
                              </select>
                              <button
                                type="submit"
                                class="px-4 py-2 bg-indigo-600 text-white rounded-lg hover:bg-indigo-700"
                              >
                                Apply Filter
                              </button>
                            </div>
                          </form>
                        </div>
                      </div>
                    </div>

                    <div
                      class="bg-white rounded-xl shadow-lg overflow-hidden dashboard-card mb-6"
                    >
                      <div
                        class="p-5 card-header flex justify-between items-center"
                      >
                        <h2
                          class="text-xl font-semibold text-white flex items-center"
                        >
                          <i class="fas fa-bar-chart mr-2"></i> Seasonal
                          Consumption Distribution
                        </h2>
                      </div>
                      <div class="p-5">
                        <div class="bar-chart">
                          <% if (seasonalConsumption != null &&
                          !seasonalConsumption.isEmpty()) { int maxValue = 0;
                          for (Integer value : seasonalConsumption.values()) {
                          if (value > maxValue) maxValue = value; } for (String
                          key : seasonalConsumption.keySet()) { int value =
                          seasonalConsumption.get(key); int height = maxValue >
                          0 ? (value * 250) / maxValue : 0;%>
                          <div class="bar" style="height: <%= height %>px">
                            <span class="bar-value"><%= value %></span>
                            <span class="bar-label"><%= key %></span>
                          </div>
                          <% } } else { %>
                          <p class="text-center text-gray-500">
                            No data available for graphical representation.
                          </p>
                          <% } %>
                        </div>
                      </div>
                    </div>

                    <div
                      class="bg-white rounded-xl shadow-lg overflow-hidden dashboard-card mb-6"
                    >
                      <div
                        class="p-5 card-header flex justify-between items-center"
                      >
                        <h2
                          class="text-xl font-semibold text-white flex items-center"
                        >
                          <i class="fas fa-list-alt mr-2"></i> Consumption
                          Records
                        </h2>
                        <span
                          class="bg-white text-indigo-600 text-xs px-3 py-1 rounded-full font-medium"
                        >
                          <%= consumptionRecords != null ?
                          consumptionRecords.size() : 0 %> Records
                        </span>
                      </div>
                      <div class="overflow-x-auto">
                        <table
                          class="min-w-full divide-y divide-gray-200"
                          id="consumptionRecordsTable"
                        >
                          <thead class="bg-gray-50">
                            <tr>
                              <th
                                scope="col"
                                class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider"
                              >
                                Delivery ID
                              </th>
                              <th
                                scope="col"
                                class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider"
                              >
                                Fruit ID
                              </th>
                              <th
                                scope="col"
                                class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider"
                              >
                                From Location
                              </th>
                              <th
                                scope="col"
                                class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider"
                              >
                                To Location
                              </th>
                              <th
                                scope="col"
                                class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider"
                              >
                                Delivery Date
                              </th>
                              <th
                                scope="col"
                                class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider"
                              >
                                Status
                              </th>
                            </tr>
                          </thead>
                          <tbody class="bg-white divide-y divide-gray-200">
                            <% if (consumptionRecords != null &&
                            !consumptionRecords.isEmpty()) { for (DeliveryBean d
                            : consumptionRecords) { %>
                            <tr
                              class="table-row transition-colors duration-150 hover:bg-gray-50"
                            >
                              <td
                                class="px-6 py-4 whitespace-nowrap text-sm text-gray-900"
                              >
                                <%= d.getDeliveryId() %>
                              </td>
                              <td
                                class="px-6 py-4 whitespace-nowrap text-sm text-gray-900"
                              >
                                <%= d.getFruitId() %>
                              </td>
                              <td
                                class="px-6 py-4 whitespace-nowrap text-sm text-gray-900"
                              >
                                <%= d.getFromLocation() %>
                              </td>
                              <td
                                class="px-6 py-4 whitespace-nowrap text-sm text-gray-900"
                              >
                                <%= d.getToLocation() %>
                              </td>
                              <td
                                class="px-6 py-4 whitespace-nowrap text-sm text-gray-500"
                              >
                                <%= d.getDeliveredAt() %>
                              </td>
                              <td
                                class="px-6 py-4 whitespace-nowrap text-sm text-gray-500"
                              >
                                <%= d.getDeliveredTime() != null ? "Delivered" :
                                "Delivering" %>
                              </td>
                            </tr>
                            <% } } else { %>
                            <tr>
                              <td
                                colspan="6"
                                class="px-6 py-10 text-center text-gray-500"
                              >
                                <div class="flex flex-col items-center">
                                  <i
                                    class="fas fa-exclamation-circle text-gray-400 text-4xl mb-3"
                                  ></i>
                                  <p class="text-lg">
                                    No consumption records available.
                                  </p>
                                  <p class="text-sm mt-1">
                                    Consumption data will appear here once
                                    filters are applied.
                                  </p>
                                </div>
                              </td>
                            </tr>
                            <% } %>
                          </tbody>
                        </table>
                      </div>
                      <div
                        class="bg-gray-50 px-6 py-3 flex justify-between items-center"
                      >
                        <span class="text-xs text-gray-500">
                          Showing <%= consumptionRecords != null ?
                          consumptionRecords.size() : 0 %> of <%=
                          consumptionRecords != null ? consumptionRecords.size()
                          : 0 %> entries
                        </span>
                      </div>
                    </div>

                    <div
                      class="bg-white rounded-xl shadow-lg overflow-hidden dashboard-card"
                    >
                      <div
                        class="p-5 card-header flex justify-between items-center"
                      >
                        <h2
                          class="text-xl font-semibold text-white flex items-center"
                        >
                          <i class="fas fa-shipping-fast mr-2"></i> 1 SKU
                          Delivery Forecast
                        </h2>
                      </div>
                      <div class="p-5">
                        <p class="text-gray-600 mb-4">
                          Forecast to achieve 1 fruit delivery in 1 day to other
                          countries by average time consumed.
                        </p>
                        <div class="bar-chart">
                          <% if (skuForecast != null && !skuForecast.isEmpty())
                          { double maxValue = 0; for (Double value :
                          skuForecast.values()) { if (value > maxValue) maxValue
                          = value; } for (String key : skuForecast.keySet()) {
                          double value = skuForecast.get(key); int height =
                          maxValue > 0 ? (int) ((value * 250) / maxValue) : 0;
                          %>
                          <div class="bar" style="height: <%= height %>px">
                            <span class="bar-value"
                              ><%= String.format("%.2f", value) %> days</span
                            >
                            <span class="bar-label"><%= key %></span>
                          </div>
                          <% } } else { %>
                          <p class="text-center text-gray-500">
                            No forecast data available.
                          </p>
                          <% } %>
                        </div>
                      </div>
                    </div>
                  </div>
                </div>

                <jsp:include page="/common/footer.jsp"></jsp:include>
              </body>
            </html> </String,></String,></String,></String,></DeliveryBean
></DeliveryBean>
