<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page
        import="ict.bean.UserBean" %>
<% UserBean user = (UserBean)
        session.getAttribute("user");
    if (user == null ||
            !"Admin".equals(user.getRole())) {
        response.sendRedirect("login.jsp");
        return;
    }
%>
<!DOCTYPE html>
<html>
<head>
    <title>Admin Dashboard</title>
    <jsp:include page="common/header.jsp"></jsp:include>
</head>
<body class="bg-gray-100 font-sans min-h-screen flex flex-col">
<div class="container mx-auto px-4 py-8 flex-grow">
    <h1 class="text-3xl font-bold mb-4 text-center">
        Welcome Admin: <%= user.getUsername() %>
    </h1>
    <p class="text-gray-600 mb-6 text-center">This is the Admin dashboard</p>
    <div class="bg-white p-6 rounded-lg shadow-md max-w-md mx-auto">
        <h2 class="text-xl font-semibold mb-4 text-gray-800">Quick Actions</h2>
        <ul class="space-y-2">
            <li>
                <a
                        href="adminFruit"
                        class="block w-full text-left px-4 py-2 bg-blue-50 text-blue-700 rounded hover:bg-blue-100"
                ><i class="fas fa-apple-alt mr-2"></i>Manage Fruits</a
                >
            </li>
            <li>
                <a
                        href="shop"
                        class="block w-full text-left px-4 py-2 bg-blue-50 text-blue-700 rounded hover:bg-blue-100"
                ><i class="fas fa-store mr-2"></i>Shop Management</a
                >
            </li>
            <li>
                <a
                        href="warehouse"
                        class="block w-full text-left px-4 py-2 bg-blue-50 text-blue-700 rounded hover:bg-blue-100"
                ><i class="fas fa-warehouse mr-2"></i>Warehouse Management</a
                >
            </li>
            <li>
                <a
                        href="userManagement.jsp"
                        class="block w-full text-left px-4 py-2 bg-blue-50 text-blue-700 rounded hover:bg-blue-100"
                ><i class="fas fa-users mr-2"></i>User Management</a
                >
            </li>
            <li>
                <a
                        href="report.jsp"
                        class="block w-full text-left px-4 py-2 bg-blue-50 text-blue-700 rounded hover:bg-blue-100"
                ><i class="fas fa-chart-bar mr-2"></i>Reports & Analytics</a
                >
            </li>
        </ul>
        <form action="login" method="post" class="mt-6 text-center">
            <input type="hidden" name="action" value="logout"/>
            <input
                    type="submit"
                    value="Logout"
                    class="px-6 py-2 bg-red-600 text-white rounded hover:bg-red-700 cursor-pointer"
            />
        </form>
    </div>
</div>
<jsp:include page="common/footer.jsp"></jsp:include>
</body>
</html>
