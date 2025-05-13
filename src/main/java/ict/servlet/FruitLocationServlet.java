/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ict.servlet;

import ict.bean.FruitLocationBean;
import ict.db.FruitDB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.ArrayList;

@WebServlet("/fruitLocation")
public class FruitLocationServlet extends HttpServlet {
    private FruitDB fruitDB;

    public void init() {
        String dburl = getServletContext().getInitParameter("dbUrl");
        String dbUser = getServletContext().getInitParameter("dbUser");
        String dbPassword = getServletContext().getInitParameter("dbPassword");
        fruitDB = new FruitDB(dburl, dbUser, dbPassword);
    }

    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        ArrayList<FruitLocationBean> fruits = fruitDB.getAllFruitWithLocation();
        req.setAttribute("fruitLocations", fruits);
        req.getRequestDispatcher("fruitLocation.jsp").forward(req, res);
    }
}
