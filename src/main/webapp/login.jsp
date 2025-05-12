<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <title>Login | FreshChain</title>
    <meta charset="UTF-8"/>
    <jsp:include page="common/header.jsp"></jsp:include>
    <style>
        .bg-login-image {
            background-image: url("img/loginBg.jpg");
            background-size: cover;
            background-position: center;
            background-repeat: no-repeat;
        }

        .login-card {
            background-color: rgba(255, 255, 255, 0.95);
            backdrop-filter: blur(5px);
        }
    </style>
</head>
<body
        class="bg-login-image flex justify-center items-center min-h-screen p-4"
>
<div
        class="bg-white rounded-xl shadow-xl w-full max-w-md overflow-hidden login-card"
>
    <div class="bg-gradient-to-r from-green-500 to-blue-600 p-6 text-center">
        <div class="flex justify-center mb-3">
            <i class="fas fa-leaf text-white text-4xl"></i>
        </div>
        <h1 class="text-3xl font-bold text-white">System Login</h1>
        <p class="text-blue-100 mt-2">Supply Chain Management System</p>
    </div>
    <div class="p-8">
        <% if (request.getAttribute("errorMessage") != null) { %>
        <div
                class="bg-red-100 border-l-4 border-red-500 text-red-700 p-4 mb-6"
                role="alert"
        >
            <p><%= request.getAttribute("errorMessage") %>
            </p>
        </div>
        <% } %> <% if (request.getAttribute("successMessage") != null) { %>
        <div
                class="bg-green-100 border-l-4 border-green-500 text-green-700 p-4 mb-6"
                role="alert"
        >
            <p><%= request.getAttribute("successMessage") %>
            </p>
        </div>
        <% } else if ("true".equals(request.getParameter("failed"))) { %>
        <div
                class="bg-red-100 border-l-4 border-red-500 text-red-700 p-4 mb-6"
                role="alert"
        >
            <p>Invalid username or password.</p>
        </div>
        <% } %>

        <form action="login" method="post" class="space-y-5">
            <input type="hidden" name="action" value="authenticate"/>
            <div>
                <label
                        for="username"
                        class="block text-sm font-medium text-gray-700 mb-1"
                >Username</label
                >
                <div class="relative">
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
                <div class="relative">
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
                    class="w-full bg-gradient-to-r from-blue-600 to-blue-700 text-white py-3 px-4 rounded-lg
            hover:from-blue-700 hover:to-blue-800 focus:outline-none focus:ring-2 focus:ring-blue-500
            focus:ring-opacity-50 transition-all font-medium"
            >
                <i class="fas fa-sign-in-alt mr-2"></i> Sign In
            </button>
        </form>
    </div>

    <div class="bg-gray-50 px-8 py-4 border-t border-gray-100 text-center">
        <p class="text-gray-500 text-sm">FreshChain © 2025</p>
    </div>
</div>
</body>
</html>
