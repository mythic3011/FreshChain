package ict.servlet;

import ict.bean.CityBean;
import ict.bean.CountryBean;
import ict.db.CityDB;
import ict.db.CountryDB;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;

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
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        String countryId = req.getParameter("countryId");

        if (action == null) {
            ArrayList<CountryBean> countries = countryDb.getAllCountries();
            
            if (countryId != null && !countryId.isEmpty()) {
                ArrayList<CityBean> cities = cityDb.getCitiesByCountryId(countryId);
                req.setAttribute("cities", cities);
                req.setAttribute("filterCountryId", countryId);
            } else {
                ArrayList<CityBean> cities = cityDb.getAllCities();
                req.setAttribute("cities", cities);
            }
            
            HashMap<String, String> countryMap = new HashMap<>();
            for (CountryBean country : countries) {
                countryMap.put(country.getCountryId(), country.getCountryName());
            }
            
            req.setAttribute("countryMap", countryMap);
            req.getRequestDispatcher("/cityManagement.jsp").forward(req, res);
        } else if (action.equals("add")) {
            ArrayList<CountryBean> countries = countryDb.getAllCountries();
            req.setAttribute("countries", countries);
            req.getRequestDispatcher("/addCity.jsp").forward(req, res);
        } else if (action.equals("edit")) {
            String cityId = req.getParameter("id");
            CityBean city = cityDb.getAllCities()
                    .stream()
                    .filter(c -> c.getCityId().equals(cityId))
                    .findFirst()
                    .orElse(null);
            req.setAttribute("editCity", city);
            ArrayList<CountryBean> countries = countryDb.getAllCountries();
            req.setAttribute("countries", countries);
            HttpSession session = req.getSession();
            session.setAttribute("editCityId", city.getCityId());
            session.setAttribute("editCityName", city.getCityName());
            session.setAttribute("editCityCountryId", city.getCountryId());
            req.getRequestDispatcher("/editCity.jsp").forward(req, res);
        } else if (action.equals("delete")) {
            String delCityId = req.getParameter("id");
            cityDb.deleteCity(delCityId);
            res.sendRedirect("city");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        String action = req.getParameter("action");

        if (action.equals("selectCountry")) {
            String countryId = req.getParameter("countryId");
            HttpSession session = req.getSession();
            session.setAttribute("newCityCountryId", countryId);
            req.setAttribute("step", "cityDetails");
            ArrayList<CountryBean> countries = countryDb.getAllCountries();
            req.setAttribute("countries", countries);
            RequestDispatcher dispatcher = req.getRequestDispatcher("addCity.jsp");
            dispatcher.forward(req, res);
        } else if (action.equals("createCity")) {
            HttpSession session = req.getSession();
            String countryId = (String) session.getAttribute("newCityCountryId");
            String cityId = req.getParameter("cityId");
            String cityName = req.getParameter("cityName");

            CityBean city = new CityBean();
            city.setCityId(cityId);
            city.setCityName(cityName);
            city.setCountryId(countryId);

            cityDb.addCity(city);
            session.removeAttribute("newCityCountryId");
            res.sendRedirect("city");
        } else if (action.equals("selectCountry-edit")) {
            String countryId = req.getParameter("countryId");
            HttpSession session = req.getSession();
            session.setAttribute("editCityCountryId", countryId);
            req.setAttribute("step", "cityDetails");
            ArrayList<CountryBean> countries = countryDb.getAllCountries();
            req.setAttribute("countries", countries);
            RequestDispatcher dispatcher = req.getRequestDispatcher("editCity.jsp");
            dispatcher.forward(req, res);
        } else if (action.equals("updateCity")) {
            HttpSession session = req.getSession();
            String cityId = (String) session.getAttribute("editCityId");
            String cityName = req.getParameter("cityName");
            String countryId = (String) session.getAttribute("editCityCountryId");

            CityBean city = new CityBean();
            city.setCityId(cityId);
            city.setCityName(cityName);
            city.setCountryId(countryId);

            // TODO: Implement updateCity method in CityDB
            // cityDb.updateCity(city);
            session.removeAttribute("editCityId");
            session.removeAttribute("editCityName");
            session.removeAttribute("editCityCountryId");
            res.sendRedirect("city");
        }
    }
}
