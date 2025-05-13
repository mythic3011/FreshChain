<%@ page language="java" contentType="text/html; charset=UTF-8" %>
<%@ page import="ict.bean.StockBean" %>
<%@ page import="java.util.*" %>
<%@ page session="true" %>
<%
    String currentShopId = (String) session.getAttribute("shopId");
    String cityId = (String) request.getAttribute("cityId");
    List<StockBean> stockList = (List<StockBean>) request.getAttribute("stockList");
    if (stockList == null) {
        stockList = new ArrayList<>();
    }

    Map<String, List<StockBean>> groupedByShop = new LinkedHashMap<>();
    for (StockBean s : stockList) {
        if (!s.getLocationId().equals(currentShopId)) {
            groupedByShop.computeIfAbsent(s.getLocationId(), k -> new ArrayList<>()).add(s);
        }
    }

    String borrowResult = request.getParameter("borrowRequest");
    
    // Calculate statistics
    int totalShops = groupedByShop.size();
    int totalItems = stockList.size();
    int totalFruits = 0;
    Set<String> uniqueFruits = new HashSet<>();
    
    for (StockBean s : stockList) {
        uniqueFruits.add(s.getFruitId());
    }
    totalFruits = uniqueFruits.size();
%>
<!DOCTYPE html>
<html>
<head>
    <title>Nearby Shop Inventory | FreshChain</title>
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
            box-shadow: 0 10px 15px -3px rgba(0, 0, 0, 0.1), 0 4px 6px -2px rgba(0, 0, 0, 0.05);
        }
        
        .card-header {
            background: linear-gradient(135deg, #3b82f6, #2563eb);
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
        
        .form-input {
            transition: all 0.3s ease;
        }
        
        .form-input:focus {
            box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.2);
        }
        
        .table-container {
            border-radius: 0.5rem;
            overflow: hidden;
            box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);
        }
        
        .table-header {
            background: linear-gradient(to right, #3b82f6, #2563eb);
            color: white;
        }
        
        .table-row-hover:hover {
            background-color: #f9fafb;
        }
        
        .status-badge {
            padding: 0.25rem 0.75rem;
            border-radius: 9999px;
            font-size: 0.75rem;
            font-weight: 600;
            letter-spacing: 0.025em;
        }
        
        .status-low {
            background-color: #FEE2E2;
            color: #B91C1C;
        }
        
        .status-medium {
            background-color: #FEF3C7;
            color: #92400E;
        }
        
        .status-high {
            background-color: #D1FAE5;
            color: #065F46;
        }
        
        .action-button {
            transition: all 0.2s ease;
        }
        
        .action-button:hover {
            transform: translateY(-1px);
        }
        
        .shop-section {
            transition: all 0.3s ease;
        }
        
        .shop-section:hover {
            box-shadow: 0 10px 15px -3px rgba(0, 0, 0, 0.1), 0 4px 6px -2px rgba(0, 0, 0, 0.05);
        }
        
        .search-input:focus {
            box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.2);
            border-color: #3b82f6;
        }
        
        .borrow-input {
            width: 5rem;
            transition: all 0.3s ease;
        }
        
        .borrow-input:focus {
            width: 6rem;
            box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.2);
        }
        
        .alert {
            animation: fadeIn 0.5s ease-in-out;
        }
        
        @keyframes fadeIn {
            from { opacity: 0; transform: translateY(-10px); }
            to { opacity: 1; transform: translateY(0); }
        }
    </style>
</head>
<body class="bg-gray-50 font-sans min-h-screen flex flex-col">
    <div class="flex-grow">
        <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
            <!-- Page Header -->
            <div class="mb-8">
                <div class="flex flex-col md:flex-row md:justify-between md:items-center">
                    <div>
                        <h1 class="text-3xl font-bold text-gray-900 flex items-center">
                            <i class="fas fa-store-alt mr-3 text-blue-600"></i>
                            Nearby Shop Inventory
                        </h1>
                        <p class="text-gray-500 mt-1">
                            Browse and borrow fruits from other shops in your city
                        </p>
                    </div>
                    <div class="mt-4 md:mt-0">
                        <form method="get" action="viewOtherShopStocks">
                            <button type="submit" 
                                    class="px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 shadow-md transition-all duration-200 flex items-center">
                                <i class="fas fa-sync-alt mr-2"></i> Refresh Stock
                            </button>
                        </form>
                    </div>
                </div>
            </div>
            
            <% if ("success".equals(borrowResult)) { %>
            <div class="bg-green-100 border-l-4 border-green-500 text-green-700 p-4 mb-6 rounded alert" role="alert">
                <div class="flex items-center">
                    <div class="py-1">
                        <i class="fas fa-check-circle mr-2"></i>
                    </div>
                    <div>
                        <p>Your borrow request has been submitted successfully. Check the status in your borrow requests.</p>
                    </div>
                </div>
            </div>
            <% } else if ("fail".equals(borrowResult)) { %>
            <div class="bg-red-100 border-l-4 border-red-500 text-red-700 p-4 mb-6 rounded alert" role="alert">
                <div class="flex items-center">
                    <div class="py-1">
                        <i class="fas fa-exclamation-circle mr-2"></i>
                    </div>
                    <div>
                        <p>Failed to submit borrow request. Please try again.</p>
                    </div>
                </div>
            </div>
            <% } %>
            
            <!-- Shop Information -->
            <div class="bg-white p-6 rounded-xl shadow-md mb-6">
                <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                    <div class="flex items-center">
                        <div class="p-3 rounded-full bg-blue-100 mr-4">
                            <i class="fas fa-store text-blue-500 text-xl"></i>
                        </div>
                        <div>
                            <h3 class="text-gray-500 text-sm uppercase font-semibold">Your Shop ID</h3>
                            <p class="text-xl font-semibold text-gray-800"><%= currentShopId != null ? currentShopId : "N/A" %></p>
                        </div>
                    </div>
                    <div class="flex items-center">
                        <div class="p-3 rounded-full bg-indigo-100 mr-4">
                            <i class="fas fa-map-marker-alt text-indigo-500 text-xl"></i>
                        </div>
                        <div>
                            <h3 class="text-gray-500 text-sm uppercase font-semibold">Your City ID</h3>
                            <p class="text-xl font-semibold text-gray-800"><%= cityId != null ? cityId : "N/A" %></p>
                        </div>
                    </div>
                </div>
            </div>
            
            <!-- Stats Overview -->
            <div class="grid grid-cols-1 md:grid-cols-3 gap-4 mb-8">
                <div class="bg-white shadow-md rounded-xl p-5 stat-card">
                    <div class="flex items-center">
                        <div class="p-3 rounded-full bg-blue-100 mr-4">
                            <i class="fas fa-store-alt text-blue-500 text-xl"></i>
                        </div>
                        <div>
                            <h3 class="text-gray-500 text-sm uppercase font-semibold">Nearby Shops</h3>
                            <p class="text-2xl font-bold text-gray-800">
                                <%= totalShops %>
                            </p>
                        </div>
                    </div>
                </div>
                
                <div class="bg-white shadow-md rounded-xl p-5 stat-card">
                    <div class="flex items-center">
                        <div class="p-3 rounded-full bg-green-100 mr-4">
                            <i class="fas fa-apple-alt text-green-500 text-xl"></i>
                        </div>
                        <div>
                            <h3 class="text-gray-500 text-sm uppercase font-semibold">Fruit Types Available</h3>
                            <p class="text-2xl font-bold text-gray-800">
                                <%= totalFruits %>
                            </p>
                        </div>
                    </div>
                </div>
                
                <div class="bg-white shadow-md rounded-xl p-5 stat-card">
                    <div class="flex items-center">
                        <div class="p-3 rounded-full bg-yellow-100 mr-4">
                            <i class="fas fa-box text-yellow-500 text-xl"></i>
                        </div>
                        <div>
                            <h3 class="text-gray-500 text-sm uppercase font-semibold">Total Stock Items</h3>
                            <p class="text-2xl font-bold text-gray-800">
                                <%= totalItems %>
                            </p>
                        </div>
                    </div>
                </div>
            </div>
            
            <!-- Search Box -->
            <div class="mb-6">
                <div class="relative">
                    <div class="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                        <i class="fas fa-search text-gray-400"></i>
                    </div>
                    <input type="text" id="shopSearch" placeholder="Search for fruits or shop ID..." 
                           class="search-input pl-10 pr-4 py-2 border border-gray-300 rounded-lg focus:outline-none w-full">
                </div>
            </div>

            <% if (groupedByShop.isEmpty()) { %>
                <div class="bg-white p-12 text-center rounded-xl shadow-md">
                    <div class="inline-flex rounded-full bg-blue-100 p-6 mb-4">
                        <i class="fas fa-store-slash text-blue-600 text-4xl"></i>
                    </div>
                    <h3 class="text-xl font-medium text-gray-900 mb-2">No Nearby Shops Found</h3>
                    <p class="text-gray-500 max-w-md mx-auto">
                        There are no other shops in your city with available stock, or all shops may be out of inventory.
                    </p>
                    <div class="mt-6">
                        <a href="StoreStaffMain.jsp" class="inline-flex items-center px-4 py-2 border border-transparent text-sm font-medium rounded-md text-white bg-blue-600 hover:bg-blue-700">
                            <i class="fas fa-arrow-left mr-2"></i> Back to Dashboard
                        </a>
                    </div>
                </div>
            <% } else { %>
                <div id="shopList">
                <% for (Map.Entry<String, List<StockBean>> entry : groupedByShop.entrySet()) {
                    String shopId = entry.getKey();
                    List<StockBean> items = entry.getValue();
                %>
                    <div class="shop-section mb-8 bg-white rounded-xl shadow-md overflow-hidden" data-shop-id="<%= shopId %>">
                        <div class="p-5 card-header flex justify-between items-center">
                            <h2 class="text-xl font-semibold text-white flex items-center">
                                <i class="fas fa-store mr-2"></i> Shop: <%= shopId %>
                            </h2>
                            <span class="bg-white text-blue-600 text-xs px-3 py-1 rounded-full font-medium">
                                <%= items.size() %> Items
                            </span>
                        </div>
                        
                        <div class="overflow-x-auto">
                            <table class="min-w-full divide-y divide-gray-200">
                                <thead class="bg-gray-50">
                                    <tr>
                                        <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                                            Fruit ID
                                        </th>
                                        <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                                            Quantity
                                        </th>
                                        <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                                            Stock Level
                                        </th>
                                        <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                                            Borrow
                                        </th>
                                    </tr>
                                </thead>
                                <tbody class="bg-white divide-y divide-gray-200">
                                <% for (StockBean stock : items) { 
                                    String levelClass = "";
                                    if ("Low".equals(stock.getLevel())) {
                                        levelClass = "status-low";
                                    } else if ("Medium".equals(stock.getLevel())) {
                                        levelClass = "status-medium";
                                    } else if ("High".equals(stock.getLevel())) {
                                        levelClass = "status-high";
                                    }
                                %>
                                    <tr class="table-row-hover">
                                        <td class="px-6 py-4 whitespace-nowrap">
                                            <div class="flex items-center">
                                                <div class="flex-shrink-0 h-8 w-8 bg-green-100 rounded-full flex items-center justify-center">
                                                    <i class="fas fa-apple-alt text-green-600"></i>
                                                </div>
                                                <div class="ml-3">
                                                    <div class="text-sm font-medium text-gray-900"><%= stock.getFruitId() %></div>
                                                </div>
                                            </div>
                                        </td>
                                        <td class="px-6 py-4 whitespace-nowrap">
                                            <div class="text-sm text-gray-900 font-semibold"><%= stock.getQuantity() %></div>
                                            <div class="text-xs text-gray-500">units available</div>
                                        </td>
                                        <td class="px-6 py-4 whitespace-nowrap">
                                            <span class="status-badge <%= levelClass %>">
                                                <%= stock.getLevel() %>
                                            </span>
                                        </td>
                                        <td class="px-6 py-4 whitespace-nowrap">
                                            <form method="post" action="createBorrowRequest" class="flex items-center">
                                                <input type="hidden" name="fromShopId" value="<%= stock.getLocationId() %>"/>
                                                <input type="hidden" name="fruitId" value="<%= stock.getFruitId() %>"/>
                                                <div class="relative mr-2">
                                                    <input type="number" name="quantity" min="1" max="<%= stock.getQuantity() %>" required
                                                       class="borrow-input px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:border-blue-500 focus:ring-1 focus:ring-blue-500" 
                                                       placeholder="Qty">
                                                </div>
                                                <button type="submit" 
                                                        class="action-button px-4 py-2 bg-blue-600 text-white rounded-md hover:bg-blue-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500 flex items-center shadow-sm">
                                                    <i class="fas fa-hand-holding mr-2"></i> Borrow
                                                </button>
                                            </form>
                                        </td>
                                    </tr>
                                <% } %>
                                </tbody>
                            </table>
                        </div>
                    </div>
                <% } %>
                </div>
            <% } %>
            
            <!-- Quick Links -->
            <div class="flex flex-wrap gap-4 mt-8">
                <a href="manageBorrowRequests.jsp" class="action-button bg-indigo-600 hover:bg-indigo-700 text-white px-4 py-2 rounded-lg shadow-md flex items-center">
                    <i class="fas fa-clipboard-list mr-2"></i> View Borrow Requests
                </a>
                <a href="StoreStaffMain.jsp" class="action-button bg-gray-600 hover:bg-gray-700 text-white px-4 py-2 rounded-lg shadow-md flex items-center">
                    <i class="fas fa-arrow-left mr-2"></i> Back to Dashboard
                </a>
            </div>
        </div>
    </div>

    <jsp:include page="common/footer.jsp"></jsp:include>

    <script>
        document.addEventListener('DOMContentLoaded', function() {
            const searchInput = document.getElementById('shopSearch');
            const shopSections = document.querySelectorAll('.shop-section');
            
            if (searchInput) {
                searchInput.addEventListener('keyup', function() {
                    const query = this.value.toLowerCase();
                    
                    shopSections.forEach(function(shop) {
                        const shopId = shop.getAttribute('data-shop-id').toLowerCase();
                        const rows = shop.querySelectorAll('tbody tr');
                        let shopVisible = false;
                        
                        rows.forEach(function(row) {
                            const text = row.textContent.toLowerCase();
                            
                            if (text.includes(query) || shopId.includes(query)) {
                                row.style.display = '';
                                shopVisible = true;
                            } else {
                                row.style.display = 'none';
                            }
                        });
                        
                        shop.style.display = shopVisible ? '' : 'none';
                    });
                });
            }
        });
    </script>
</body>
</html>
