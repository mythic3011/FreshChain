package ict.servlet;

import ict.bean.CityBean;
import ict.bean.CountryBean;
import ict.db.CityDB;
import ict.db.CountryDB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.stream.Collectors;

@WebServlet(name = "HandleCityServlet", urlPatterns = {"/city"})
public class HandleCityServlet extends HttpServlet {
    private CityDB cityDb;
    private CountryDB countryDb;

    @Override
    public void init() {
        String dburl = getServletContext().getInitParameter("dbUrl");
        String dbUser = getServletContext().getInitParameter("dbUser");
        String dbPassword = getServletContext().getInitParameter("dbPassword");
        cityDb = new CityDB(dburl, dbUser, dbPassword);
        countryDb = new CountryDB(dburl, dbUser, dbPassword);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String action = req.getParameter("action");
        String countryId = req.getParameter("countryId");

        if (action == null) {
            ArrayList<CountryBean> countries = countryDb.getAllCountries();
            ArrayList<CityBean> cities;

            if (countryId != null && !countryId.isEmpty()) {
                cities = cityDb.getCitiesByCountryId(countryId);
                req.setAttribute("filterCountryId", countryId);
            } else {
                cities = cityDb.getAllCities();
            }

            String search = req.getParameter("search");
            if (search != null && !search.isEmpty()) {
                final String searchLower = search.toLowerCase();
                cities = cities.stream().filter(c -> c.getCityId().toLowerCase().contains(searchLower) || c.getCityName().toLowerCase().contains(searchLower)).collect(Collectors.toCollection(ArrayList::new));
            }

            HashMap<String, String> countryMap = new HashMap<>();
            for (CountryBean country : countries) {
                countryMap.put(country.getCountryId(), country.getCountryName());
            }

            req.setAttribute("cities", cities);
            req.setAttribute("countryMap", countryMap);
            req.getRequestDispatcher("/admin/admin/cityManagement.jsp").forward(req, res);
        } else if (action.equals("add")) {
            ArrayList<CountryBean> countries = countryDb.getAllCountries();
            req.setAttribute("countries", countries);
            req.getRequestDispatcher("/admin/admin/addCity.jsp").forward(req, res);
        } else if (action.equals("edit")) {
            String cityId = req.getParameter("id");
            CityBean city = cityDb.getAllCities().stream().filter(c -> c.getCityId().equals(cityId)).findFirst().orElse(null);
            req.setAttribute("editCity", city);
            ArrayList<CountryBean> countries = countryDb.getAllCountries();
            req.setAttribute("countries", countries);
            req.getRequestDispatcher("/admin/admin/editCity.jsp").forward(req, res);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String action = req.getParameter("action");
        HttpSession session = req.getSession();

        if (action.equals("selectCountry")) {
            String countryId = req.getParameter("countryId");
            session.setAttribute("newCityCountryId", countryId);
            req.setAttribute("step", "cityDetails");
            req.getRequestDispatcher("/admin/admin/addCity.jsp").forward(req, res);
        } else if (action.equals("createCity")) {
            String countryId = req.getParameter("countryId");
            if (countryId == null || countryId.isEmpty()) {
                countryId = (String) session.getAttribute("newCityCountryId");
            }
            String cityName = req.getParameter("cityName");

            if (countryId != null && cityName != null) {
                String baseId = cityName.length() >= 3 ? cityName.substring(0, 3).toUpperCase() : cityName.toUpperCase();
                ArrayList<CityBean> existingCities = cityDb.getAllCities();
                String cityId = baseId;
                int suffix = 1;

                while (true) {
                    boolean idExists = false;
                    for (CityBean c : existingCities) {
                        if (c.getCityId().equals(cityId)) {
                            idExists = true;
                            break;
                        }
                    }
                    if (!idExists) {
                        break;
                    }
                    cityId = baseId + suffix;
                    suffix++;
                }

                CityBean city = new CityBean();
                city.setCityId(cityId);
                city.setCityName(cityName);
                city.setCountryId(countryId);

                cityDb.addCity(city);
                session.removeAttribute("newCityCountryId");
                res.sendRedirect("city");
            } else {
                req.setAttribute("error", "Missing required information for city creation.");
                req.setAttribute("step", "cityDetails");
                req.getRequestDispatcher("/admin/admin/addCity.jsp").forward(req, res);
            }
        } else if (action.equals("selectCountry-edit")) {
            String cityId = req.getParameter("cityId");
            String cityName = req.getParameter("cityName");
            String countryId = req.getParameter("countryId");
            session.setAttribute("editCityId", cityId);
            session.setAttribute("editCityName", cityName);
            session.setAttribute("editCityCountryId", countryId);
            req.setAttribute("step", "cityDetails");
            req.getRequestDispatcher("/admin/admin/editCity.jsp").forward(req, res);
        } else if (action.equals("updateCity")) {
            String cityId = req.getParameter("cityId");
            if (cityId == null || cityId.isEmpty()) {
                cityId = (String) session.getAttribute("editCityId");
            }
            String cityName = req.getParameter("cityName");
            String countryId = req.getParameter("countryId");
            if (countryId == null || countryId.isEmpty()) {
                countryId = (String) session.getAttribute("editCityCountryId");
            }

            if (cityId != null && cityName != null && countryId != null) {
                CityBean city = new CityBean();
                city.setCityId(cityId);
                city.setCityName(cityName);
                city.setCountryId(countryId);

                cityDb.updateCity(city);
                session.removeAttribute("editCityId");
                session.removeAttribute("editCityName");
                session.removeAttribute("editCityCountryId");
                res.sendRedirect("city");
            } else {
                req.setAttribute("error", "Missing required information for city update.");
                req.setAttribute("step", "cityDetails");
                req.getRequestDispatcher("/admin/admin/editCity.jsp").forward(req, res);
            }
        } else if (action.equals("delete")) {
            String cityId = req.getParameter("id");
            cityDb.deleteCity(cityId);
            res.sendRedirect("city");
        }
    }
}
