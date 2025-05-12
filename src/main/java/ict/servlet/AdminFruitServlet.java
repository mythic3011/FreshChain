/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ict.servlet;

/**
 * @author denys
 */

import ict.bean.FruitBean;
import ict.db.FruitDB;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.ArrayList;

@WebServlet(name = "AdminFruitServlet", urlPatterns = {"/adminFruit"})
public class AdminFruitServlet extends HttpServlet {
    private FruitDB db;

    @Override
    public void init() {
        String dburl = getServletContext().getInitParameter("dbUrl");
        String dbUser = getServletContext().getInitParameter("dbUser");
        String dbPassword = getServletContext().getInitParameter("dbPassword");
        db = new FruitDB(dburl, dbUser, dbPassword);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        String action = req.getParameter("action");

        if (action == null) {
            listFruits(req, res);
        } else if (action.equals("edit")) {
            String fruitId = req.getParameter("id");
            FruitBean fruit = db.getAllFruits()
                    .stream()
                    .filter(f -> f.getFruitId().equals(fruitId))
                    .findFirst()
                    .orElse(null);
            req.setAttribute("editFruit", fruit);
            listFruits(req, res);
        } else if (action.equals("delete")) {
            String fruitId = req.getParameter("id");
            db.removeFruit(fruitId);
            res.sendRedirect("adminFruit");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        String fruitId = req.getParameter("fruitId");
        String fruitName = req.getParameter("fruitName");
        String sourceCityId = req.getParameter("sourceCityId");

        FruitBean fruit = new FruitBean();
        fruit.setFruitId(fruitId);
        fruit.setFruitName(fruitName);
        fruit.setSourceCityId(sourceCityId);

        if (req.getParameter("isEdit") == null) {
            db.addFruit(fruit);
        } else {
            db.editFruit(fruit);
        }

        res.sendRedirect("adminFruit");
    }

    private void listFruits(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        ArrayList<FruitBean> fruits = db.getAllFruits();
        req.setAttribute("fruits", fruits);
        req.getRequestDispatcher("/adminFruit.jsp").forward(req, res);
    }
}