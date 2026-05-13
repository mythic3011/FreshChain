package ict.servlet;

import ict.bean.CityBean;
import ict.bean.CountryBean;
import ict.bean.WarehouseBean;
import ict.db.CityDB;
import ict.db.CountryDB;
import ict.db.WarehouseDB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;

@WebServlet(name = "HandleWarehouseServlet", urlPatterns = {"/warehouse"})
public class HandleWarehouseServlet extends HttpServlet {
    private WarehouseDB warehouseDb;
    private CityDB cityDb;
    private CountryDB countryDb;

    @Override
    public void init() {
        String dburl = getServletContext().getInitParameter("dbUrl");
        String dbUser = getServletContext().getInitParameter("dbUser");
        String dbPassword = getServletContext().getInitParameter("dbPassword");
        warehouseDb = new WarehouseDB(dburl, dbUser, dbPassword);
        cityDb = new CityDB(dburl, dbUser, dbPassword);
        countryDb = new CountryDB(dburl, dbUser, dbPassword);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String action = req.getParameter("action");
        String isCentralParam = req.getParameter("isCentral");

        if (action == null) {
            ArrayList<WarehouseBean> warehouses = warehouseDb.getAllWarehouses();
            ArrayList<CityBean> cities = cityDb.getAllCities();
            ArrayList<CountryBean> countries = countryDb.getAllCountries();
            HashMap<String, String> cityMap = new HashMap<>();
            HashMap<String, String> countryMap = new HashMap<>();
            HashMap<String, String> cityToCountryMap = new HashMap<>();
            for (CityBean city : cities) {
                cityMap.put(city.getCityId(), city.getCityName());
                if (city.getCountryId() != null) {
                    cityToCountryMap.put(city.getCityId(), city.getCountryId());
                }
            }
            for (CountryBean country : countries) {
                countryMap.put(country.getCountryId(), country.getCountryName());
            }
            for (WarehouseBean w : warehouses) {
                if (w.getCountryId() == null || w.getCountryId().isEmpty()) {
                    String cityId = w.getCityId();
                    if (cityId != null && cityToCountryMap.containsKey(cityId)) {
                        w.setCountryId(cityToCountryMap.get(cityId));
                    }
                }
            }
            if (isCentralParam != null && !isCentralParam.isEmpty()) {
                boolean isCentral = Boolean.parseBoolean(isCentralParam);
                ArrayList<WarehouseBean> filteredWarehouses = new ArrayList<>();
                for (WarehouseBean w : warehouses) {
                    if (w.isCentral() == isCentral) {
                        filteredWarehouses.add(w);
                    }
                }
                warehouses = filteredWarehouses;
            }

            String search = req.getParameter("search");
            if (search != null && !search.isEmpty()) {
                ArrayList<WarehouseBean> filtered = new ArrayList<>();
                String searchLower = search.toLowerCase();
                for (WarehouseBean w : warehouses) {
                    if (w.getWarehouseId().toLowerCase().contains(searchLower) ||
                            w.getWarehouseName().toLowerCase().contains(searchLower)) {
                        filtered.add(w);
                    }
                }
                warehouses = filtered;
            }

            req.setAttribute("warehouses", warehouses);
            req.setAttribute("cityMap", cityMap);
            req.setAttribute("countryMap", countryMap);
            req.getRequestDispatcher("/warehouse/warehouse/warehouseManagement.jsp").forward(req, res);
        } else if (action.equals("add")) {
            ArrayList<CountryBean> countries = countryDb.getAllCountries();
            req.setAttribute("countries", countries);
            String countryId = req.getParameter("countryId");
            if (countryId != null && !countryId.isEmpty()) {
                ArrayList<CityBean> cities = cityDb.getCitiesByCountryId(countryId);
                req.setAttribute("cities", cities);
                String warehouseName = req.getParameter("warehouseName");
                if (warehouseName != null && !warehouseName.isEmpty()) {
                    req.setAttribute("warehouseName", warehouseName);
                }
            }
            req.getRequestDispatcher("/warehouse/warehouse/addWarehouse.jsp").forward(req, res);
        } else if (action.equals("create")) {
            req.setAttribute("error", "Invalid request method for creating a warehouse. Please use the form to submit.");
            ArrayList<CountryBean> countries = countryDb.getAllCountries();
            req.setAttribute("countries", countries);
            req.getRequestDispatcher("/warehouse/warehouse/addWarehouse.jsp").forward(req, res);
        } else if (action.equals("edit")) {
            String warehouseId = req.getParameter("id");
            ArrayList<WarehouseBean> allWarehouses = warehouseDb.getAllWarehouses();
            WarehouseBean warehouse = null;
            for (WarehouseBean w : allWarehouses) {
                if (w.getWarehouseId().equals(warehouseId)) {
                    warehouse = w;
                    break;
                }
            }
            req.setAttribute("editWarehouse", warehouse);
            ArrayList<CountryBean> countries = countryDb.getAllCountries();
            req.setAttribute("countries", countries);
            ArrayList<CityBean> cities = cityDb.getAllCities();
            req.setAttribute("cities", cities);
            req.getRequestDispatcher("/warehouse/warehouse/editWarehouse.jsp").forward(req, res);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String action = req.getParameter("action");
        HttpSession session = req.getSession();

        if (action.equals("create")) {
            String warehouseName = req.getParameter("warehouseName");
            String countryId = req.getParameter("countryId");
            String cityId = req.getParameter("cityId");
            String isCentralParam = req.getParameter("isCentral");

            if (warehouseName != null && countryId != null && cityId != null && isCentralParam != null) {
                String baseId = warehouseName.length() >= 3 ? warehouseName.substring(0, 3).toUpperCase() : warehouseName.toUpperCase();
                ArrayList<WarehouseBean> existingWarehouses = warehouseDb.getAllWarehouses();
                String warehouseId = "W001";
                int maxNumericSuffix = 0;

                for (WarehouseBean w : existingWarehouses) {
                    if (w.getWarehouseId().startsWith("W")) {
                        try {
                            int numericSuffix = Integer.parseInt(w.getWarehouseId().substring(1));
                            if (numericSuffix > maxNumericSuffix) {
                                maxNumericSuffix = numericSuffix;
                            }
                        } catch (NumberFormatException e) {
                        }
                    }
                }

                warehouseId = "W" + String.format("%03d", maxNumericSuffix + 1);

                WarehouseBean warehouse = new WarehouseBean();
                warehouse.setWarehouseId(warehouseId);
                warehouse.setWarehouseName(warehouseName);
                warehouse.setCityId(cityId);
                warehouse.setCountryId(countryId);
                warehouse.setCentral(Boolean.parseBoolean(isCentralParam));

                warehouseDb.addWarehouse(warehouse);
                res.sendRedirect("warehouse");
            } else {
                req.setAttribute("error", "Missing required information for warehouse creation.");
                ArrayList<CountryBean> countries = countryDb.getAllCountries();
                req.setAttribute("countries", countries);
                if (countryId != null && !countryId.isEmpty()) {
                    ArrayList<CityBean> cities = cityDb.getCitiesByCountryId(countryId);
                    req.setAttribute("cities", cities);
                }
                req.getRequestDispatcher("/warehouse/warehouse/addWarehouse.jsp").forward(req, res);
            }
        } else if (action.equals("update")) {
            String warehouseId = req.getParameter("warehouseId");
            String warehouseName = req.getParameter("warehouseName");
            String countryId = req.getParameter("countryId");
            String cityId = req.getParameter("cityId");
            String isCentralParam = req.getParameter("isCentral");

            if (warehouseId != null && warehouseName != null && countryId != null && cityId != null && isCentralParam != null) {
                WarehouseBean warehouse = new WarehouseBean();
                warehouse.setWarehouseId(warehouseId);
                warehouse.setWarehouseName(warehouseName);
                warehouse.setCityId(cityId);
                warehouse.setCountryId(countryId);
                warehouse.setCentral(Boolean.parseBoolean(isCentralParam));

                warehouseDb.updateWarehouse(warehouse);
                res.sendRedirect("warehouse");
            } else {
                req.setAttribute("error", "Missing required information for warehouse update.");
                ArrayList<WarehouseBean> allWarehouses = warehouseDb.getAllWarehouses();
                WarehouseBean warehouse = null;
                for (WarehouseBean w : allWarehouses) {
                    if (w.getWarehouseId().equals(warehouseId)) {
                        warehouse = w;
                        break;
                    }
                }
                req.setAttribute("editWarehouse", warehouse);
                ArrayList<CountryBean> countries = countryDb.getAllCountries();
                req.setAttribute("countries", countries);
                ArrayList<CityBean> cities = cityDb.getAllCities();
                req.setAttribute("cities", cities);
                req.getRequestDispatcher("/warehouse/warehouse/editWarehouse.jsp").forward(req, res);
            }
        } else if (action.equals("delete")) {
            String warehouseId = req.getParameter("id");
            warehouseDb.deleteWarehouse(warehouseId);
            res.sendRedirect("warehouse");
        }
    }
}
