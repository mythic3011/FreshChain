<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@
        page import="ict.bean.UserBean" %>
<%@ taglib prefix="t"
           uri="http://example.com/store-tags" %>

<jsp:useBean id="user" class="ict.bean.UserBean" scope="session"/>

<% if (user == null || !"StoreStaff".equals(user.getRole())) {
    response.sendRedirect("login.jsp");
    return;
}
    session.setAttribute("shopId",
            user.getStore_id()); %>

<!DOCTYPE html>
<html>
<head>
    <title>Store Staff Dashboard</title>
    <jsp:include page="common/header.jsp"></jsp:include>
</head>
<body class="bg-gray-100 font-sans min-h-screen flex flex-col">
<div class="container mx-auto px-4 py-8 flex-grow">
    <h1 class="text-3xl font-bold mb-4 text-center">
        Welcome, <%= user.getUsername() %> 👋
    </h1>
    <p class="text-gray-600 mb-6 text-center">
        You're logged in as store staff of
        <strong>Store #<%= user.getStore_id() %>
        </strong>.
    </p>

    <!-- Display dashboard from custom tag -->
    <div class="bg-white p-6 rounded-lg shadow-md max-w-2xl mx-auto">
        <h2 class="text-xl font-semibold mb-4 text-gray-800">
            Store Dashboard
        </h2>
        <t:storeDashboard/>
    </div>

    <form
            class="logout-form mt-8 max-w-md mx-auto text-center"
            action="login"
            method="post"
    >
        <input type="hidden" name="action" value="logout"/>
        <input
                type="submit"
                value="Logout"
                class="px-6 py-2 bg-red-600 text-white rounded hover:bg-red-700 cursor-pointer"
        />
    </form>
</div>

<jsp:include page="common/footer.jsp"></jsp:include>
</body>
</html>
