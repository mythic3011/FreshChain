<%-- 
    Document   : main
    Created on : Apr 23, 2025, 3:58:49 PM
    Author     : denys
--%>

<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="ict.bean.UserBean" %>
<%
    UserBean user = (UserBean) session.getAttribute("user");
    if (user == null) {
        response.sendRedirect("login");
        return;
    }
%>
<!DOCTYPE html>
<html>
<head><title>Main Page</title></head>
<body>
    <h1>Welcome, <%= user.getUsername() %>!</h1>
    <p>Role: <%= user.getRole() %></p>
    <form action="login" method="post">
        <input type="hidden" name="action" value="logout">
        <input type="submit" value="Logout">
    </form>
</body>
</html>