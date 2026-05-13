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
import java.util.stream.Collectors;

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
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String action = req.getParameter("action");

        if (action == null) {
            listCountries(req, res);
        } else if (action.equals("add")) {
            req.getRequestDispatcher("/admin/admin/addCountry.jsp").forward(req, res);
        } else if (action.equals("edit")) {
            String countryId = req.getParameter("id");
            CountryBean country = db.getAllCountries().stream().filter(c -> c.getCountryId().equals(countryId)).findFirst().orElse(null);
            req.setAttribute("editCountry", country);
            req.getRequestDispatcher("/admin/admin/editCountry.jsp").forward(req, res);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String action = req.getParameter("action");
        String countryName = req.getParameter("countryName");

        CountryBean country = new CountryBean();
        if (action.equals("create")) {
            ArrayList<CountryBean> countries = db.getAllCountries();
            String newId = "C001";

            if (!countries.isEmpty()) {
                String lastId = countries.stream().map(CountryBean::getCountryId).max((id1, id2) -> {
                    int num1 = Integer.parseInt(id1.replaceAll("\\D", ""));
                    int num2 = Integer.parseInt(id2.replaceAll("\\D", ""));
                    return Integer.compare(num1, num2);
                }).orElse("C000");
                String prefix = lastId.replaceAll("\\d.*", "");
                if (prefix.isEmpty()) prefix = "C";
                int numValue = Integer.parseInt(lastId.replaceAll("\\D", "")) + 1;
                newId = prefix + String.format("%03d", numValue);
            }
            country.setCountryId(newId);
            country.setCountryName(countryName);
            db.addCountry(country);
        } else if (action.equals("update")) {
            String countryId = req.getParameter("countryId");
            country.setCountryId(countryId);
            country.setCountryName(countryName);
            db.updateCountry(country);
        } else if (action.equals("delete")) {
            String countryId = req.getParameter("id");
            db.deleteCountry(countryId);
        }

        res.sendRedirect("country");
    }

    private void listCountries(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        ArrayList<CountryBean> countries = db.getAllCountries();
        String search = req.getParameter("search");
        if (search != null && !search.isEmpty()) {
            countries = countries.stream().filter(c -> c.getCountryId().toLowerCase().contains(search.toLowerCase()) || c.getCountryName().toLowerCase().contains(search.toLowerCase())).collect(Collectors.toCollection(ArrayList::new));
        }
        req.setAttribute("countries", countries);
        req.getRequestDispatcher("/admin/admin/countryManagement.jsp").forward(req, res);
    }
}
