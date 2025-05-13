package ict.servlet;

import ict.bean.DeliveryBean;
import ict.db.DeliveryDB;
import ict.db.ShopDB;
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
import java.io.PrintWriter;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;
import java.util.List;

@WebServlet(name = "HandleConsumptionReportServlet", urlPatterns = {"/consumptionReport"})
public class HandleConsumptionReportServlet extends HttpServlet {
    private DeliveryDB deliveryDB;
    private ShopDB shopDB;
    private CityDB cityDB;
    private CountryDB countryDB;

    @Override
    public void init() {
        String dbUrl = getServletContext().getInitParameter("dbUrl");
        String dbUser = getServletContext().getInitParameter("dbUser");
        String dbPassword = getServletContext().getInitParameter("dbPassword");
        deliveryDB = new DeliveryDB(dbUrl, dbUser, dbPassword);
        shopDB = new ShopDB(dbUrl, dbUser, dbPassword);
        cityDB = new CityDB(dbUrl, dbUser, dbPassword);
        countryDB = new CountryDB(dbUrl, dbUser, dbPassword);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");
        
        if ("downloadCsv".equals(action)) {
            downloadCsvReport(request, response);
            return;
        }
        
        String filterType = request.getParameter("filterType");
        String filterValue = request.getParameter("filterValue");
        String season = request.getParameter("season");
        
        ArrayList<DeliveryBean> consumptionRecords = queryConsumptionRecords(filterType, filterValue, season);
        HashMap<String, Integer> seasonalConsumption = calculateSeasonalConsumption(consumptionRecords);
        HashMap<String, Double> skuForecast = calculateSKUForecast(consumptionRecords);
        
        request.setAttribute("consumptionRecords", consumptionRecords);
        request.setAttribute("seasonalConsumption", seasonalConsumption);
        request.setAttribute("skuForecast", skuForecast);
        
        RequestDispatcher dispatcher = request.getRequestDispatcher("consumptionReport.jsp");
        dispatcher.forward(request, response);
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        doGet(request, response);
    }
    
    private ArrayList<DeliveryBean> queryConsumptionRecords(String filterType, String filterValue, String season) {
        ArrayList<DeliveryBean> allDeliveries = new ArrayList<>();
        try {
            allDeliveries = (ArrayList<DeliveryBean>) deliveryDB.getAllDeliveries();
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
        
        if (filterType == null && filterValue == null && season == null) {
            return allDeliveries;
        }
        
        ArrayList<DeliveryBean> filteredDeliveries = new ArrayList<>();
        
        for (DeliveryBean delivery : allDeliveries) {
            boolean matchesFilter = true;
            boolean matchesSeason = true;
            
            // Filter by location
            if (filterType != null && filterValue != null && !filterValue.trim().isEmpty()) {
                String locationId = "";
                
                if ("shop".equals(filterType)) {
                    locationId = delivery.getToLocation();
                    matchesFilter = shopDB.getShopById(locationId) != null && 
                                  shopDB.getShopById(locationId).getShopName().toLowerCase().contains(filterValue.toLowerCase());
                } else if ("city".equals(filterType)) {
                    String shopId = delivery.getToLocation();
                    String cityId = shopDB.getShopById(shopId) != null ? shopDB.getShopById(shopId).getCityId() : "";
                    matchesFilter = cityDB.getCityById(cityId) != null && 
                                  cityDB.getCityById(cityId).getCityName().toLowerCase().contains(filterValue.toLowerCase());
                } else if ("country".equals(filterType)) {
                    String shopId = delivery.getToLocation();
                    String cityId = shopDB.getShopById(shopId) != null ? shopDB.getShopById(shopId).getCityId() : "";
                    String countryId = cityDB.getCityById(cityId) != null ? cityDB.getCityById(cityId).getCountryId() : "";
                    matchesFilter = countryDB.getCountryById(countryId) != null && 
                                  countryDB.getCountryById(countryId).getCountryName().toLowerCase().contains(filterValue.toLowerCase());
                }
            }
            
            // Filter by season
            if (season != null && !"all".equals(season)) {
                Timestamp deliveredTime = delivery.getDeliveredTime();
                if (deliveredTime != null) {
                    Calendar calendar = Calendar.getInstance();
                    calendar.setTimeInMillis(deliveredTime.getTime());
                    int month = calendar.get(Calendar.MONTH);
                    
                    String deliverySeason = "";
                    if (month >= 2 && month <= 4) {
                        deliverySeason = "spring";
                    } else if (month >= 5 && month <= 7) {
                        deliverySeason = "summer";
                    } else if (month >= 8 && month <= 10) {
                        deliverySeason = "fall";
                    } else {
                        deliverySeason = "winter";
                    }
                    
                    matchesSeason = season.equals(deliverySeason);
                } else {
                    matchesSeason = false; // Not delivered yet
                }
            }
            
            if (matchesFilter && matchesSeason) {
                filteredDeliveries.add(delivery);
            }
        }
        
        return filteredDeliveries;
    }
    
    private HashMap<String, Integer> calculateSeasonalConsumption(ArrayList<DeliveryBean> deliveries) {
        HashMap<String, Integer> seasonalMap = new HashMap<>();
        seasonalMap.put("Spring", 0);
        seasonalMap.put("Summer", 0);
        seasonalMap.put("Fall", 0);
        seasonalMap.put("Winter", 0);
        
        for (DeliveryBean delivery : deliveries) {
            Timestamp deliveredTime = delivery.getDeliveredTime();
            if (deliveredTime != null) {
                Calendar calendar = Calendar.getInstance();
                calendar.setTimeInMillis(deliveredTime.getTime());
                int month = calendar.get(Calendar.MONTH);
                
                if (month >= 2 && month <= 4) {
                    seasonalMap.put("Spring", seasonalMap.get("Spring") + 1);
                } else if (month >= 5 && month <= 7) {
                    seasonalMap.put("Summer", seasonalMap.get("Summer") + 1);
                } else if (month >= 8 && month <= 10) {
                    seasonalMap.put("Fall", seasonalMap.get("Fall") + 1);
                } else {
                    seasonalMap.put("Winter", seasonalMap.get("Winter") + 1);
                }
            }
        }
        
        return seasonalMap;
    }
    
    private HashMap<String, Double> calculateSKUForecast(ArrayList<DeliveryBean> deliveries) {
        HashMap<String, Double> forecast = new HashMap<>();
        HashMap<String, Integer> fruitCount = new HashMap<>();
        HashMap<String, Long> totalDeliveryTime = new HashMap<>();
        
        for (DeliveryBean delivery : deliveries) {
            if (delivery.getDeliveredTime() != null && delivery.getDeliveredAt() != null) {
                String fruitId = delivery.getFruitId();
                
                long deliveryTimeMs = delivery.getDeliveredTime().getTime() - delivery.getDeliveredAt().getTime();
                double deliveryTimeDays = deliveryTimeMs / (1000.0 * 60 * 60 * 24);
                
                if (fruitCount.containsKey(fruitId)) {
                    fruitCount.put(fruitId, fruitCount.get(fruitId) + 1);
                    totalDeliveryTime.put(fruitId, totalDeliveryTime.get(fruitId) + deliveryTimeMs);
                } else {
                    fruitCount.put(fruitId, 1);
                    totalDeliveryTime.put(fruitId, deliveryTimeMs);
                }
            }
        }
        
        for (String fruitId : fruitCount.keySet()) {
            int count = fruitCount.get(fruitId);
            long totalTime = totalDeliveryTime.get(fruitId);
            
            double avgDeliveryTimeDays = (totalTime / count) / (1000.0 * 60 * 60 * 24);
            double skuPerDay = 1.0 / avgDeliveryTimeDays;
            
            forecast.put(fruitId, skuPerDay);
        }
        
        return forecast;
    }
    
    private void downloadCsvReport(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String filterType = request.getParameter("filterType");
        String filterValue = request.getParameter("filterValue");
        String season = request.getParameter("season");
        
        ArrayList<DeliveryBean> consumptionRecords = queryConsumptionRecords(filterType, filterValue, season);
        
        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=\"consumption_report.csv\"");
        
        PrintWriter writer = response.getWriter();
        
        writer.println("Delivery ID,Fruit ID,From Location,To Location,Delivered At,Status");
        
        for (DeliveryBean delivery : consumptionRecords) {
            StringBuilder line = new StringBuilder();
            line.append(delivery.getDeliveryId()).append(",");
            line.append(delivery.getFruitId()).append(",");
            line.append(delivery.getFromLocation()).append(",");
            line.append(delivery.getToLocation()).append(",");
            line.append(delivery.getDeliveredAt()).append(",");
            line.append(delivery.getDeliveredTime() != null ? "Delivered" : "Delivering");
            
            writer.println(line.toString());
        }
        
        writer.flush();
        writer.close();
    }
}
