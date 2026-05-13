/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ict.servlet;

/**
 * @author denys
 */

import ict.bean.CityBean;
import ict.bean.CountryBean;
import ict.bean.FruitBean;
import ict.db.CityDB;
import ict.db.CountryDB;
import ict.db.FruitDB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

@WebServlet(name = "AdminFruitServlet", urlPatterns = {"/adminFruit"})
public class AdminFruitServlet extends HttpServlet {
    private FruitDB db;
    private CountryDB countryDB;
    private CityDB cityDB;

    @Override
    public void init() {
        String dburl = getServletContext().getInitParameter("dbUrl");
        String dbUser = getServletContext().getInitParameter("dbUser");
        String dbPassword = getServletContext().getInitParameter("dbPassword");
        db = new FruitDB(dburl, dbUser, dbPassword);
        countryDB = new CountryDB(dburl, dbUser, dbPassword);
        cityDB = new CityDB(dburl, dbUser, dbPassword);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String action = req.getParameter("action");
        String fcId = req.getParameter("filterCountryId");
        String s = req.getParameter("searchQuery");

        if (action == null) {
            listFruits(req, res, fcId);
        } else if (action.equals("selectCountry")) {
            String sourceCountryId = req.getParameter("sourceCountryId");
            if (sourceCountryId != null && !sourceCountryId.isEmpty()) {
                ArrayList<CityBean> cic = cityDB.getCitiesByCountryId(sourceCountryId);
                req.setAttribute("citiesInCountry", cic);
            }

            FruitBean cFruit = new FruitBean();

            String fruitId = req.getParameter("fruitId");
            if (fruitId != null && !fruitId.isEmpty()) {
                ArrayList<FruitBean> FruitList = db.getAllFruits();
                FruitBean fruit = null;
                for (FruitBean f : FruitList) {
                    if (f.getFruitId().equals(fruitId)) {
                        fruit = f;
                        break;
                    }
                }

                if (fruit != null) {
                    cFruit = fruit;
                }
            }

            String fruitName = req.getParameter("fruitName");
            if (fruitName != null && !fruitName.isEmpty()) {
                cFruit.setFruitName(fruitName);
            }

            if (sourceCountryId != null && !sourceCountryId.isEmpty()) {
                ArrayList<CityBean> citiesInCountry = cityDB.getCitiesByCountryId(sourceCountryId);
                if (citiesInCountry != null && !citiesInCountry.isEmpty()) {
                    cFruit.setSourceCityId(citiesInCountry.get(0).getCityId());
                }
            }

            req.setAttribute("editFruit", cFruit);
            req.setAttribute("selectedCountryId", sourceCountryId);

            listFruits(req, res, fcId);
        } else if (action.equals("edit")) {
            String fruitId = req.getParameter("id");
            FruitBean fruit = db.getAllFruits().stream().filter(f -> f.getFruitId().equals(fruitId)).findFirst().orElse(null);
            req.setAttribute("editFruit", fruit);

            if (fruit != null && fruit.getSourceCityId() != null) {
                Map<String, String> cityCountryMap = new HashMap<>();
                ArrayList<CityBean> cities = cityDB.getAllCities();
                for (CityBean city : cities) {
                    cityCountryMap.put(city.getCityId(), city.getCountryId());
                }

                if (cityCountryMap.containsKey(fruit.getSourceCityId())) {
                    String s1 = cityCountryMap.get(fruit.getSourceCityId());
                    ArrayList<CityBean> citiesInCountry = cityDB.getCitiesByCountryId(s1);
                    req.setAttribute("citiesInCountry", citiesInCountry);
                }
            }

            listFruits(req, res, fcId);
            return;
        } else if (action.equals("delete")) {
            String fruitId = req.getParameter("id");
            db.removeFruit(fruitId);

            String reUrl = "adminFruit";
            boolean b = false;
            if (fcId != null && !fcId.isEmpty()) {
                try {
                    reUrl += "?filterCountryId=" + java.net.URLEncoder.encode(fcId, "UTF-8");
                    b = true;
                } catch (java.io.UnsupportedEncodingException e) {
                    reUrl += "?filterCountryId=" + fcId;
                    b = true;
                }
            }

            if (s != null && !s.isEmpty()) {
                try {
                    reUrl += (b ? "&" : "?") + "searchQuery=" + java.net.URLEncoder.encode(s, "UTF-8");
                } catch (java.io.UnsupportedEncodingException e) {
                    reUrl += (b ? "&" : "?") + "searchQuery=" + s;
                }
            }

            res.sendRedirect(reUrl);
        } else if (action.equals("filter")) {
            fcId = req.getParameter("countryId");

            String redirectUrl = "adminFruit";
            boolean b = false;

            if (fcId != null && !fcId.isEmpty()) {
                try {
                    redirectUrl += "?filterCountryId=" + java.net.URLEncoder.encode(fcId, "UTF-8");
                    b = true;
                } catch (java.io.UnsupportedEncodingException e) {
                    redirectUrl += "?filterCountryId=" + fcId;
                    b = true;
                }
            }

            if (s != null && !s.isEmpty()) {
                try {
                    redirectUrl += (b ? "&" : "?") + "searchQuery=" + java.net.URLEncoder.encode(s, "UTF-8");
                } catch (java.io.UnsupportedEncodingException e) {
                    redirectUrl += (b ? "&" : "?") + "searchQuery=" + s;
                }
            }

            res.sendRedirect(redirectUrl);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String fruitName = req.getParameter("fruitName");
        String s = req.getParameter("sourceCityId");

        if (s == null || s.isEmpty()) {
            String s1 = req.getParameter("sourceCountryId");
            ArrayList<CityBean> citiesInCountry = cityDB.getCitiesByCountryId(s1);
            if (citiesInCountry != null && !citiesInCountry.isEmpty()) {
                s = citiesInCountry.get(0).getCityId();
            }
        }

        FruitBean fruit = new FruitBean();

        if (req.getParameter("isEdit") == null) {
            String fruitId = generateFruitId();
            fruit.setFruitId(fruitId);
            fruit.setFruitName(fruitName);
            fruit.setSourceCityId(s);
            db.addFruit(fruit);
        } else {
            String fruitId = req.getParameter("fruitId");
            fruit.setFruitId(fruitId);
            fruit.setFruitName(fruitName);
            fruit.setSourceCityId(s);
            db.editFruit(fruit);
        }

        String countryId = req.getParameter("filterCountryId");
        String query = req.getParameter("searchQuery");
        StringBuilder redirectUrl = new StringBuilder("adminFruit");

        boolean b = false;
        if (countryId != null && !countryId.isEmpty()) {
            try {
                redirectUrl.append("?filterCountryId=").append(java.net.URLEncoder.encode(countryId, "UTF-8"));
                b = true;
            } catch (java.io.UnsupportedEncodingException e) {
                redirectUrl.append("?filterCountryId=").append(countryId);
                b = true;
            }
        }

        if (query != null && !query.isEmpty()) {
            try {
                if (b) {
                    redirectUrl.append("&searchQuery=");
                } else {
                    redirectUrl.append("?searchQuery=");
                }
                redirectUrl.append(java.net.URLEncoder.encode(query, "UTF-8"));
            } catch (java.io.UnsupportedEncodingException e) {
                if (b) {
                    redirectUrl.append("&searchQuery=");
                } else {
                    redirectUrl.append("?searchQuery=");
                }
                redirectUrl.append(query);
            }
        }

        res.sendRedirect(redirectUrl.toString());
    }

    private void listFruits(HttpServletRequest req, HttpServletResponse res, String filterCountryId) throws ServletException, IOException {
        ArrayList<FruitBean> allFruits = db.getAllFruits();
        ArrayList<CountryBean> countries = countryDB.getAllCountries();
        ArrayList<CityBean> cities = cityDB.getAllCities();

        String query = req.getParameter("searchQuery");

        Map<String, String> countryMap = new HashMap<>();
        for (int i = 0; i < countries.size(); i++) {
            CountryBean country = countries.get(i);
            countryMap.put(country.getCountryId(), country.getCountryName());
        }

        Map<String, String> cityMap = new HashMap<>();
        Map<String, String> cityCountryMap = new HashMap<>();
        for (CityBean city : cities) {
            cityMap.put(city.getCityId(), city.getCityName());
            cityCountryMap.put(city.getCityId(), city.getCountryId());
        }

        ArrayList<FruitBean> list = new ArrayList<>();

        for (int i = 0; i < allFruits.size(); i++) {
            FruitBean fruit = allFruits.get(i);
            boolean matchesCountry = true;
            boolean matcheQury = true;

            if (filterCountryId != null && !filterCountryId.isEmpty()) {
                String cityId = fruit.getSourceCityId();
                if (cityId != null && cityCountryMap.containsKey(cityId)) {
                    String fruitCountryId = cityCountryMap.get(cityId);
                    matchesCountry = fruitCountryId.equals(filterCountryId);
                } else {
                    matchesCountry = false;
                }
            }

            if (query != null && !query.isEmpty()) {
                query = query.toLowerCase();
                String fruitId = fruit.getFruitId().toLowerCase();
                String fruitName = fruit.getFruitName().toLowerCase();
                String cityName = cityMap.getOrDefault(fruit.getSourceCityId(), "").toLowerCase();
                String countryId = cityCountryMap.getOrDefault(fruit.getSourceCityId(), "");
                String countryName = countryMap.getOrDefault(countryId, "").toLowerCase();

                matcheQury = fruitId.contains(query) || fruitName.contains(query) || cityName.contains(query) || countryName.contains(query);
            }

            if (matchesCountry && matcheQury) {
                list.add(fruit);
            }
        }
        if (filterCountryId != null && !filterCountryId.isEmpty()) {
            req.setAttribute("filterCountryId", filterCountryId);
        }

        req.setAttribute("fruits", list);
        req.setAttribute("countryMap", countryMap);
        req.setAttribute("cityMap", cityMap);
        req.setAttribute("cityCountryMap", cityCountryMap);
        String sCId = req.getParameter("sourceCountryId");
        if (sCId != null && !sCId.isEmpty()) {
            req.setAttribute("selectedCountryId", sCId);
            if (req.getAttribute("citiesInCountry") == null) {
                ArrayList<CityBean> citiesInCountry = cityDB.getCitiesByCountryId(sCId);
                req.setAttribute("citiesInCountry", citiesInCountry);
                if (req.getAttribute("editFruit") == null) {
                    FruitBean tF = new FruitBean();
                    String fruitName = req.getParameter("fruitName");
                    if (fruitName != null && !fruitName.isEmpty()) {
                        tF.setFruitName(fruitName);
                    }
                    if (citiesInCountry != null && !citiesInCountry.isEmpty()) {
                        tF.setSourceCityId(citiesInCountry.get(0).getCityId());
                    }

                    req.setAttribute("editFruit", tF);
                }
            }
        }

        req.setAttribute("totalFilteredFruits", list.size());
        req.getRequestDispatcher("admin/admin/adminFruit.jsp").forward(req, res);
    }

    private String generateFruitId() {
        ArrayList<FruitBean> fruits = db.getAllFruits();
        int m = 0;

        for (FruitBean fruit : fruits) {
            String id = fruit.getFruitId();
            if (id != null && id.startsWith("F")) {
                try {
                    int i = Integer.parseInt(id.substring(1));
                    if (i > m) {
                        m = i;
                    }
                } catch (NumberFormatException e) {
                }
            }
        }

        return "F" + String.format("%03d", m + 1);
    }
}