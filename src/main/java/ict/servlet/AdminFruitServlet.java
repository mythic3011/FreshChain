/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ict.servlet;

/**
 * @author denys
 */

import ict.bean.FruitBean;
import ict.bean.CountryBean;
import ict.bean.CityBean;
import ict.db.FruitDB;
import ict.db.CountryDB;
import ict.db.CityDB;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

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
        String filterCountryId = req.getParameter("filterCountryId");
        String searchQuery = req.getParameter("searchQuery");

        if (action == null) {
            listFruits(req, res, filterCountryId);
            return; // Added return to prevent further processing
        } else if (action.equals("selectCountry")) {
            String sourceCountryId = req.getParameter("sourceCountryId");
            if (sourceCountryId != null && !sourceCountryId.isEmpty()) {
                ArrayList<CityBean> citiesInCountry = cityDB.getCitiesByCountryId(sourceCountryId);
                req.setAttribute("citiesInCountry", citiesInCountry);
            }

            FruitBean currentFruit = new FruitBean();

            String fruitId = req.getParameter("fruitId");
            if (fruitId != null && !fruitId.isEmpty()) {
                ArrayList<FruitBean> allFruits = db.getAllFruits();
                FruitBean fruit = null;
                for (FruitBean f : allFruits) {
                    if (f.getFruitId().equals(fruitId)) {
                        fruit = f;
                        break;
                    }
                }

                if (fruit != null) {
                    currentFruit = fruit;
                }
            }

            String fruitName = req.getParameter("fruitName");
            if (fruitName != null && !fruitName.isEmpty()) {
                currentFruit.setFruitName(fruitName);
            }

            if (sourceCountryId != null && !sourceCountryId.isEmpty()) {
                ArrayList<CityBean> citiesInCountry = cityDB.getCitiesByCountryId(sourceCountryId);
                if (citiesInCountry != null && !citiesInCountry.isEmpty()) {
                    currentFruit.setSourceCityId(citiesInCountry.get(0).getCityId());
                }
            }

            req.setAttribute("editFruit", currentFruit);
            req.setAttribute("selectedCountryId", sourceCountryId);

            listFruits(req, res, filterCountryId);
            return; // Added return to prevent further processing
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
                    String countryId = cityCountryMap.get(fruit.getSourceCityId());
                    ArrayList<CityBean> citiesInCountry = cityDB.getCitiesByCountryId(countryId);
                    req.setAttribute("citiesInCountry", citiesInCountry);
                }
            }

            listFruits(req, res, filterCountryId);
            return; // Added return to prevent further processing
        } else if (action.equals("delete")) {
            String fruitId = req.getParameter("id");
            db.removeFruit(fruitId);

            String redirectUrl = "adminFruit";
            boolean hasParams = false;
            if (filterCountryId != null && !filterCountryId.isEmpty()) {
                try {
                    redirectUrl += "?filterCountryId=" + java.net.URLEncoder.encode(filterCountryId, "UTF-8");
                    hasParams = true;
                } catch (java.io.UnsupportedEncodingException e) {
                    redirectUrl += "?filterCountryId=" + filterCountryId;
                    hasParams = true;
                }
            }

            if (searchQuery != null && !searchQuery.isEmpty()) {
                try {
                    redirectUrl += (hasParams ? "&" : "?") + "searchQuery=" + java.net.URLEncoder.encode(searchQuery, "UTF-8");
                } catch (java.io.UnsupportedEncodingException e) {
                    redirectUrl += (hasParams ? "&" : "?") + "searchQuery=" + searchQuery;
                }
            }

            res.sendRedirect(redirectUrl);
        } else if (action.equals("filter")) {
            filterCountryId = req.getParameter("countryId");

            String redirectUrl = "adminFruit";
            boolean hasParams = false;

            if (filterCountryId != null && !filterCountryId.isEmpty()) {
                try {
                    redirectUrl += "?filterCountryId=" + java.net.URLEncoder.encode(filterCountryId, "UTF-8");
                    hasParams = true;
                } catch (java.io.UnsupportedEncodingException e) {
                    redirectUrl += "?filterCountryId=" + filterCountryId;
                    hasParams = true;
                }
            }

            if (searchQuery != null && !searchQuery.isEmpty()) {
                try {
                    redirectUrl += (hasParams ? "&" : "?") + "searchQuery=" + java.net.URLEncoder.encode(searchQuery, "UTF-8");
                } catch (java.io.UnsupportedEncodingException e) {
                    redirectUrl += (hasParams ? "&" : "?") + "searchQuery=" + searchQuery;
                }
            }

            res.sendRedirect(redirectUrl);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String fruitName = req.getParameter("fruitName");
        String sourceCityId = req.getParameter("sourceCityId");

        if (sourceCityId == null || sourceCityId.isEmpty()) {
            String sourceCountryId = req.getParameter("sourceCountryId");
            ArrayList<CityBean> citiesInCountry = cityDB.getCitiesByCountryId(sourceCountryId);
            if (citiesInCountry != null && !citiesInCountry.isEmpty()) {
                sourceCityId = citiesInCountry.get(0).getCityId();
            }
        }

        FruitBean fruit = new FruitBean();

        if (req.getParameter("isEdit") == null) {
            String fruitId = generateFruitId();
            fruit.setFruitId(fruitId);
            fruit.setFruitName(fruitName);
            fruit.setSourceCityId(sourceCityId);
            db.addFruit(fruit);
        } else {
            String fruitId = req.getParameter("fruitId");
            fruit.setFruitId(fruitId);
            fruit.setFruitName(fruitName);
            fruit.setSourceCityId(sourceCityId);
            db.editFruit(fruit);
        }

        String filterCountryId = req.getParameter("filterCountryId");
        String searchQuery = req.getParameter("searchQuery");
        StringBuilder redirectUrl = new StringBuilder("adminFruit");

        boolean hasParams = false;
        if (filterCountryId != null && !filterCountryId.isEmpty()) {
            try {
                redirectUrl.append("?filterCountryId=").append(java.net.URLEncoder.encode(filterCountryId, "UTF-8"));
                hasParams = true;
            } catch (java.io.UnsupportedEncodingException e) {
                redirectUrl.append("?filterCountryId=").append(filterCountryId);
                hasParams = true;
            }
        }

        if (searchQuery != null && !searchQuery.isEmpty()) {
            try {
                if (hasParams) {
                    redirectUrl.append("&searchQuery=");
                } else {
                    redirectUrl.append("?searchQuery=");
                }
                redirectUrl.append(java.net.URLEncoder.encode(searchQuery, "UTF-8"));
            } catch (java.io.UnsupportedEncodingException e) {
                if (hasParams) {
                    redirectUrl.append("&searchQuery=");
                } else {
                    redirectUrl.append("?searchQuery=");
                }
                redirectUrl.append(searchQuery);
            }
        }

        res.sendRedirect(redirectUrl.toString());
    }

    private void listFruits(HttpServletRequest req, HttpServletResponse res, String filterCountryId) throws ServletException, IOException {
        ArrayList<FruitBean> allFruits = db.getAllFruits();
        ArrayList<CountryBean> countries = countryDB.getAllCountries();
        ArrayList<CityBean> cities = cityDB.getAllCities();

        String searchQuery = req.getParameter("searchQuery");

        Map<String, String> countryMap = new HashMap<>();
        for (CountryBean country : countries) {
            countryMap.put(country.getCountryId(), country.getCountryName());
        }

        Map<String, String> cityMap = new HashMap<>();
        Map<String, String> cityCountryMap = new HashMap<>();
        for (CityBean city : cities) {
            cityMap.put(city.getCityId(), city.getCityName());
            cityCountryMap.put(city.getCityId(), city.getCountryId());
        }

        ArrayList<FruitBean> filteredFruits = new ArrayList<>();

        for (FruitBean fruit : allFruits) {
            boolean matchesCountry = true;
            boolean matchesSearch = true;

            if (filterCountryId != null && !filterCountryId.isEmpty()) {
                String cityId = fruit.getSourceCityId();
                if (cityId != null && cityCountryMap.containsKey(cityId)) {
                    String fruitCountryId = cityCountryMap.get(cityId);
                    matchesCountry = fruitCountryId.equals(filterCountryId);
                } else {
                    matchesCountry = false;
                }
            }

            if (searchQuery != null && !searchQuery.isEmpty()) {
                searchQuery = searchQuery.toLowerCase();
                String fruitId = fruit.getFruitId().toLowerCase();
                String fruitName = fruit.getFruitName().toLowerCase();
                String cityName = cityMap.getOrDefault(fruit.getSourceCityId(), "").toLowerCase();
                String countryId = cityCountryMap.getOrDefault(fruit.getSourceCityId(), "");
                String countryName = countryMap.getOrDefault(countryId, "").toLowerCase();

                matchesSearch = fruitId.contains(searchQuery) || fruitName.contains(searchQuery) || cityName.contains(searchQuery) || countryName.contains(searchQuery);
            }

            if (matchesCountry && matchesSearch) {
                filteredFruits.add(fruit);
            }
        }
        if (filterCountryId != null && !filterCountryId.isEmpty()) {
            req.setAttribute("filterCountryId", filterCountryId);
        }

        req.setAttribute("fruits", filteredFruits);
        req.setAttribute("countryMap", countryMap);
        req.setAttribute("cityMap", cityMap);
        req.setAttribute("cityCountryMap", cityCountryMap);
        String sourceCountryId = req.getParameter("sourceCountryId");
        if (sourceCountryId != null && !sourceCountryId.isEmpty()) {
            req.setAttribute("selectedCountryId", sourceCountryId);
            if (req.getAttribute("citiesInCountry") == null) {
                ArrayList<CityBean> citiesInCountry = cityDB.getCitiesByCountryId(sourceCountryId);
                req.setAttribute("citiesInCountry", citiesInCountry);
                if (req.getAttribute("editFruit") == null) {
                    FruitBean tempFruit = new FruitBean();
                    String fruitName = req.getParameter("fruitName");
                    if (fruitName != null && !fruitName.isEmpty()) {
                        tempFruit.setFruitName(fruitName);
                    }
                    if (citiesInCountry != null && !citiesInCountry.isEmpty()) {
                        tempFruit.setSourceCityId(citiesInCountry.get(0).getCityId());
                    }

                    req.setAttribute("editFruit", tempFruit);
                }
            }
        }

        req.setAttribute("totalFilteredFruits", filteredFruits.size());
        req.getRequestDispatcher("adminFruit.jsp").forward(req, res);
    }

    private String generateFruitId() {
        ArrayList<FruitBean> fruits = db.getAllFruits();
        int maxId = 0;

        for (FruitBean fruit : fruits) {
            String id = fruit.getFruitId();
            if (id != null && id.startsWith("F")) {
                try {
                    int numericPart = Integer.parseInt(id.substring(1));
                    if (numericPart > maxId) {
                        maxId = numericPart;
                    }
                } catch (NumberFormatException e) {
                }
            }
        }

        return "F" + String.format("%03d", maxId + 1);
    }
}