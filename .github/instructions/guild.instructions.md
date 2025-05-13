---
applyTo: "**"
---

# Project Modification Guidelines

## 1. Project Structure & Dependencies

- Use existing FreshChain project structure
- Support three user roles: admin, shop, warehouse
- Restrictions:
  - No external libraries beyond base Java
  - No Java EE libraries
  - Limited to Controller + DAO + model architecture

## 2. Code Style Requirements

- Name data access methods as `queryXXX()`
- Use this connection pattern:
  ```java
  try {
      Connection conn = getConnection();
      PreparedStatement pstmt = conn.prepareStatement(sql);
      pstmt.executeUpdate();
      return true;
  } catch (SQLException | IOException e) {
      e.printStackTrace();
  }
  return false;
  ```
- Follow Java naming conventions

## 3. Web Interface Guidelines

- JSP location: `webapp/`
- Implement role-based navigation with JSP includes
- Use Tailwind CSS for styling
- Avoid JavaScript - use server-side processing instead
- Use common or webapp/pages/ includes to avoid code repetition:
  ```html
  <%@ include file="common/header.jsp" %>
  <!-- Main content -->
  <%@ include file="common/footer.jsp" %>
  ```
- Use bean and jsp scriptlet for rendering tables
- Naming conventions:
  - Single char for simple bean IDs
  - Use XXXList for ArrayLists of beans
  - Use Random name for html and js
  - JavaScript Should not Follow the Name Conventions, use Random naming instead
  - NO comments on javascript and jsp

## 4. Database & Exception Handling

- Use existing database class
- Avoid enhanced try-with-resources
- Keep exception handling simple (print stack traces)
- Combine exception catches when possible
- I'm welcome to adjust DB SQL for simple data access:

## 5. Servlet Style Requirements

- Create one servlet per functional area
- Use standard servlet naming convention: `HandleXXXServlet.java`
- Use `doGet()` for display operations and `doPost()` for data modifications
- Forward to appropriate JSP using RequestDispatcher
- Process form data with `request.getParameter()`
- Use session for maintaining state across requests
- Set attributes with descriptive names: `request.setAttribute("customerList", customers)`
- Allowed to use java data structure like arraylist, hashmap, hashset
- avoid using java function library like map, list, stream etc, if there have code using library, rewrite it by using data structure

## 6. Additional Requirements

- No comments in code
- Write human-readable code
- Avoid redundant words/phrases
- Maintain role-based separation of concerns
- Use simple variable names (e.g., `count` instead of `affectedRows`)

## Function Requirement

### Fruits & Consumption Management (for shop staff and warehouse staff)

CRUD for fruit types

Show a list of all fruits and the source location

Show the stock level for different locations (source country, shop, city, target
country)

Reserve fruits from source city

Check reserve records

Borrow fruits from other shops in the same cities

Check the fruits on delivery (borrow/reserve)

Update fruits stock level in the shop/warehouse

Check-in, Check-out, Approve-Reserve, Approve-Borrow

### Analytic / Report (for Senior management)

Show a list of reserve needs of the selected shop/city/country (hints:
aggregation of the reserve records)

Show a list of consumption records of the selected shop/city/country under
different seasons

Account Management (for all suitable users in different position)

Show a list of existing users

Create and delete users (Shop, Warehouse, Senior management)

Edit users with detail and roles
