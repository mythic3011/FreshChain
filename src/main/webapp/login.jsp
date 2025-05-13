<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
  <head>
    <title>Login | FreshChain</title>
    <meta charset="UTF-8" />
    <jsp:include page="common/header.jsp"></jsp:include>
    <style>
      .bg-login-image {
        background-image: url("img/loginBg.jpg");
        background-size: cover;
        background-position: center;
        background-repeat: no-repeat;
        position: relative;
      }

      .bg-login-image::before {
        content: "";
        position: absolute;
        top: 0;
        left: 0;
        right: 0;
        bottom: 0;
        background: linear-gradient(
          135deg,
          rgba(59, 130, 246, 0.7),
          rgba(16, 185, 129, 0.7)
        );
        z-index: 1;
      }

      .login-container {
        position: relative;
        z-index: 2;
      }

      .login-card {
        background-color: rgba(255, 255, 255, 0.97);
        backdrop-filter: blur(10px);
        box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.25);
        transition: all 0.3s ease;
      }

      .login-header {
        background: linear-gradient(135deg, #3b82f6, #10b981);
      }

      .role-card {
        cursor: pointer;
        transition: all 0.2s ease;
        border: 2px solid transparent;
      }

      .role-card:hover {
        transform: translateY(-5px);
      }

      .role-card.admin {
        background: linear-gradient(135deg, #f9fafb, #e5edff);
      }

      .role-card.store {
        background: linear-gradient(135deg, #f9fafb, #e5fff0);
      }

      .role-card.warehouse {
        background: linear-gradient(135deg, #f9fafb, #fff5e5);
      }

      .role-card.selected {
        border-color: #3b82f6;
        box-shadow: 0 10px 15px -3px rgba(59, 130, 246, 0.3);
      }

      @keyframes fadeIn {
        from {
          opacity: 0;
          transform: translateY(10px);
        }
        to {
          opacity: 1;
          transform: translateY(0);
        }
      }

      .alert {
        animation: fadeIn 0.3s ease-out;
      }

      .input-focus-effect {
        position: relative;
        overflow: hidden;
      }

      .input-focus-effect::after {
        content: "";
        position: absolute;
        bottom: 0;
        left: 0;
        width: 0;
        height: 2px;
        background-color: #3b82f6;
        transition: width 0.3s ease;
      }

      .input-focus-effect:focus-within::after {
        width: 100%;
      }

      .roles-container {
        display: flex;
        overflow-x: auto;
        padding: 10px 5px;
        scroll-behavior: smooth;
        -ms-overflow-style: none;
        scrollbar-width: none;
      }

      .roles-container::-webkit-scrollbar {
        display: none;
      }
    </style>
  </head>
  <body
    class="bg-login-image flex justify-center items-center min-h-screen p-4"
  >
    <div class="login-container flex flex-col items-center w-full max-w-xl">
      <div class="mb-6 text-center">
        <div
          class="flex items-center justify-center p-3 bg-white bg-opacity-90 rounded-full mb-4 shadow-lg"
        >
          <i class="fas fa-leaf text-green-500 text-3xl"></i>
        </div>
        <h1 class="text-4xl font-bold text-white text-shadow mb-2">
          FreshChain
        </h1>
        <p class="text-white text-shadow text-lg">
          Supply Chain Management System
        </p>
      </div>

      <div class="bg-white rounded-xl overflow-hidden login-card w-full">
        <div class="login-header p-6 text-center">
          <h2 class="text-2xl font-bold text-white">Sign In</h2>
          <p class="text-blue-100 mt-1">Access your dashboard</p>
        </div>

        <div class="p-8">
          <% if (request.getAttribute("errorMessage") != null) { %>
          <div
            class="bg-red-100 border-l-4 border-red-500 text-red-700 p-4 mb-6 rounded alert flex items-center"
            role="alert"
          >
            <i class="fas fa-exclamation-circle mr-3 text-red-500"></i>
            <p><%= request.getAttribute("errorMessage") %></p>
          </div>
          <% } %> <% if (request.getAttribute("successMessage") != null) { %>
          <div
            class="bg-green-100 border-l-4 border-green-500 text-green-700 p-4 mb-6 rounded alert flex items-center"
            role="alert"
          >
            <i class="fas fa-check-circle mr-3 text-green-500"></i>
            <p><%= request.getAttribute("successMessage") %></p>
          </div>
          <% } else if ("true".equals(request.getParameter("failed"))) { %>
          <div
            class="bg-red-100 border-l-4 border-red-500 text-red-700 p-4 mb-6 rounded alert flex items-center"
            role="alert"
          >
            <i class="fas fa-exclamation-circle mr-3 text-red-500"></i>
            <p>Invalid username or password.</p>
          </div>
          <% } %>

          <!-- Role Selector Cards -->
          <div class="mb-6">
            <label class="block text-sm font-medium text-gray-700 mb-2"
              >Select your role:</label
            >
            <div class="roles-container">
              <div
                class="role-card admin w-1/3 p-4 rounded-lg text-center mx-1 flex-shrink-0"
                onclick="selectRole('Admin')"
              >
                <div
                  class="bg-blue-100 rounded-full w-12 h-12 flex items-center justify-center mx-auto mb-2"
                >
                  <i class="fas fa-user-shield text-blue-600 text-xl"></i>
                </div>
                <h3 class="text-sm font-medium text-gray-800">Admin</h3>
                <p class="text-xs text-gray-500 mt-1">System Management</p>
              </div>

              <div
                class="role-card store w-1/3 p-4 rounded-lg text-center mx-1 flex-shrink-0"
                onclick="selectRole('StoreStaff')"
              >
                <div
                  class="bg-green-100 rounded-full w-12 h-12 flex items-center justify-center mx-auto mb-2"
                >
                  <i class="fas fa-store text-green-600 text-xl"></i>
                </div>
                <h3 class="text-sm font-medium text-gray-800">Store Staff</h3>
                <p class="text-xs text-gray-500 mt-1">Manage Store</p>
              </div>

              <div
                class="role-card warehouse w-1/3 p-4 rounded-lg text-center mx-1 flex-shrink-0"
                onclick="selectRole('WarehouseStaff')"
              >
                <div
                  class="bg-yellow-100 rounded-full w-12 h-12 flex items-center justify-center mx-auto mb-2"
                >
                  <i class="fas fa-warehouse text-yellow-600 text-xl"></i>
                </div>
                <h3 class="text-sm font-medium text-gray-800">
                  Warehouse Staff
                </h3>
                <p class="text-xs text-gray-500 mt-1">Stock Management</p>
              </div>
            </div>
            <input type="hidden" id="selectedRole" value="" />
          </div>

          <form action="login" method="post" class="space-y-5">
            <input type="hidden" name="action" value="authenticate" />

            <div>
              <label
                for="username"
                class="block text-sm font-medium text-gray-700 mb-1"
                >Username</label
              >
              <div class="relative input-focus-effect">
                <span
                  class="absolute inset-y-0 left-0 flex items-center pl-3 text-gray-500"
                >
                  <i class="fas fa-user"></i>
                </span>
                <input
                  type="text"
                  id="username"
                  name="username"
                  required
                  placeholder="Enter your username"
                  class="pl-10 w-full px-4 py-3 rounded-lg border border-gray-300 focus:ring-2 focus:ring-blue-500 focus:border-transparent outline-none transition-all"
                />
              </div>
            </div>

            <div>
              <label
                for="password"
                class="block text-sm font-medium text-gray-700 mb-1"
                >Password</label
              >
              <div class="relative input-focus-effect">
                <span
                  class="absolute inset-y-0 left-0 flex items-center pl-3 text-gray-500"
                >
                  <i class="fas fa-lock"></i>
                </span>
                <input
                  type="password"
                  id="password"
                  name="password"
                  required
                  placeholder="Enter your password"
                  class="pl-10 w-full px-4 py-3 rounded-lg border border-gray-300 focus:ring-2 focus:ring-blue-500 focus:border-transparent outline-none transition-all"
                />
                <span
                  class="absolute inset-y-0 right-0 flex items-center pr-3 cursor-pointer"
                  onclick="togglePassword()"
                >
                  <i
                    id="passwordToggleIcon"
                    class="fas fa-eye-slash text-gray-400 hover:text-gray-600"
                  ></i>
                </span>
              </div>
            </div>

            <div class="flex items-center justify-between">
              <div class="flex items-center">
                <input
                  id="remember"
                  name="remember"
                  type="checkbox"
                  class="h-4 w-4 text-blue-600 focus:ring-blue-500 border-gray-300 rounded"
                />
                <label for="remember" class="ml-2 block text-sm text-gray-700"
                  >Remember me</label
                >
              </div>

              <a href="#" class="text-sm text-blue-600 hover:underline"
                >Forgot password?</a
              >
            </div>

            <button
              type="submit"
              id="loginButton"
              class="w-full bg-gradient-to-r from-blue-600 to-blue-700 text-white py-3 px-4 rounded-lg hover:from-blue-700 hover:to-blue-800 focus:outline-none focus:ring-2 focus:ring-blue-500 focus:ring-opacity-50 transition-all font-medium"
            >
              <i class="fas fa-sign-in-alt mr-2"></i> Sign In
            </button>
          </form>
        </div>

        <div class="border-t border-gray-200">
          <div class="grid grid-cols-3 divide-x divide-gray-200">
            <a
              href="#"
              class="text-center py-3 text-sm text-gray-600 hover:bg-gray-50 transition-all"
            >
              <i class="fas fa-shield-alt text-gray-400 mr-1"></i> Security
            </a>
            <a
              href="#"
              class="text-center py-3 text-sm text-gray-600 hover:bg-gray-50 transition-all"
            >
              <i class="fas fa-question-circle text-gray-400 mr-1"></i> Help
            </a>
            <a
              href="#"
              class="text-center py-3 text-sm text-gray-600 hover:bg-gray-50 transition-all"
            >
              <i class="fas fa-info-circle text-gray-400 mr-1"></i> About
            </a>
          </div>
        </div>
      </div>

      <div class="mt-6 text-center">
        <p class="text-white text-shadow-sm">
          FreshChain © 2025 | All Rights Reserved
        </p>
      </div>
    </div>

    <script>
      function selectRole(role) {
        document.getElementById("selectedRole").value = role;

        document.querySelectorAll(".role-card").forEach((card) => {
          card.classList.remove("selected");
        });

        if (role === "Admin") {
          document.querySelector(".role-card.admin").classList.add("selected");
          document.getElementById("loginButton").className =
            "w-full bg-gradient-to-r from-blue-600 to-blue-800 text-white py-3 px-4 rounded-lg hover:shadow-lg focus:outline-none focus:ring-2 focus:ring-blue-500 focus:ring-opacity-50 transition-all font-medium";
          document.getElementById("username").placeholder = "Admin username";
        } else if (role === "StoreStaff") {
          document.querySelector(".role-card.store").classList.add("selected");
          document.getElementById("loginButton").className =
            "w-full bg-gradient-to-r from-green-600 to-green-800 text-white py-3 px-4 rounded-lg hover:shadow-lg focus:outline-none focus:ring-2 focus:ring-green-500 focus:ring-opacity-50 transition-all font-medium";
          document.getElementById("username").placeholder =
            "Store staff username";
        } else if (role === "WarehouseStaff") {
          document
            .querySelector(".role-card.warehouse")
            .classList.add("selected");
          document.getElementById("loginButton").className =
            "w-full bg-gradient-to-r from-yellow-600 to-yellow-700 text-white py-3 px-4 rounded-lg hover:shadow-lg focus:outline-none focus:ring-2 focus:ring-yellow-500 focus:ring-opacity-50 transition-all font-medium";
          document.getElementById("username").placeholder =
            "Warehouse staff username";
        }
      }

      function togglePassword() {
        const passwordInput = document.getElementById("password");
        const icon = document.getElementById("passwordToggleIcon");

        if (passwordInput.type === "password") {
          passwordInput.type = "text";
          icon.classList.replace("fa-eye-slash", "fa-eye");
        } else {
          passwordInput.type = "password";
          icon.classList.replace("fa-eye", "fa-eye-slash");
        }
      }
    </script>
  </body>
</html>
