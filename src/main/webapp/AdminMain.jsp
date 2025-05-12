<%-- 
    Document   : adminmain
    Created on : Apr 23, 2025, 4:48:45 PM
    Author     : denys
--%>

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="ict.bean.UserBean" %>
<%
    UserBean user = (UserBean) session.getAttribute("user");
    if (user == null || !"Admin".equals(user.getRole())) {
        response.sendRedirect("login.jsp");
        return;
    }
%>
<!DOCTYPE html>
<html>
<head><title>Admin Dashboard</title></head>
<body>
    <h1>Welcome Admin: <%= user.getUsername() %></h1>
    <p>This is the Admin dashboard</p>
    <form action="login" method="post">
        <input type="hidden" name="action" value="logout">
        <input type="submit" value="Logout">
    </form>
</body>
</html>
