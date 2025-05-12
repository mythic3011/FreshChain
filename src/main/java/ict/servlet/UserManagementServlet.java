package ict.servlet;

import ict.bean.CountryBean;
import ict.bean.CityBean;
import ict.bean.ShopBean;
import ict.bean.UserBean;
import ict.bean.WarehouseBean;
import ict.db.CountryDB;
import ict.db.CityDB;
import ict.db.ShopDB;
import ict.db.UserDB;
import ict.db.WarehouseDB;
import java.io.IOException;
import java.util.ArrayList;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet(name = "UserManagementServlet", urlPatterns = {"/user"})
public class UserManagementServlet extends HttpServlet {
    private UserDB userDb;
    private CountryDB countryDb;
    private CityDB cityDb;
    private ShopDB shopDb;
    private WarehouseDB warehouseDb;

    public void init() {
        String dbUser = this.getServletContext().getInitParameter("dbUser");
        String dbPassword = this.getServletContext().getInitParameter("dbPassword");
        String dbUrl = this.getServletContext().getInitParameter("dbUrl");
        userDb = new UserDB(dbUrl, dbUser, dbPassword);
        countryDb = new CountryDB(dbUrl, dbUser, dbPassword);
        cityDb = new CityDB(dbUrl, dbUser, dbPassword);
        shopDb = new ShopDB(dbUrl, dbUser, dbPassword);
        warehouseDb = new WarehouseDB(dbUrl, dbUser, dbPassword);
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if (action == null) {
            ArrayList<UserBean> users = userDb.getAllUsersWithDetails();
            request.setAttribute("userList", users);
            RequestDispatcher dispatcher = request.getRequestDispatcher("userManagement.jsp");
            dispatcher.forward(request, response);
        } else if (action.equals("add")) {
            ArrayList<String> roles = new ArrayList<>();
            roles.add("Admin");
            roles.add("StoreStaff");
            roles.add("WarehouseStaff");
            request.setAttribute("roles", roles);
            RequestDispatcher dispatcher = request.getRequestDispatcher("addUser.jsp");
            dispatcher.forward(request, response);
        } else if (action.equals("edit")) {
            String username = request.getParameter("username");
            UserBean user = userDb.getUserByUsername(username);
            request.setAttribute("user", user);
            ArrayList<String> roles = new ArrayList<>();
            roles.add("Admin");
            roles.add("StoreStaff");
            roles.add("WarehouseStaff");
            request.setAttribute("roles", roles);
            HttpSession session = request.getSession();
            session.setAttribute("editUserUsername", user.getUsername());
            session.setAttribute("editUserPassword", user.getPassword());
            session.setAttribute("editUserRole", user.getRole());
            RequestDispatcher dispatcher = request.getRequestDispatcher("editUser.jsp");
            dispatcher.forward(request, response);
        }
    }

        protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if (action.equals("delete")) {
            String id = request.getParameter("id");
            boolean success = userDb.deleteUser(id);
            if (success) {
                response.sendRedirect("user");
            } else {
                request.setAttribute("error", "Failed to delete user.");
                ArrayList<UserBean> users = userDb.getAllUsers();
                request.setAttribute("userList", users);
                RequestDispatcher dispatcher = request.getRequestDispatcher("userManagement.jsp");
                dispatcher.forward(request, response);
            }
        } else if (action.equals("selectRole")) {
            String username = request.getParameter("username");
            String password = request.getParameter("password");
            String role = request.getParameter("role");
            HttpSession session = request.getSession();
            session.setAttribute("newUserUsername", username);
            session.setAttribute("newUserPassword", password);
            session.setAttribute("newUserRole", role);
            if (!role.equals("Admin")) {
                ArrayList<CountryBean> countries = countryDb.getAllCountries();
                request.setAttribute("countries", countries);
                request.setAttribute("step", "country");
                RequestDispatcher dispatcher = request.getRequestDispatcher("addUser.jsp");
                dispatcher.forward(request, response);
            } else {
                UserBean user = new UserBean();
                user.setUsername(username);
                user.setPassword(password);
                user.setRole(role);
                user.setStore_id(null);
                user.setWarehouse_id(null);
                boolean success = userDb.addUser(user);
                
                if (success) {
                    response.sendRedirect("user");
                } else {
                    request.setAttribute("error", "Failed to add user. Username may already exist.");
                    ArrayList<String> roles = new ArrayList<>();
                    roles.add("Admin");
                    roles.add("StoreStaff");
                    roles.add("WarehouseStaff");
                    request.setAttribute("roles", roles);
                    RequestDispatcher dispatcher = request.getRequestDispatcher("addUser.jsp");
                    dispatcher.forward(request, response);
                }
            }
        } else if (action.equals("selectCountry")) {
            String countryId = request.getParameter("countryId");
            HttpSession session = request.getSession();
            session.setAttribute("newUserCountryId", countryId);
            ArrayList<CityBean> cities = cityDb.getCitiesByCountryId(countryId);
            request.setAttribute("cities", cities);
            request.setAttribute("step", "city");
            RequestDispatcher dispatcher = request.getRequestDispatcher("addUser.jsp");
            dispatcher.forward(request, response);
        } else if (action.equals("selectCity")) {
            String cityId = request.getParameter("cityId");
            HttpSession session = request.getSession();
            session.setAttribute("newUserCityId", cityId);
            String role = (String) session.getAttribute("newUserRole");
            if (role.equals("StoreStaff")) {
                ArrayList<ShopBean> locations = shopDb.getShopsByCityId(cityId);
                request.setAttribute("locations", locations);
                request.setAttribute("locationType", "Shop");
            } else if (role.equals("WarehouseStaff")) {
                ArrayList<WarehouseBean> locations = warehouseDb.getWarehousesByCityId(cityId);
                request.setAttribute("locations", locations);
                request.setAttribute("locationType", "Warehouse");
            }
            request.setAttribute("step", "location");
            RequestDispatcher dispatcher = request.getRequestDispatcher("addUser.jsp");
            dispatcher.forward(request, response);
        } else if (action.equals("createUser")) {
            HttpSession session = request.getSession();
            String username = (String) session.getAttribute("newUserUsername");
            String password = (String) session.getAttribute("newUserPassword");
            String role = (String) session.getAttribute("newUserRole");
            String locationId = request.getParameter("locationId");
            UserBean user = new UserBean();
            user.setUsername(username);
            user.setPassword(password);
            user.setRole(role);
            if (role.equals("StoreStaff")) {
                user.setStore_id(locationId);
                user.setWarehouse_id(null);
            } else if (role.equals("WarehouseStaff")) {
                user.setStore_id(null);
                user.setWarehouse_id(locationId);
            } else {
                user.setStore_id(null);
                user.setWarehouse_id(null);
            }
            boolean success = userDb.addUser(user);
            if (success) {
                session.removeAttribute("newUserUsername");
                session.removeAttribute("newUserPassword");
                session.removeAttribute("newUserRole");
                session.removeAttribute("newUserCountryId");
                session.removeAttribute("newUserCityId");
                response.sendRedirect("user");
            } else {
                request.setAttribute("error", "Failed to add user. Username may already exist.");
                request.setAttribute("step", "location");
                String cityId = (String) session.getAttribute("newUserCityId");
                if (role.equals("StoreStaff")) {
                    ArrayList<ShopBean> locations = shopDb.getShopsByCityId(cityId);
                    request.setAttribute("locations", locations);
                    request.setAttribute("locationType", "Shop");
                } else if (role.equals("WarehouseStaff")) {
                    ArrayList<WarehouseBean> locations = warehouseDb.getWarehousesByCityId(cityId);
                    request.setAttribute("locations", locations);
                    request.setAttribute("locationType", "Warehouse");
                }
                RequestDispatcher dispatcher = request.getRequestDispatcher("addUser.jsp");
                dispatcher.forward(request, response);
            }
        } else if (action.equals("selectRole-edit")) {
            String username = request.getParameter("username");
            String password = request.getParameter("password");
            String role = request.getParameter("role");
            
            HttpSession session = request.getSession();
            session.setAttribute("editUserUsername", username);
            session.setAttribute("editUserPassword", password);
            session.setAttribute("editUserRole", role);
            
            // Create a user bean to pass to the JSP
            UserBean user = new UserBean();
            user.setUsername(username);
            user.setPassword(password);
            user.setRole(role);
            request.setAttribute("user", user);
            
            if (!role.equals("Admin")) {
                ArrayList<CountryBean> countries = countryDb.getAllCountries();
                request.setAttribute("countries", countries);
                request.setAttribute("step", "country");
                RequestDispatcher dispatcher = request.getRequestDispatcher("editUser.jsp");
                dispatcher.forward(request, response);
            } else {
                user.setStore_id(null);
                user.setWarehouse_id(null);
                boolean success = userDb.updateUser(user);
                if (success) {
                    response.sendRedirect("user");
                } else {
                    request.setAttribute("error", "Failed to update user.");
                    request.setAttribute("user", user);
                    ArrayList<String> roles = new ArrayList<>();
                    roles.add("Admin");
                    roles.add("StoreStaff");
                    roles.add("WarehouseStaff");
                    request.setAttribute("roles", roles);
                    RequestDispatcher dispatcher = request.getRequestDispatcher("editUser.jsp");
                    dispatcher.forward(request, response);
                }
            }
        } else if (action.equals("selectCountry-edit")) {
            String countryId = request.getParameter("countryId");
            HttpSession session = request.getSession();
            session.setAttribute("editUserCountryId", countryId);
            
            // Create user bean to pass to the JSP
            UserBean user = new UserBean();
            user.setUsername((String)session.getAttribute("editUserUsername"));
            user.setPassword((String)session.getAttribute("editUserPassword"));
            user.setRole((String)session.getAttribute("editUserRole"));
            request.setAttribute("user", user);
            
            ArrayList<CityBean> cities = cityDb.getCitiesByCountryId(countryId);
            request.setAttribute("cities", cities);
            request.setAttribute("step", "city");
            RequestDispatcher dispatcher = request.getRequestDispatcher("editUser.jsp");
            dispatcher.forward(request, response);
        } else if (action.equals("selectCity-edit")) {
            String cityId = request.getParameter("cityId");
            HttpSession session = request.getSession();
            session.setAttribute("editUserCityId", cityId);
            
            // Create user bean to pass to the JSP
            UserBean user = new UserBean();
            user.setUsername((String)session.getAttribute("editUserUsername"));
            user.setPassword((String)session.getAttribute("editUserPassword"));
            user.setRole((String)session.getAttribute("editUserRole"));
            request.setAttribute("user", user);
            
            String role = (String) session.getAttribute("editUserRole");
            if (role.equals("StoreStaff")) {
                ArrayList<ShopBean> locations = shopDb.getShopsByCityId(cityId);
                request.setAttribute("locations", locations);
                request.setAttribute("locationType", "Shop");
            } else if (role.equals("WarehouseStaff")) {
                ArrayList<WarehouseBean> locations = warehouseDb.getWarehousesByCityId(cityId);
                request.setAttribute("locations", locations);
                request.setAttribute("locationType", "Warehouse");
            }
            request.setAttribute("step", "location");
            RequestDispatcher dispatcher = request.getRequestDispatcher("editUser.jsp");
            dispatcher.forward(request, response);
        } else if (action.equals("updateUser")) {
            HttpSession session = request.getSession();
            String username = (String) session.getAttribute("editUserUsername");
            String password = (String) session.getAttribute("editUserPassword");
            String role = (String) session.getAttribute("editUserRole");
            String locationId = request.getParameter("locationId");
            UserBean user = new UserBean();
            user.setUsername(username);
            user.setPassword(password);
            user.setRole(role);
            if (role.equals("StoreStaff")) {
                user.setStore_id(locationId);
                user.setWarehouse_id(null);
            } else if (role.equals("WarehouseStaff")) {
                user.setStore_id(null);
                user.setWarehouse_id(locationId);
            } else {
                user.setStore_id(null);
                user.setWarehouse_id(null);
            }
            boolean success = userDb.updateUser(user);
            if (success) {
                session.removeAttribute("editUserUsername");
                session.removeAttribute("editUserPassword");
                session.removeAttribute("editUserRole");
                session.removeAttribute("editUserCountryId");
                session.removeAttribute("editUserCityId");
                response.sendRedirect("user");
            } else {
                request.setAttribute("error", "Failed to update user.");
                request.setAttribute("step", "location");
                String cityId = (String) session.getAttribute("editUserCityId");
                if (role.equals("StoreStaff")) {
                    ArrayList<ShopBean> locations = shopDb.getShopsByCityId(cityId);
                    request.setAttribute("locations", locations);
                    request.setAttribute("locationType", "Shop");
                } else if (role.equals("WarehouseStaff")) {
                    ArrayList<WarehouseBean> locations = warehouseDb.getWarehousesByCityId(cityId);
                    request.setAttribute("locations", locations);
                    request.setAttribute("locationType", "Warehouse");
                }
                request.setAttribute("user", user);
                ArrayList<String> roles = new ArrayList<>();
                roles.add("Admin");
                roles.add("StoreStaff");
                roles.add("WarehouseStaff");
                request.setAttribute("roles", roles);
                RequestDispatcher dispatcher = request.getRequestDispatcher("editUser.jsp");
                dispatcher.forward(request, response);
            }
        }
    }
}
