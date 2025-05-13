<%@ page contentType="text/html;charset=UTF-8" language="java" %>

</div> <!-- Close the page-transition div from header.jsp -->

<footer class="bg-gray-800 text-white py-8 mt-10">
    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div class="grid grid-cols-1 md:grid-cols-3 gap-8">
            <!-- Logo and Description -->
            <div>
                <h2 class="font-bold text-2xl flex items-center">
                    <i class="fas fa-leaf text-green-400 mr-2"></i> FreshChain
                </h2>
                <p class="text-gray-400 mt-2">
                    A modern supply chain management system for efficient tracking and distribution of fresh produce.
                </p>
            </div>
            
            <!-- Quick Links -->
            <div>
                <h3 class="font-semibold text-lg border-b border-gray-600 pb-2 mb-3">Quick Links</h3>
                <ul class="space-y-2">
                    <li>
                        <a href="${pageContext.request.contextPath}/main.jsp" class="text-gray-400 hover:text-white transition-colors duration-200">
                            <i class="fas fa-home mr-2"></i> Dashboard
                        </a>
                    </li>
                    <li>
                        <a href="${pageContext.request.contextPath}/country" class="text-gray-400 hover:text-white transition-colors duration-200">
                            <i class="fas fa-globe mr-2"></i> Countries
                        </a>
                    </li>
                    <li>
                        <a href="${pageContext.request.contextPath}/city" class="text-gray-400 hover:text-white transition-colors duration-200">
                            <i class="fas fa-city mr-2"></i> Cities
                        </a>
                    </li>
                    <li>
                        <a href="${pageContext.request.contextPath}/storeStock.jsp" class="text-gray-400 hover:text-white transition-colors duration-200">
                            <i class="fas fa-store mr-2"></i> Store Inventory
                        </a>
                    </li>
                </ul>
            </div>
            
            <!-- Contact Info -->
            <div>
                <h3 class="font-semibold text-lg border-b border-gray-600 pb-2 mb-3">Contact</h3>
                <ul class="space-y-2 text-gray-400">
                    <li class="flex items-center">
                        <i class="fas fa-envelope mr-2 w-5 text-center"></i> support@freshchain.com
                    </li>
                    <li class="flex items-center">
                        <i class="fas fa-phone mr-2 w-5 text-center"></i> +852 1234 5678
                    </li>
                    <li class="flex items-center">
                        <i class="fas fa-map-marker-alt mr-2 w-5 text-center"></i> Hong Kong
                    </li>
                </ul>
                <div class="mt-4 flex space-x-4">
                    <a href="#" class="text-gray-400 hover:text-white transition-colors duration-200">
                        <i class="fab fa-facebook fa-lg"></i>
                    </a>
                    <a href="#" class="text-gray-400 hover:text-white transition-colors duration-200">
                        <i class="fab fa-twitter fa-lg"></i>
                    </a>
                    <a href="#" class="text-gray-400 hover:text-white transition-colors duration-200">
                        <i class="fab fa-linkedin fa-lg"></i>
                    </a>
                </div>
            </div>
        </div>
        
        <!-- Copyright -->
        <div class="border-t border-gray-700 mt-8 pt-6 text-center">
            <p class="text-gray-400">
                &copy; 2025 FreshChain. All rights reserved.
            </p>
            <div class="flex justify-center mt-2 text-sm text-gray-500 space-x-6">
                <a href="#" class="hover:text-gray-400">Privacy Policy</a>
                <a href="#" class="hover:text-gray-400">Terms of Service</a>
                <a href="#" class="hover:text-gray-400">Contact Us</a>
            </div>
        </div>
    </div>
</footer>
