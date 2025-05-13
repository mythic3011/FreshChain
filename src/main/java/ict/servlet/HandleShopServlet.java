package ict.servlet;

import ict.bean.ShopBean;
import ict.bean.CityBean;
import ict.bean.CountryBean;
import ict.db.ShopDB;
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

@WebServlet(name = "HandleShopServlet", urlPatterns = {"/shop"})
public class HandleShopServlet extends HttpServlet {
    private ShopDB shopDb;
    private CityDB cityDb;
    private CountryDB countryDb;

    @Override
    public void init() {
        String dburl = getServletContext().getInitParameter("dbUrl");
        String dbUser = getServletContext().getInitParameter("dbUser");
        String dbPassword = getServletContext().getInitParameter("dbPassword");
        shopDb = new ShopDB(dburl, dbUser, dbPassword);
        cityDb = new CityDB(dburl, dbUser, dbPassword);
        countryDb = new CountryDB(dburl, dbUser, dbPassword);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String action = req.getParameter("action");

        if (action == null) {
            ArrayList<ShopBean> shops = shopDb.getAllShops();
            
            String search = req.getParameter("search");
            if (search != null && !search.isEmpty()) {
                ArrayList<ShopBean> filtered = new ArrayList<>();
                String searchLower = search.toLowerCase();
                for (ShopBean s : shops) {
                    if (s.getShopId().toLowerCase().contains(searchLower) || 
                        s.getShopName().toLowerCase().contains(searchLower)) {
                        filtered.add(s);
                    }
                }
                shops = filtered;
            }

            ArrayList<CityBean> cities = cityDb.getAllCities();
            ArrayList<CountryBean> countries = countryDb.getAllCountries();
            HashMap<String, String> cityMap = new HashMap<>();
            HashMap<String, String> countryMap = new HashMap<>();
            HashMap<String, String> cityCountryMap = new HashMap<>();
            
            for (CityBean city : cities) {
                cityMap.put(city.getCityId(), city.getCityName());
                cityCountryMap.put(city.getCityId(), city.getCountryId());
            }
            
            for (CountryBean country : countries) {
                countryMap.put(country.getCountryId(), country.getCountryName());
            }

            req.setAttribute("shops", shops);
            req.setAttribute("cityMap", cityMap);
            req.setAttribute("countryMap", countryMap);
            req.setAttribute("cityCountryMap", cityCountryMap);
            req.getRequestDispatcher("/shopManagement.jsp").forward(req, res);
        } else if (action.equals("add")) {
            ArrayList<CountryBean> countries = countryDb.getAllCountries();
            req.setAttribute("countries", countries);
            String countryId = req.getParameter("countryId");
            if (countryId != null && !countryId.isEmpty()) {
                ArrayList<CityBean> cities = cityDb.getCitiesByCountryId(countryId);
                req.setAttribute("cities", cities);
                String shopName = req.getParameter("shopName");
                if (shopName != null && !shopName.isEmpty()) {
                    req.setAttribute("shopName", shopName);
                }
            }
            req.getRequestDispatcher("/addShop.jsp").forward(req, res);
        } else if (action.equals("edit")) {
            String shopId = req.getParameter("id");
            ArrayList<ShopBean> allShops = shopDb.getAllShops();
            ShopBean shop = null;
            for (ShopBean s : allShops) {
                if (s.getShopId().equals(shopId)) {
                    shop = s;
                    break;
                }
            }
            req.setAttribute("editShop", shop);
            ArrayList<CountryBean> countries = countryDb.getAllCountries();
            req.setAttribute("countries", countries);
            ArrayList<CityBean> cities = cityDb.getAllCities();
            req.setAttribute("cities", cities);
            req.getRequestDispatcher("/editShop.jsp").forward(req, res);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String action = req.getParameter("action");

        if (action.equals("create")) {
            String shopName = req.getParameter("shopName");
            String countryId = req.getParameter("countryId");
            String cityId = req.getParameter("cityId");

            if (shopName != null && countryId != null && cityId != null) {
                ArrayList<ShopBean> existingShops = shopDb.getAllShops();
                String shopId = "S001";
                int maxNumericSuffix = 0;

                for (ShopBean s : existingShops) {
                    if (s.getShopId().startsWith("S")) {
                        try {
                            int numericSuffix = Integer.parseInt(s.getShopId().substring(1));
                            if (numericSuffix > maxNumericSuffix) {
                                maxNumericSuffix = numericSuffix;
                            }
                        } catch (NumberFormatException e) {
                        }
                    }
                }
                
                shopId = "S" + String.format("%03d", maxNumericSuffix + 1);
                ShopBean shop = new ShopBean();
                shop.setShopId(shopId);
                shop.setShopName(shopName);
                shop.setCityId(cityId);

                shopDb.addShop(shop);
                res.sendRedirect("shop");
            } else {
                req.setAttribute("error", "Missing required information for shop creation.");
                ArrayList<CountryBean> countries = countryDb.getAllCountries();
                req.setAttribute("countries", countries);
                if (countryId != null && !countryId.isEmpty()) {
                    ArrayList<CityBean> cities = cityDb.getCitiesByCountryId(countryId);
                    req.setAttribute("cities", cities);
                }
                req.getRequestDispatcher("/addShop.jsp").forward(req, res);
            }
        } else if (action.equals("update")) {
            String shopId = req.getParameter("shopId");
            String shopName = req.getParameter("shopName");
            String countryId = req.getParameter("countryId");
            String cityId = req.getParameter("cityId");

            if (shopId != null && shopName != null && countryId != null && cityId != null) {
                ShopBean shop = new ShopBean();
                shop.setShopId(shopId);
                shop.setShopName(shopName);
                shop.setCityId(cityId);

                shopDb.updateShop(shop);
                res.sendRedirect("shop");
            } else {
                req.setAttribute("error", "Missing required information for shop update.");
                ArrayList<ShopBean> allShops = shopDb.getAllShops();
                ShopBean shop = null;
                for (ShopBean s : allShops) {
                    if (s.getShopId().equals(shopId)) {
                        shop = s;
                        break;
                    }
                }
                req.setAttribute("editShop", shop);
                ArrayList<CountryBean> countries = countryDb.getAllCountries();
                req.setAttribute("countries", countries);
                ArrayList<CityBean> cities = cityDb.getAllCities();
                req.setAttribute("cities", cities);
                req.getRequestDispatcher("/editShop.jsp").forward(req, res);
            }
        } else if (action.equals("delete")) {
            String shopId = req.getParameter("id");
            shopDb.deleteShop(shopId);
            res.sendRedirect("shop");
        }
    }
}
