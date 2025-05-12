<%-- 
    Document   : StoreStaffMain
    Created on : Apr 23, 2025, 4:49:25 PM
    Author     : denys
--%>

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="ict.bean.UserBean" %>
<%@ taglib prefix="t" uri="http://example.com/store-tags" %>

<jsp:useBean id="user" class="ict.bean.UserBean" scope="session" />

<%
    if (user == null || !"StoreStaff".equals(user.getRole())) {
        response.sendRedirect("login.jsp");
        return;
    }

    session.setAttribute("shopId", user.getStore_id());
%>

<!DOCTYPE html>
<html>
<head>
    <title>Store Staff Dashboard</title>
    <style>
        body {
            margin: 0;
            padding: 0;
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            background: linear-gradient(135deg, #74ebd5, #ACB6E5);
            display: flex;
            justify-content: center;
            align-items: center;
            min-height: 100vh;
        }

        .container {
            background: white;
            padding: 40px;
            border-radius: 15px;
            box-shadow: 0 10px 30px rgba(0, 0, 0, 0.1);
            max-width: 600px;
            width: 90%;
        }

        h1 {
            font-size: 28px;
            color: #333;
            margin-bottom: 10px;
        }

        p {
            font-size: 16px;
            margin-bottom: 30px;
            color: #666;
        }

        .dashboard {
            margin-top: 20px;
        }

        .link-button {
            display: block;
            width: 93%;
            margin: 10px 0;
            padding: 12px 20px;
            background-color: #007BFF;
            color: white;
            text-decoration: none;
            border: none;
            border-radius: 8px;
            text-align: center;
            font-weight: 500;
            transition: background-color 0.3s ease, transform 0.2s;
        }

        .link-button:hover {
            background-color: #0056b3;
            transform: translateY(-2px);
        }

        .logout-form {
            margin-top: 30px;
            text-align: center;
        }

        .logout-form input[type="submit"] {
            background-color: #dc3545;
            color: white;
            padding: 10px 25px;
            border: none;
            border-radius: 6px;
            cursor: pointer;
            font-size: 14px;
            transition: background-color 0.3s ease;
        }

        .logout-form input[type="submit"]:hover {
            background-color: #c82333;
        }
    </style>
</head>
<body>

    <div class="container">
        <h1>Welcome, <%= user.getUsername() %> 👋</h1>
        <p>You're logged in as store staff of <strong>Store #<%= user.getStore_id() %></strong>.</p>

        <!-- Display dashboard from custom tag -->
        <t:storeDashboard />

        <form class="logout-form" action="login" method="post">
            <input type="hidden" name="action" value="logout">
            <input type="submit" value="Logout">
        </form>
    </div>

</body>
</html>