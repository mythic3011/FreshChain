/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ict.servlet;

/**
 * @author denys
 */

import ict.bean.UserBean;
import ict.db.UserDB;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;


@WebServlet(name = "LoginController", urlPatterns = {"/login"})
public class LoginController extends HttpServlet {

    private UserDB userDb;

    @Override
    public void init() {
        String dbUser = this.getServletContext().getInitParameter("dbUser");
        String dbPassword = this.getServletContext().getInitParameter("dbPassword");
        String dbUrl = this.getServletContext().getInitParameter("dbUrl");
        userDb = new UserDB(dbUrl, dbUser, dbPassword);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!isAuthenticated(request)) {
            doLogin(request, response);
        } else {
            redirectToRolePage(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");

        if (!isAuthenticated(request) && !"authenticate".equals(action)) {
            doLogin(request, response);
            return;
        }

        switch (action) {
            case "authenticate":
                doAuthenticate(request, response);
                break;
            case "logout":
                doLogout(request, response);
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_IMPLEMENTED);
                break;
        }
    }

    private void doAuthenticate(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");

        boolean isValid = userDb.isValidUser(username, password);
        if (isValid) {
            UserBean user = userDb.getUserByUsername(username);
            HttpSession session = request.getSession(true);
            session.setAttribute("user", user);
            redirectToRolePage(request, response);
        } else {
            response.sendRedirect("auth/auth/login.jsp?failed=true");
        }
    }

    private boolean isAuthenticated(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session != null && session.getAttribute("user") != null;
    }

    private void doLogin(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        RequestDispatcher dispatcher = getServletContext().getRequestDispatcher("/auth/auth/login.jsp");
        dispatcher.forward(request, response);
    }

    private void doLogout(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        doLogin(request, response);
    }

    private void redirectToRolePage(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession(false);
        if (session != null) {
            UserBean user = (UserBean) session.getAttribute("user");
            if (user != null) {
                String role = user.getRole();
                switch (role) {
                    case "Admin":
                        response.sendRedirect("admin/admin/AdminMain.jsp");
                        break;
                    case "WarehouseStaff":
                        response.sendRedirect("warehouse/warehouse/WarehouseStaffMain.jsp");
                        break;
                    case "StoreStaff":
                        response.sendRedirect("store/store/StoreStaffMain.jsp");
                        break;
                    default:
                        response.sendRedirect("auth/auth/login.jsp?failed=true");
                        break;
                }
            }
        }
    }
}
