<%-- 
    Document   : login
    Created on : Apr 23, 2025, 3:32:56 PM
    Author     : denys
--%>

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <title>Login</title>
    <style>
        .login-container {
            width: 300px; margin: 100px auto; padding: 20px;
            background: #fff; box-shadow: 0 0 10px rgba(0,0,0,0.1);
            font-family: Arial;
        }
        input { width: 100%; padding: 10px; margin: 5px 0; }
        input[type="submit"] {
            background: #4285f4; color: white; border: none; cursor: pointer;
        }
        .error { color: red; margin-bottom: 10px; }
    </style>
</head>
<body>
<div class="login-container">
    <h2>Login</h2>

    <% if ("true".equals(request.getParameter("failed"))) { %>
        <div class="error">Invalid username or password.</div>
    <% } %>

    <form method="post" action="login">
        <input type="hidden" name="action" value="authenticate">
        <label>Username:</label>
        <input type="text" name="username" required>

        <label>Password:</label>
        <input type="password" name="password" required>

        <input type="submit" value="Login">
    </form>
</div>
</body>
</html>