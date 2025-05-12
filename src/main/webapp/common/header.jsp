<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<head>
    <script src="https://cdn.jsdelivr.net/npm/@tailwindcss/browser@4 "></script>
    <link
            rel="stylesheet"
            href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css"
    />
    <script src="https://ajax.googleapis.com/ajax/libs/jquery/3.6.0/jquery.min.js"></script>

</head>

<% String role = (String) session.getAttribute("role");
    String username =
            (String) session.getAttribute("username"); %>
