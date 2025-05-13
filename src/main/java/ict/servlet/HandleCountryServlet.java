package ict.servlet;

import ict.bean.CountryBean;
import ict.db.CountryDB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;

@WebServlet(name = "HandleCountryServlet", urlPatterns = {"/country"})
public class HandleCountryServlet extends HttpServlet {
    private CountryDB db;

    @Override
    public void init() {
        String dburl = getServletContext().getInitParameter("dbUrl");
        String dbUser = getServletContext().getInitParameter("dbUser");
        String dbPassword = getServletContext().getInitParameter("dbPassword");
        db = new CountryDB(dburl, dbUser, dbPassword);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        String action = req.getParameter("action");

        if (action == null) {
            listCountries(req, res);
        } else if (action.equals("add")) {
            req.getRequestDispatcher("/addCountry.jsp").forward(req, res);
        } else if (action.equals("edit")) {
            String countryId = req.getParameter("id");
            CountryBean country = db.getAllCountries()
                    .stream()
                    .filter(c -> c.getCountryId().equals(countryId))
                    .findFirst()
                    .orElse(null);
            req.setAttribute("editCountry", country);
            req.getRequestDispatcher("/editCountry.jsp").forward(req, res);
        } else if (action.equals("delete")) {
            String countryId = req.getParameter("id");
            db.deleteCountry(countryId);
            res.sendRedirect("country");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        String countryName = req.getParameter("countryName");

        CountryBean country = new CountryBean();
        if (action.equals("create")) {
            // Generate a new ID by finding the highest existing ID and incrementing it
            ArrayList<CountryBean> countries = db.getAllCountries();
            String newId = "1";
            if (!countries.isEmpty()) {
                int maxId = countries.stream()
                        .mapToInt(c -> Integer.parseInt(c.getCountryId()))
                        .max()
                        .orElse(0);
                newId = String.valueOf(maxId + 1);
            }
            country.setCountryId(newId);
            country.setCountryName(countryName);
            db.addCountry(country);
        } else if (action.equals("update")) {
            String countryId = req.getParameter("countryId");
            country.setCountryId(countryId);
            country.setCountryName(countryName);
            db.updateCountry(country);
        }

        res.sendRedirect("country");
    }

    private void listCountries(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        ArrayList<CountryBean> countries = db.getAllCountries();
        req.setAttribute("countries", countries);
        req.getRequestDispatcher("/countryManagement.jsp").forward(req, res);
    }
}
