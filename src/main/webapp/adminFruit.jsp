<%-- 
    Document   : adminFruit
    Created on : Apr 23, 2025, 11:34:16 PM
    Author     : denys
--%>

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="ict.bean.FruitBean" %>
<%@ page import="java.util.ArrayList" %>
<%
    ict.bean.FruitBean editFruit = (ict.bean.FruitBean) request.getAttribute("editFruit");
    if (editFruit == null) {
        editFruit = new ict.bean.FruitBean();
    }
%>
<html>
<head>
    <title>Manage Fruits</title>
    <style>
        table {
            border-collapse: collapse;
            width: 80%;
            margin: 20px auto;
        }

        th, td {
            padding: 10px;
            border: 1px solid #ccc;
            text-align: center;
        }

        form {
            display: flex;
            flex-direction: column;
            width: 300px;
            margin: 20px auto;
        }

        input[type=text] {
            margin: 5px 0;
            padding: 8px;
        }

        input[type=submit] {
            margin-top: 10px;
            padding: 10px;
            background-color: green;
            color: white;
            border: none;
        }

        a {
            margin: 0 5px;
        }
    </style>
</head>
<body>

<h2 style="text-align: center;">Fruit Management</h2>

<form action="adminFruit" method="post">
    <label>Fruit ID:</label>
    <input type="text" name="fruitId"
           value="<%= editFruit.getFruitId() %>" <%= (editFruit.getFruitId() != null && !editFruit.getFruitId().isEmpty()) ? "readonly" : "" %>
           required/>

    <label>Fruit Name:</label>
    <input type="text" name="fruitName" value="<%= editFruit.getFruitName() %>" required/>

    <label>Source Country ID:</label>
    <input type="text" name="sourceCountryId" value="<%= editFruit.getSourceCityId() %>" required/>

    <% if (editFruit.getFruitId() != null && !editFruit.getFruitId().isEmpty()) { %>
    <input type="hidden" name="isEdit" value="true"/>
    <% } %>
    <input type="submit"
           value="<%= (editFruit.getFruitId() != null && !editFruit.getFruitId().isEmpty()) ? "Update" : "Add" %> Fruit"/>
</form>

<table>
    <tr>
        <th>ID</th>
        <th>Name</th>
        <th>Source City</th>
        <th>Actions</th>
    </tr>
    <%
        ArrayList<FruitBean> fruits = (ArrayList<FruitBean>) request.getAttribute("fruits");
        if (fruits != null) {
            for (FruitBean fruit : fruits) {
    %>
    <tr>
        <td><%= fruit.getFruitId() %>
        </td>
        <td><%= fruit.getFruitName() %>
        </td>
        <td><%= fruit.getSourceCityId() %>
        </td>
        <td>
            <a href="adminFruit?action=edit&id=<%= fruit.getFruitId() %>">Edit</a>
            <a href="adminFruit?action=delete&id=<%= fruit.getFruitId() %>"
               onclick="return confirm('Delete this fruit?');">Delete</a>
        </td>
    </tr>
    <% }
    } %>
</table>

</body>
</html>
