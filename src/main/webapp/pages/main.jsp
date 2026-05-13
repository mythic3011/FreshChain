<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page
        import="ict.bean.UserBean" %>
<% UserBean user = (UserBean)
        session.getAttribute("user");
    if (user == null) {
        response.sendRedirect("login");
        return;
    } %>
<!DOCTYPE html>
<html>
<head>
    <title>Main Page</title>
    <jsp:include page="/common/header.jsp"></jsp:include>
</head>
<body class="bg-gray-100 font-sans min-h-screen flex flex-col">
<div
        class="container mx-auto px-4 py-8 flex-grow flex items-center justify-center"
>
    <div
            class="bg-white p-6 rounded-lg shadow-md max-w-md mx-auto text-center"
    >
        <h1 class="text-3xl font-bold mb-4 text-gray-800">
            Welcome, <%= user.getUsername() %>!
        </h1>
        <p class="text-gray-600 mb-6">Role: <%= user.getRole() %>
        </p>
        <form action="login" method="post">
            <input type="hidden" name="action" value="logout"/>
            <input
                    type="submit"
                    value="Logout"
                    class="px-6 py-2 bg-red-600 text-white rounded hover:bg-red-700 cursor-pointer"
            />
        </form>
    </div>
</div>
<jsp:include page="/common/footer.jsp"></jsp:include>
</body>
</html>
