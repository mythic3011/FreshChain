<%@ page import="ict.bean.BorrowRequestBean" %> <%@ page import="java.util.List"
%> <%@ page import="java.util.HashMap" %> <%@ page import="java.util.Map" %> <%
List<BorrowRequestBean>
  sentRequests = (List<BorrowRequestBean
    >) request.getAttribute("sentRequests"); List<BorrowRequestBean>
      receivedRequests = (List<BorrowRequestBean
        >) request.getAttribute("receivedRequests"); String currentShopId =
        (String) request.getAttribute("currentShopId"); // Calculate statistics
        int pendingReceived = 0; int approvedReceived = 0; int rejectedReceived
        = 0; int pendingSent = 0; int approvedSent = 0; int rejectedSent = 0;
        if(receivedRequests != null) { for(BorrowRequestBean req :
        receivedRequests) { if("Pending".equals(req.getStatus()))
        pendingReceived++; else if("Approved".equals(req.getStatus()))
        approvedReceived++; else if("Rejected".equals(req.getStatus()))
        rejectedReceived++; } } if(sentRequests != null) { for(BorrowRequestBean
        req : sentRequests) { if("Pending".equals(req.getStatus()))
        pendingSent++; else if("Approved".equals(req.getStatus()))
        approvedSent++; else if("Rejected".equals(req.getStatus()))
        rejectedSent++; } } %>
        <!DOCTYPE html>
        <html>
          <head>
            <title>Borrow Requests Management | FreshChain</title>
            <jsp:include page="common/header.jsp"></jsp:include>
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

              .stat-card {
                border-radius: 0.75rem;
                overflow: hidden;
                transition: all 0.3s ease;
              }

              .stat-card:hover {
                transform: translateY(-3px);
              }

              .tab-button {
                position: relative;
                transition: all 0.3s ease;
              }

              .tab-button.active::after {
                content: "";
                position: absolute;
                bottom: -2px;
                left: 0;
                width: 100%;
                height: 3px;
                background: #4f46e5;
                border-radius: 3px 3px 0 0;
              }

              .table-container {
                border-radius: 0.5rem;
                overflow: hidden;
                box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1),
                  0 2px 4px -1px rgba(0, 0, 0, 0.06);
                transition: all 0.3s ease;
              }

              .table-header {
                background: linear-gradient(to right, #4f46e5, #6366f1);
                color: white;
              }

              .table-row:hover {
                background-color: #f9fafb;
              }

              .status-badge {
                padding: 0.25rem 0.75rem;
                border-radius: 9999px;
                font-size: 0.75rem;
                font-weight: 600;
                text-transform: uppercase;
                letter-spacing: 0.05em;
              }

              .status-pending {
                background-color: #fef3c7;
                color: #92400e;
                border: 1px solid #f59e0b;
              }

              .status-approved {
                background-color: #d1fae5;
                color: #065f46;
                border: 1px solid #10b981;
              }

              .status-rejected {
                background-color: #fee2e2;
                color: #b91c1c;
                border: 1px solid #ef4444;
              }

              .action-button {
                transition: all 0.2s ease;
              }

              .action-button:hover {
                transform: translateY(-1px);
              }

              .empty-state {
                padding: 2rem;
                text-align: center;
                color: #6b7280;
              }

              .search-input:focus {
                box-shadow: 0 0 0 3px rgba(79, 70, 229, 0.2);
                border-color: #4f46e5;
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
                        <i class="fas fa-exchange-alt mr-3 text-indigo-600"></i>
                        Borrow Request Manager
                      </h1>
                      <p class="text-gray-500 mt-1">
                        Manage all incoming and outgoing borrow requests for
                        shop
                        <span class="font-semibold"><%= currentShopId %></span>
                      </p>
                    </div>
                    <div class="mt-4 md:mt-0 flex space-x-3">
                      <form action="viewAllBorrowRequests" method="get">
                        <button
                          type="submit"
                          class="px-4 py-2 bg-indigo-600 text-white rounded-lg hover:bg-indigo-700 shadow-md transition-all duration-200 flex items-center"
                        >
                          <i class="fas fa-sync-alt mr-2"></i> Refresh Requests
                        </button>
                      </form>
                      <a
                        href="borrowFruit.jsp"
                        class="px-4 py-2 bg-green-600 text-white rounded-lg hover:bg-green-700 shadow-md transition-all duration-200 flex items-center"
                      >
                        <i class="fas fa-plus mr-2"></i> New Request
                      </a>
                    </div>
                  </div>
                </div>

                <!-- Quick Stats Cards -->
                <div class="grid grid-cols-1 md:grid-cols-2 gap-6 mb-8">
                  <div class="bg-white rounded-xl shadow-md p-6">
                    <h3
                      class="text-lg font-semibold text-gray-800 mb-4 border-b pb-2"
                    >
                      <i class="fas fa-paper-plane text-indigo-500 mr-2"></i>
                      Sent Requests
                    </h3>
                    <div class="grid grid-cols-3 gap-4">
                      <div
                        class="bg-yellow-50 p-4 rounded-lg border border-yellow-200"
                      >
                        <div class="text-2xl font-bold text-yellow-600">
                          <%= pendingSent %>
                        </div>
                        <div
                          class="text-xs text-gray-500 uppercase tracking-wider mt-1"
                        >
                          Pending
                        </div>
                      </div>
                      <div
                        class="bg-green-50 p-4 rounded-lg border border-green-200"
                      >
                        <div class="text-2xl font-bold text-green-600">
                          <%= approvedSent %>
                        </div>
                        <div
                          class="text-xs text-gray-500 uppercase tracking-wider mt-1"
                        >
                          Approved
                        </div>
                      </div>
                      <div
                        class="bg-red-50 p-4 rounded-lg border border-red-200"
                      >
                        <div class="text-2xl font-bold text-red-600">
                          <%= rejectedSent %>
                        </div>
                        <div
                          class="text-xs text-gray-500 uppercase tracking-wider mt-1"
                        >
                          Rejected
                        </div>
                      </div>
                    </div>
                  </div>
                  <div class="bg-white rounded-xl shadow-md p-6">
                    <h3
                      class="text-lg font-semibold text-gray-800 mb-4 border-b pb-2"
                    >
                      <i class="fas fa-inbox text-indigo-500 mr-2"></i> Received
                      Requests
                    </h3>
                    <div class="grid grid-cols-3 gap-4">
                      <div
                        class="bg-yellow-50 p-4 rounded-lg border border-yellow-200"
                      >
                        <div class="text-2xl font-bold text-yellow-600">
                          <%= pendingReceived %>
                        </div>
                        <div
                          class="text-xs text-gray-500 uppercase tracking-wider mt-1"
                        >
                          Pending
                        </div>
                      </div>
                      <div
                        class="bg-green-50 p-4 rounded-lg border border-green-200"
                      >
                        <div class="text-2xl font-bold text-green-600">
                          <%= approvedReceived %>
                        </div>
                        <div
                          class="text-xs text-gray-500 uppercase tracking-wider mt-1"
                        >
                          Approved
                        </div>
                      </div>
                      <div
                        class="bg-red-50 p-4 rounded-lg border border-red-200"
                      >
                        <div class="text-2xl font-bold text-red-600">
                          <%= rejectedReceived %>
                        </div>
                        <div
                          class="text-xs text-gray-500 uppercase tracking-wider mt-1"
                        >
                          Rejected
                        </div>
                      </div>
                    </div>
                  </div>
                </div>

                <!-- Tab Navigation -->
                <div class="border-b border-gray-200 mb-6">
                  <div class="flex" role="tablist">
                    <button
                      id="tab-sent"
                      role="tab"
                      class="tab-button active py-3 px-6 text-indigo-600 font-medium border-b-2 border-indigo-600"
                    >
                      <i class="fas fa-paper-plane mr-2"></i> Sent Requests
                    </button>
                    <button
                      id="tab-received"
                      role="tab"
                      class="tab-button py-3 px-6 text-gray-500 font-medium"
                    >
                      <i class="fas fa-inbox mr-2"></i> Received Requests
                    </button>
                  </div>
                </div>

                <!-- Search & Filter -->
                <div class="bg-white p-4 rounded-lg shadow mb-6">
                  <div class="flex flex-col md:flex-row justify-between gap-4">
                    <div class="relative flex-grow">
                      <div
                        class="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none"
                      >
                        <i class="fas fa-search text-gray-400"></i>
                      </div>
                      <input
                        type="text"
                        id="requestSearch"
                        placeholder="Search by shop ID, fruit ID or status..."
                        class="search-input pl-10 pr-4 py-2 w-full border border-gray-300 rounded-lg focus:outline-none"
                      />
                    </div>
                    <div class="flex gap-2">
                      <select
                        id="statusFilter"
                        class="border border-gray-300 rounded-lg px-3 py-2 focus:outline-none focus:ring-2 focus:ring-indigo-500"
                      >
                        <option value="all">All Status</option>
                        <option value="pending">Pending</option>
                        <option value="approved">Approved</option>
                        <option value="rejected">Rejected</option>
                      </select>
                      <button
                        id="resetFilter"
                        class="px-4 py-2 border border-gray-300 rounded-lg hover:bg-gray-50"
                      >
                        <i class="fas fa-redo"></i>
                      </button>
                    </div>
                  </div>
                </div>

                <!-- Sent Requests Table -->
                <div
                  id="sent-requests-content"
                  class="table-container bg-white mb-8"
                >
                  <div
                    class="p-5 card-header flex justify-between items-center"
                  >
                    <h2
                      class="text-xl font-semibold text-white flex items-center"
                    >
                      <i class="fas fa-paper-plane mr-2"></i> Sent Requests
                    </h2>
                    <span
                      class="bg-white text-indigo-600 text-xs px-3 py-1 rounded-full font-medium"
                    >
                      <%= sentRequests != null ? sentRequests.size() : 0 %>
                      Requests
                    </span>
                  </div>
                  <div class="overflow-x-auto">
                    <table
                      class="min-w-full divide-y divide-gray-200"
                      id="sentRequestsTable"
                    >
                      <thead class="bg-gray-50">
                        <tr>
                          <th
                            scope="col"
                            class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider"
                          >
                            Request ID
                          </th>
                          <th
                            scope="col"
                            class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider"
                          >
                            To Shop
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
                            Quantity
                          </th>
                          <th
                            scope="col"
                            class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider"
                          >
                            Status
                          </th>
                          <th
                            scope="col"
                            class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider"
                          >
                            Requested At
                          </th>
                        </tr>
                      </thead>
                      <tbody class="bg-white divide-y divide-gray-200">
                        <% if (sentRequests != null && !sentRequests.isEmpty())
                        { for (BorrowRequestBean req : sentRequests) { String
                        statusClass = ""; if ("Pending".equals(req.getStatus()))
                        { statusClass = "status-pending"; } else if
                        ("Approved".equals(req.getStatus())) { statusClass =
                        "status-approved"; } else if
                        ("Rejected".equals(req.getStatus())) { statusClass =
                        "status-rejected"; } %>
                        <tr
                          class="table-row transition-colors duration-150 hover:bg-gray-50"
                        >
                          <td
                            class="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900"
                          >
                            <%= req.getRequestId() %>
                          </td>
                          <td
                            class="px-6 py-4 whitespace-nowrap text-sm text-gray-700"
                          >
                            <div class="flex items-center">
                              <i class="fas fa-store text-gray-400 mr-2"></i>
                              <%= req.getToShopId() %>
                            </div>
                          </td>
                          <td
                            class="px-6 py-4 whitespace-nowrap text-sm text-gray-700"
                          >
                            <div class="flex items-center">
                              <i
                                class="fas fa-apple-alt text-gray-400 mr-2"
                              ></i>
                              <%= req.getFruitId() %>
                            </div>
                          </td>
                          <td
                            class="px-6 py-4 whitespace-nowrap text-sm text-gray-700"
                          >
                            <%= req.getQuantity() %>
                          </td>
                          <td class="px-6 py-4 whitespace-nowrap">
                            <span class="status-badge <%= statusClass %>">
                              <%= req.getStatus() %>
                            </span>
                          </td>
                          <td
                            class="px-6 py-4 whitespace-nowrap text-sm text-gray-500"
                          >
                            <%= req.getCreatedAt() %>
                          </td>
                        </tr>
                        <% } } else { %>
                        <tr>
                          <td colspan="6">
                            <div class="empty-state">
                              <div class="text-center">
                                <i
                                  class="fas fa-inbox text-gray-300 text-5xl mb-3"
                                ></i>
                                <h3 class="text-lg font-medium text-gray-900">
                                  No sent requests
                                </h3>
                                <p class="mt-1 text-gray-500">
                                  You haven't sent any borrow requests yet.
                                </p>
                                <div class="mt-6">
                                  <a
                                    href="borrowFruit.jsp"
                                    class="inline-flex items-center px-4 py-2 border border-transparent rounded-md shadow-sm text-sm font-medium text-white bg-indigo-600 hover:bg-indigo-700"
                                  >
                                    <i class="fas fa-plus mr-2"></i> Create New
                                    Request
                                  </a>
                                </div>
                              </div>
                            </div>
                          </td>
                        </tr>
                        <% } %>
                      </tbody>
                    </table>
                  </div>
                </div>

                <!-- Received Requests Table -->
                <div
                  id="received-requests-content"
                  class="table-container bg-white mb-8 hidden"
                >
                  <div
                    class="p-5 card-header flex justify-between items-center"
                  >
                    <h2
                      class="text-xl font-semibold text-white flex items-center"
                    >
                      <i class="fas fa-inbox mr-2"></i> Received Requests
                    </h2>
                    <span
                      class="bg-white text-indigo-600 text-xs px-3 py-1 rounded-full font-medium"
                    >
                      <%= receivedRequests != null ? receivedRequests.size() : 0
                      %> Requests
                    </span>
                  </div>
                  <div class="overflow-x-auto">
                    <table
                      class="min-w-full divide-y divide-gray-200"
                      id="receivedRequestsTable"
                    >
                      <thead class="bg-gray-50">
                        <tr>
                          <th
                            scope="col"
                            class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider"
                          >
                            Request ID
                          </th>
                          <th
                            scope="col"
                            class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider"
                          >
                            From Shop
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
                            Quantity
                          </th>
                          <th
                            scope="col"
                            class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider"
                          >
                            Status
                          </th>
                          <th
                            scope="col"
                            class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider"
                          >
                            Requested At
                          </th>
                          <th
                            scope="col"
                            class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider"
                          >
                            Actions
                          </th>
                        </tr>
                      </thead>
                      <tbody class="bg-white divide-y divide-gray-200">
                        <% if (receivedRequests != null &&
                        !receivedRequests.isEmpty()) { for (BorrowRequestBean
                        req : receivedRequests) { String statusClass = ""; if
                        ("Pending".equals(req.getStatus())) { statusClass =
                        "status-pending"; } else if
                        ("Approved".equals(req.getStatus())) { statusClass =
                        "status-approved"; } else if
                        ("Rejected".equals(req.getStatus())) { statusClass =
                        "status-rejected"; } %>
                        <tr
                          class="table-row transition-colors duration-150 hover:bg-gray-50"
                        >
                          <td
                            class="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900"
                          >
                            <%= req.getRequestId() %>
                          </td>
                          <td
                            class="px-6 py-4 whitespace-nowrap text-sm text-gray-700"
                          >
                            <div class="flex items-center">
                              <i class="fas fa-store text-gray-400 mr-2"></i>
                              <%= req.getFromShopId() %>
                            </div>
                          </td>
                          <td
                            class="px-6 py-4 whitespace-nowrap text-sm text-gray-700"
                          >
                            <div class="flex items-center">
                              <i
                                class="fas fa-apple-alt text-gray-400 mr-2"
                              ></i>
                              <%= req.getFruitId() %>
                            </div>
                          </td>
                          <td
                            class="px-6 py-4 whitespace-nowrap text-sm text-gray-700"
                          >
                            <%= req.getQuantity() %>
                          </td>
                          <td class="px-6 py-4 whitespace-nowrap">
                            <span class="status-badge <%= statusClass %>">
                              <%= req.getStatus() %>
                            </span>
                          </td>
                          <td
                            class="px-6 py-4 whitespace-nowrap text-sm text-gray-500"
                          >
                            <%= req.getCreatedAt() %>
                          </td>
                          <td
                            class="px-6 py-4 whitespace-nowrap text-sm text-gray-500"
                          >
                            <% if ("Pending".equals(req.getStatus())) { %>
                            <form
                              method="post"
                              action="processBorrowRequest"
                              class="flex space-x-2"
                            >
                              <input
                                type="hidden"
                                name="requestId"
                                value="<%= req.getRequestId() %>"
                              />
                              <button
                                type="submit"
                                name="action"
                                value="approve"
                                class="action-button px-3 py-1 bg-green-600 text-white rounded hover:bg-green-700 flex items-center"
                              >
                                <i class="fas fa-check mr-1"></i> Approve
                              </button>
                              <button
                                type="submit"
                                name="action"
                                value="reject"
                                class="action-button px-3 py-1 bg-red-600 text-white rounded hover:bg-red-700 flex items-center"
                              >
                                <i class="fas fa-times mr-1"></i> Reject
                              </button>
                            </form>
                            <% } else { %>
                            <span class="text-gray-400"
                              >No actions available</span
                            >
                            <% } %>
                          </td>
                        </tr>
                        <% } } else { %>
                        <tr>
                          <td colspan="7">
                            <div class="empty-state">
                              <div class="text-center">
                                <i
                                  class="fas fa-inbox text-gray-300 text-5xl mb-3"
                                ></i>
                                <h3 class="text-lg font-medium text-gray-900">
                                  No requests received
                                </h3>
                                <p class="mt-1 text-gray-500">
                                  You haven't received any borrow requests from
                                  other shops.
                                </p>
                              </div>
                            </div>
                          </td>
                        </tr>
                        <% } %>
                      </tbody>
                    </table>
                  </div>
                </div>

                <!-- Footer Actions -->
                <div class="flex flex-wrap gap-4 justify-center mt-8">
                  <a
                    href="borrowFruit.jsp"
                    class="action-button bg-green-600 hover:bg-green-700 text-white px-4 py-2 rounded-lg shadow-md flex items-center"
                  >
                    <i class="fas fa-plus mr-2"></i> New Borrow Request
                  </a>
                  <a
                    href="viewOtherShopStocks.jsp"
                    class="action-button bg-blue-600 hover:bg-blue-700 text-white px-4 py-2 rounded-lg shadow-md flex items-center"
                  >
                    <i class="fas fa-store-alt mr-2"></i> View Shop Stocks
                  </a>
                  <a
                    href="StoreStaffMain.jsp"
                    class="action-button bg-gray-600 hover:bg-gray-700 text-white px-4 py-2 rounded-lg shadow-md flex items-center"
                  >
                    <i class="fas fa-arrow-left mr-2"></i> Back to Dashboard
                  </a>
                </div>
              </div>
            </div>

            <jsp:include page="common/footer.jsp"></jsp:include>

            <script>
              document.addEventListener("DOMContentLoaded", function () {
                const tabSent = document.getElementById("tab-sent");
                const tabReceived = document.getElementById("tab-received");
                const sentContent = document.getElementById(
                  "sent-requests-content"
                );
                const receivedContent = document.getElementById(
                  "received-requests-content"
                );
                const searchInput = document.getElementById("requestSearch");
                const statusFilter = document.getElementById("statusFilter");
                const resetFilter = document.getElementById("resetFilter");

                tabSent.addEventListener("click", function () {
                  tabSent.classList.add("active");
                  tabReceived.classList.remove("active");
                  sentContent.classList.remove("hidden");
                  receivedContent.classList.add("hidden");
                });

                tabReceived.addEventListener("click", function () {
                  tabReceived.classList.add("active");
                  tabSent.classList.remove("active");
                  receivedContent.classList.remove("hidden");
                  sentContent.classList.add("hidden");
                });

                function filterTable(tableId) {
                  const table = document.getElementById(tableId);
                  if (!table) return;

                  const rows = table.querySelectorAll("tbody tr");
                  const searchQuery = searchInput.value.toLowerCase();
                  const statusQuery = statusFilter.value.toLowerCase();

                  rows.forEach((row) => {
                    if (row.querySelector(".empty-state")) return;

                    const rowText = row.textContent.toLowerCase();
                    const statusText = row.querySelector(".status-badge")
                      ? row
                          .querySelector(".status-badge")
                          .textContent.toLowerCase()
                      : "";

                    const matchesSearch =
                      searchQuery === "" || rowText.includes(searchQuery);
                    const matchesStatus =
                      statusQuery === "all" || statusText === statusQuery;

                    row.style.display =
                      matchesSearch && matchesStatus ? "" : "none";
                  });
                }

                searchInput.addEventListener("keyup", function () {
                  filterTable("sentRequestsTable");
                  filterTable("receivedRequestsTable");
                });

                statusFilter.addEventListener("change", function () {
                  filterTable("sentRequestsTable");
                  filterTable("receivedRequestsTable");
                });

                resetFilter.addEventListener("click", function () {
                  searchInput.value = "";
                  statusFilter.value = "all";
                  filterTable("sentRequestsTable");
                  filterTable("receivedRequestsTable");
                });
              });
            </script>
          </body>
        </html>
      </BorrowRequestBean></BorrowRequestBean
    ></BorrowRequestBean
  ></BorrowRequestBean
>
