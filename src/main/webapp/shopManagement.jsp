<%@ page contentType="text/html;charset=UTF-8" language="java" %> <%@ page
import="ict.bean.ShopBean" %> <%@ page import="ict.bean.UserBean" %> <%@ page
import="java.util.ArrayList" %> <%@ page import="java.util.Map" %> <% UserBean
currentUser = (UserBean) session.getAttribute("user"); if (currentUser == null
|| !"Admin".equals(currentUser.getRole())) { response.sendRedirect("login.jsp");
return; } int totalShops = 0; ArrayList<ShopBean>
  shops = (ArrayList<ShopBean
    >) request.getAttribute("shops"); if (shops != null) { totalShops =
    shops.size(); } Map<String, String>
      cityMap = (Map<String, String
        >) request.getAttribute("cityMap"); Map<String, String>
          countryMap = (Map<String, String
            >) request.getAttribute("countryMap"); Map<String, String>
              cityCountryMap = (Map<String, String
                >) request.getAttribute("cityCountryMap"); %>
                <!DOCTYPE html>
                <html>
                  <head>
                    <meta charset="UTF-8" />
                    <title>Shop Management | FreshChain</title>
                    <jsp:include page="common/header.jsp"></jsp:include>
                    <style>
                      .table-container {
                        box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1),
                          0 2px 4px -1px rgba(0, 0, 0, 0.06);
                        border-radius: 0.5rem;
                        overflow: hidden;
                      }

                      .table-header {
                        background: linear-gradient(to right, #4f46e5, #6366f1);
                        color: white;
                      }

                      .card-stats {
                        transition: all 0.3s ease;
                      }

                      .card-stats:hover {
                        transform: translateY(-5px);
                      }

                      .search-input:focus {
                        box-shadow: 0 0 0 3px rgba(79, 70, 229, 0.2);
                      }
                    </style>
                  </head>
                  <body class="bg-gray-50 font-sans min-h-screen flex flex-col">
                    <div class="container mx-auto px-4 py-6 flex-grow">
                      <div
                        class="flex flex-col md:flex-row md:justify-between md:items-center mb-6"
                      >
                        <div>
                          <h1
                            class="text-3xl font-bold text-gray-900 flex items-center"
                          >
                            <i class="fas fa-store mr-3 text-indigo-600"></i>
                            Shop Management
                          </h1>
                          <p class="text-sm text-gray-500 mt-1">
                            Manage shops in the FreshChain supply chain system
                          </p>
                        </div>
                        <div class="flex flex-wrap gap-3 mt-4 md:mt-0">
                          <a
                            href="${pageContext.request.contextPath}/AdminMain.jsp"
                            class="flex items-center bg-gray-600 hover:bg-gray-700 text-white font-medium py-2 px-4 rounded-lg shadow-md transition-all duration-200"
                          >
                            <i class="fas fa-arrow-left mr-2"></i> Back to Admin
                          </a>
                          <button
                            type="button"
                            onclick="location.href='shop?action=add'"
                            class="flex items-center bg-green-600 hover:bg-green-700 text-white font-medium py-2 px-4 rounded-lg shadow transition-all duration-200"
                          >
                            <i class="fas fa-plus-circle mr-2"></i> Add Shop
                          </button>
                          <form action="shop" method="get" class="inline-block">
                            <button
                              type="submit"
                              class="flex items-center px-4 py-2 bg-blue-600 hover:bg-blue-700 text-white font-medium rounded-lg transition-colors shadow-md"
                            >
                              <i class="fas fa-sync-alt mr-2"></i>
                              Refresh Data
                            </button>
                          </form>
                        </div>
                      </div>

                      <div
                        class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4 mb-6"
                      >
                        <div
                          class="bg-white rounded-lg p-4 shadow card-stats border-l-4 border-indigo-500"
                        >
                          <div class="flex items-center">
                            <div
                              class="p-3 rounded-full bg-indigo-100 text-indigo-800 mr-4"
                            >
                              <i class="fas fa-store text-xl"></i>
                            </div>
                            <div>
                              <p class="text-gray-500 text-sm">Total Shops</p>
                              <p class="text-2xl font-bold text-gray-800">
                                <%=totalShops%>
                              </p>
                            </div>
                          </div>
                        </div>
                      </div>

                      <div class="bg-white rounded-lg shadow p-4 mb-6">
                        <form
                          action="shop"
                          method="get"
                          class="flex flex-wrap gap-4"
                        >
                          <div class="flex-grow">
                            <div class="relative">
                              <input
                                type="text"
                                name="search"
                                placeholder="Search shops by ID or name..."
                                class="search-input w-full border-2 border-gray-300 bg-white h-10 px-5 pr-10 rounded-lg text-sm focus:outline-none focus:border-indigo-500 transition-colors"
                                value="${param.search}"
                              />
                              <button
                                type="submit"
                                class="absolute right-0 top-0 mt-2 mr-3"
                              >
                                <i class="fas fa-search text-gray-400"></i>
                              </button>
                            </div>
                          </div>
                        </form>
                      </div>

                      <div
                        class="bg-white rounded-lg shadow overflow-hidden table-container"
                      >
                        <div class="overflow-x-auto">
                          <table class="min-w-full divide-y divide-gray-200">
                            <thead class="table-header">
                              <tr>
                                <th
                                  class="px-6 py-3 text-left text-xs font-medium text-white uppercase tracking-wider"
                                >
                                  Shop ID
                                </th>
                                <th
                                  class="px-6 py-3 text-left text-xs font-medium text-white uppercase tracking-wider"
                                >
                                  Shop Name
                                </th>
                                <th
                                  class="px-6 py-3 text-left text-xs font-medium text-white uppercase tracking-wider"
                                >
                                  City
                                </th>
                                <th
                                  class="px-6 py-3 text-left text-xs font-medium text-white uppercase tracking-wider"
                                >
                                  Country
                                </th>
                                <th
                                  class="px-6 py-3 text-left text-xs font-medium text-white uppercase tracking-wider"
                                >
                                  Actions
                                </th>
                              </tr>
                            </thead>
                            <tbody class="bg-white divide-y divide-gray-200">
                              <% if (shops != null && !shops.isEmpty()) { for
                              (ShopBean shop : shops) { String cityId =
                              shop.getCityId(); String cityName =
                              cityMap.getOrDefault(cityId, "Unknown"); String
                              countryId = cityCountryMap.getOrDefault(cityId,
                              "Unknown"); String countryName =
                              countryMap.getOrDefault(countryId, "Unknown"); %>
                              <tr class="hover:bg-gray-50">
                                <td
                                  class="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900"
                                >
                                  <%= shop.getShopId() %>
                                </td>
                                <td
                                  class="px-6 py-4 whitespace-nowrap text-sm text-gray-500"
                                >
                                  <%= shop.getShopName() %>
                                </td>
                                <td
                                  class="px-6 py-4 whitespace-nowrap text-sm text-gray-500"
                                >
                                  <%= cityName %>
                                </td>
                                <td
                                  class="px-6 py-4 whitespace-nowrap text-sm text-gray-500"
                                >
                                  <%= countryName %>
                                </td>
                                <td
                                  class="px-6 py-4 whitespace-nowrap text-sm font-medium"
                                >
                                  <div class="flex space-x-2">
                                    <a
                                      href="shop?action=edit&id=<%= shop.getShopId() %>"
                                      class="text-indigo-600 hover:text-indigo-900 transition-colors"
                                    >
                                      <i class="fas fa-edit"></i> Edit
                                    </a>
                                    <form
                                      action="shop"
                                      method="post"
                                      class="inline"
                                      onsubmit="return confirm('Are you sure you want to delete this shop?');"
                                    >
                                      <input
                                        type="hidden"
                                        name="action"
                                        value="delete"
                                      />
                                      <input
                                        type="hidden"
                                        name="id"
                                        value="<%= shop.getShopId() %>"
                                      />
                                      <button
                                        type="submit"
                                        class="text-red-600 hover:text-red-900 transition-colors"
                                      >
                                        <i class="fas fa-trash-alt"></i> Delete
                                      </button>
                                    </form>
                                  </div>
                                </td>
                              </tr>
                              <% } } else { %>
                              <tr>
                                <td
                                  colspan="5"
                                  class="px-6 py-4 text-center text-sm text-gray-500"
                                >
                                  No shops found. Please add a shop to get
                                  started.
                                </td>
                              </tr>
                              <% } %>
                            </tbody>
                          </table>
                        </div>
                      </div>
                    </div>

                    <jsp:include page="common/footer.jsp"></jsp:include>
                  </body>
                </html> </String,></String,></String,></String,></String,></String,></ShopBean
></ShopBean>
