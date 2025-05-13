<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="ict.bean.StockBean" %>
<%@ page import="java.util.ArrayList" %>
<%@ page import="java.util.HashMap" %>
<%
    String shopId = (String) session.getAttribute("shopId");
    if (shopId == null) {
        response.sendRedirect("login.jsp");
        return;
    }
    ArrayList<StockBean> stocks = (ArrayList<StockBean>) request.getAttribute("stocks");
    StockBean editStock = (StockBean) request.getAttribute("editStock");
    
    // Calculate statistics
    int totalItems = 0;
    int lowStockCount = 0;
    int mediumStockCount = 0;
    int highStockCount = 0;
    
    HashMap<String, Integer> fruitCounts = new HashMap<>();
    
    if (stocks != null) {
        totalItems = stocks.size();
        
        for (StockBean s : stocks) {
            if ("Low".equals(s.getLevel())) {
                lowStockCount++;
            } else if ("Medium".equals(s.getLevel())) {
                mediumStockCount++;
            } else if ("High".equals(s.getLevel())) {
                highStockCount++;
            }
            
            // Count unique fruits
            String fruitId = s.getFruitId();
            fruitCounts.put(fruitId, fruitCounts.getOrDefault(fruitId, 0) + 1);
        }
    }
%>
<!DOCTYPE html>
<html>
<head>
    <title>Store Stock Manager | FreshChain</title>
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
        
        .form-input {
            transition: all 0.3s ease;
        }
        
        .form-input:focus {
            box-shadow: 0 0 0 3px rgba(79, 70, 229, 0.2);
        }
        
        .table-container {
            border-radius: 0.5rem;
            overflow: hidden;
            box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);
        }
        
        .table-header {
            background: linear-gradient(to right, #4f46e5, #6366f1);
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
        
        .search-input:focus {
            box-shadow: 0 0 0 3px rgba(79, 70, 229, 0.2);
            border-color: #4f46e5;
        }
        
        .tooltip {
            position: relative;
        }
        
        .tooltip .tooltip-text {
            visibility: hidden;
            position: absolute;
            z-index: 1;
            bottom: 125%;
            left: 50%;
            transform: translateX(-50%);
            background-color: #1F2937;
            color: white;
            text-align: center;
            padding: 5px 10px;
            border-radius: 6px;
            width: max-content;
            opacity: 0;
            transition: opacity 0.3s;
        }
        
        .tooltip:hover .tooltip-text {
            visibility: visible;
            opacity: 1;
        }
    </style>
</head>
<body class="bg-gray-50 font-sans min-h-screen flex flex-col">
<div class="flex-grow">
    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-6">
        <!-- Page Header -->
        <div class="mb-6">
            <div class="flex flex-col md:flex-row md:justify-between md:items-center">
                <div>
                    <h1 class="text-3xl font-bold text-gray-900 flex items-center">
                        <i class="fas fa-boxes mr-3 text-indigo-600"></i>
                        Store Stock Manager
                    </h1>
                    <p class="text-gray-500 mt-1">
                        Managing inventory for shop <span class="font-semibold"><%= shopId %></span>
                    </p>
                </div>
                <div class="mt-4 md:mt-0 flex space-x-3">
                    <form action="stock" method="get">
                        <button type="submit"
                                class="px-4 py-2 bg-indigo-600 text-white rounded-lg hover:bg-indigo-700 shadow-md transition-all duration-200 flex items-center">
                            <i class="fas fa-sync-alt mr-2"></i> Refresh Stock
                        </button>
                    </form>
                </div>
            </div>
        </div>

        <!-- Quick Stats Cards -->
        <div class="grid grid-cols-1 md:grid-cols-4 gap-4 mb-6">
            <div class="bg-white shadow-md rounded-xl p-5 stat-card">
                <div class="flex items-center">
                    <div class="p-3 rounded-full bg-indigo-100 mr-4">
                        <i class="fas fa-cubes text-indigo-500 text-xl"></i>
                    </div>
                    <div>
                        <h3 class="text-gray-500 text-sm uppercase font-semibold">Total Stock Items</h3>
                        <p class="text-2xl font-bold text-gray-800">
                            <%= totalItems %>
                        </p>
                    </div>
                </div>
            </div>
            
            <div class="bg-white shadow-md rounded-xl p-5 stat-card">
                <div class="flex items-center">
                    <div class="p-3 rounded-full bg-green-100 mr-4">
                        <i class="fas fa-check-circle text-green-500 text-xl"></i>
                    </div>
                    <div>
                        <h3 class="text-gray-500 text-sm uppercase font-semibold">High Stock Level</h3>
                        <p class="text-2xl font-bold text-gray-800">
                            <%= highStockCount %>
                        </p>
                    </div>
                </div>
            </div>
            
            <div class="bg-white shadow-md rounded-xl p-5 stat-card">
                <div class="flex items-center">
                    <div class="p-3 rounded-full bg-yellow-100 mr-4">
                        <i class="fas fa-exclamation-circle text-yellow-500 text-xl"></i>
                    </div>
                    <div>
                        <h3 class="text-gray-500 text-sm uppercase font-semibold">Medium Stock Level</h3>
                        <p class="text-2xl font-bold text-gray-800">
                            <%= mediumStockCount %>
                        </p>
                    </div>
                </div>
            </div>
            
            <div class="bg-white shadow-md rounded-xl p-5 stat-card">
                <div class="flex items-center">
                    <div class="p-3 rounded-full bg-red-100 mr-4">
                        <i class="fas fa-exclamation-triangle text-red-500 text-xl"></i>
                    </div>
                    <div>
                        <h3 class="text-gray-500 text-sm uppercase font-semibold">Low Stock Alert</h3>
                        <p class="text-2xl font-bold text-gray-800">
                            <%= lowStockCount %>
                        </p>
                    </div>
                </div>
            </div>
        </div>
        
        <div class="grid grid-cols-1 lg:grid-cols-3 gap-6">
            <!-- Left Column - Stock Form -->
            <div class="bg-white rounded-xl shadow-lg overflow-hidden dashboard-card">
                <div class="p-5 card-header">
                    <h2 class="text-xl font-semibold text-white flex items-center">
                        <i class="fas <%= (editStock != null) ? "fa-edit" : "fa-plus-circle" %> mr-2"></i> 
                        <%= (editStock != null) ? "Update Stock Item" : "Add New Stock" %>
                    </h2>
                </div>
                <div class="p-6">
                    <form action="stock" method="post" class="space-y-5">
                        <input type="hidden" name="isEdit" value="<%= (editStock != null) ? "true" : "" %>"/>
                        
                        <div>
                            <label for="stockId" class="block text-sm font-medium text-gray-700 mb-1">Stock ID</label>
                            <div class="relative">
                                <div class="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                                    <i class="fas fa-fingerprint text-gray-400"></i>
                                </div>
                                <input type="text" id="stockId" name="stockId" maxlength="5" required
                                       value="<%= (editStock != null) ? editStock.getStockId() : "" %>"
                                       <%= (editStock != null) ? "readonly" : "" %>
                                       class="form-input pl-10 pr-3 py-2 w-full border border-gray-300 rounded-md shadow-sm focus:outline-none focus:border-indigo-500 focus:ring-1 focus:ring-indigo-500"
                                       placeholder="Enter stock ID (e.g. S0001)"/>
                            </div>
                            <% if (editStock == null) { %>
                            <p class="text-xs text-gray-500 mt-1">
                                <i class="fas fa-info-circle mr-1"></i> 
                                Use a unique identifier up to 5 characters
                            </p>
                            <% } %>
                        </div>
                        
                        <div>
                            <label for="fruitId" class="block text-sm font-medium text-gray-700 mb-1">Fruit ID</label>
                            <div class="relative">
                                <div class="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                                    <i class="fas fa-apple-alt text-gray-400"></i>
                                </div>
                                <input type="text" id="fruitId" name="fruitId" maxlength="5" required
                                       value="<%= (editStock != null) ? editStock.getFruitId() : "" %>"
                                       class="form-input pl-10 pr-3 py-2 w-full border border-gray-300 rounded-md shadow-sm focus:outline-none focus:border-indigo-500 focus:ring-1 focus:ring-indigo-500"
                                       placeholder="Enter fruit ID (e.g. F0001)"/>
                            </div>
                        </div>
                        
                        <div>
                            <label for="quantity" class="block text-sm font-medium text-gray-700 mb-1">Quantity</label>
                            <div class="relative">
                                <div class="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                                    <i class="fas fa-boxes text-gray-400"></i>
                                </div>
                                <input type="number" id="quantity" name="quantity" min="0" required
                                       value="<%= (editStock != null) ? editStock.getQuantity() : "" %>"
                                       class="form-input pl-10 pr-3 py-2 w-full border border-gray-300 rounded-md shadow-sm focus:outline-none focus:border-indigo-500 focus:ring-1 focus:ring-indigo-500"
                                       placeholder="Enter quantity"/>
                            </div>
                            <p class="text-xs text-gray-500 mt-1">
                                <i class="fas fa-info-circle mr-1"></i> 
                                Stock level will be automatically calculated based on quantity
                            </p>
                        </div>
                        
                        <div>
                            <button type="submit"
                                    class="w-full bg-indigo-600 text-white py-2 px-4 rounded-md font-medium hover:bg-indigo-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-indigo-500 shadow-sm flex items-center justify-center">
                                <i class="fas <%= (editStock != null) ? "fa-save" : "fa-plus" %> mr-2"></i>
                                <%= (editStock != null) ? "Update Stock" : "Add Stock" %>
                            </button>
                        </div>
                    </form>

                    <% if (editStock != null) { %>
                    <div class="mt-4 flex items-center justify-center">
                        <a href="stock" class="text-sm text-indigo-600 hover:text-indigo-800">
                            <i class="fas fa-arrow-left mr-1"></i> Cancel editing and add new stock
                        </a>
                    </div>
                    <% } %>
                </div>
            </div>
            
            <!-- Right Column - Stock Inventory -->
            <div class="lg:col-span-2">
                <div class="bg-white rounded-xl shadow-lg overflow-hidden dashboard-card mb-6">
                    <div class="p-5 card-header flex justify-between items-center">
                        <h2 class="text-xl font-semibold text-white flex items-center">
                            <i class="fas fa-layer-group mr-2"></i> Current Inventory
                        </h2>
                        <span class="bg-white text-indigo-600 text-xs px-3 py-1 rounded-full font-medium">
                            <%= totalItems %> Items
                        </span>
                    </div>
                    
                    <div class="p-4 border-b">
                        <div class="relative">
                            <div class="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                                <i class="fas fa-search text-gray-400"></i>
                            </div>
                            <input type="text" id="stockSearch" placeholder="Search by stock ID or fruit ID..." 
                                   class="search-input pl-10 pr-4 py-2 border border-gray-300 rounded-lg focus:outline-none w-full">
                        </div>
                    </div>
                    
                    <div class="overflow-x-auto">
                        <% if (stocks == null || stocks.isEmpty()) { %>
                        <div class="p-12 text-center">
                            <div class="inline-flex rounded-full bg-indigo-100 p-6 mb-4">
                                <i class="fas fa-box-open text-indigo-600 text-4xl"></i>
                            </div>
                            <h3 class="text-xl font-medium text-gray-900">No stock items found</h3>
                            <p class="mt-2 text-gray-500">Get started by adding your first stock item.</p>
                            <div class="mt-6">
                                <span class="inline-flex rounded-md shadow-sm">
                                    <a href="#" onclick="document.getElementById('stockId').focus(); return false;" 
                                       class="inline-flex items-center px-4 py-2 border border-transparent text-sm font-medium rounded-md text-white bg-indigo-600 hover:bg-indigo-700">
                                        <i class="fas fa-plus mr-2"></i> Add First Stock Item
                                    </a>
                                </span>
                            </div>
                        </div>
                        <% } else { %>
                        <table class="min-w-full divide-y divide-gray-200" id="stockTable">
                            <thead class="bg-gray-50">
                            <tr>
                                <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                                    Stock ID
                                </th>
                                <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                                    Fruit ID
                                </th>
                                <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                                    Quantity
                                </th>
                                <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                                    Level
                                </th>
                                <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                                    Actions
                                </th>
                            </tr>
                            </thead>
                            <tbody class="bg-white divide-y divide-gray-200">
                            <% for (StockBean s : stocks) { 
                                String levelClass = "";
                                if ("Low".equals(s.getLevel())) {
                                    levelClass = "status-low";
                                } else if ("Medium".equals(s.getLevel())) {
                                    levelClass = "status-medium";
                                } else if ("High".equals(s.getLevel())) {
                                    levelClass = "status-high";
                                }
                            %>
                            <tr class="table-row-hover">
                                <td class="px-6 py-4 whitespace-nowrap">
                                    <div class="flex items-center">
                                        <div class="flex-shrink-0 h-8 w-8 bg-indigo-100 rounded-full flex items-center justify-center">
                                            <i class="fas fa-cube text-indigo-600"></i>
                                        </div>
                                        <div class="ml-3">
                                            <div class="text-sm font-medium text-gray-900"><%= s.getStockId() %></div>
                                        </div>
                                    </div>
                                </td>
                                <td class="px-6 py-4 whitespace-nowrap">
                                    <div class="flex items-center">
                                        <i class="fas fa-apple-alt text-gray-400 mr-2"></i>
                                        <span class="text-sm text-gray-900"><%= s.getFruitId() %></span>
                                    </div>
                                </td>
                                <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-700">
                                    <div class="tooltip">
                                        <%= s.getQuantity() %>
                                        <span class="tooltip-text">Current stock quantity</span>
                                    </div>
                                </td>
                                <td class="px-6 py-4 whitespace-nowrap">
                                    <span class="status-badge <%= levelClass %>">
                                        <%= s.getLevel() %>
                                    </span>
                                </td>
                                <td class="px-6 py-4 whitespace-nowrap text-sm font-medium">
                                    <div class="flex space-x-2">
                                        <a href="stock?action=edit&stockId=<%= s.getStockId() %>" 
                                           class="action-button text-indigo-600 hover:text-indigo-900 flex items-center">
                                            <i class="fas fa-edit mr-1"></i> Edit
                                        </a>
                                        <a href="#" onclick="confirmDelete('<%= s.getStockId() %>'); return false;"
                                           class="action-button text-red-600 hover:text-red-900 flex items-center">
                                            <i class="fas fa-trash-alt mr-1"></i> Delete
                                        </a>
                                    </div>
                                </td>
                            </tr>
                            <% } %>
                            </tbody>
                        </table>
                        <% } %>
                    </div>
                </div>
                
                <!-- Quick Links -->
                <div class="flex flex-wrap gap-4">
                    <a href="viewOtherShopStocks.jsp" class="action-button bg-blue-600 hover:bg-blue-700 text-white px-4 py-2 rounded-lg shadow-md flex items-center">
                        <i class="fas fa-store-alt mr-2"></i> View Other Shops
                    </a>
                    <a href="borrowFruit.jsp" class="action-button bg-green-600 hover:bg-green-700 text-white px-4 py-2 rounded-lg shadow-md flex items-center">
                        <i class="fas fa-hand-holding mr-2"></i> Borrow Fruits
                    </a>
                    <a href="StoreStaffMain.jsp" class="action-button bg-gray-600 hover:bg-gray-700 text-white px-4 py-2 rounded-lg shadow-md flex items-center">
                        <i class="fas fa-arrow-left mr-2"></i> Back to Dashboard
                    </a>
                </div>
            </div>
        </div>
    </div>
</div>

<jsp:include page="common/footer.jsp"></jsp:include>

<script>
    document.addEventListener('DOMContentLoaded', function() {
        const searchInput = document.getElementById('stockSearch');
        const table = document.getElementById('stockTable');
        
        if (searchInput && table) {
            searchInput.addEventListener('keyup', function() {
                const query = this.value.toLowerCase();
                const rows = table.getElementsByTagName('tr');
                
                for (let i = 1; i < rows.length; i++) {
                    const row = rows[i];
                    const text = row.textContent.toLowerCase();
                    
                    if (text.indexOf(query) > -1) {
                        row.style.display = '';
                    } else {
                        row.style.display = 'none';
                    }
                }
            });
        }
    });
    
    function confirmDelete(stockId) {
        if (confirm('Are you sure you want to delete stock item ' + stockId + '?')) {
            window.location.href = 'stock?action=delete&stockId=' + stockId;
        }
    }
</script>
</body>
</html>
