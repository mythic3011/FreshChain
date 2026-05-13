package com.freshchain.reporting.service;

import com.freshchain.shared.web.DomainTypes;
import com.freshchain.bean.DeliveryBean;
import com.freshchain.reporting.repository.ConsumptionReportRepository;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;

public final class ConsumptionReportService {
    private final ConsumptionReportRepository repository;

    public ConsumptionReportService(ConsumptionReportRepository repository) {
        this.repository = repository;
    }

    public ArrayList<DeliveryBean> queryConsumptionRecords(String filterType, String filterValue, String season) {
        ArrayList<DeliveryBean> allDeliveries = new ArrayList<>(repository.getAllDeliveries());
        if (filterType == null && filterValue == null && season == null) {
            return allDeliveries;
        }

        ArrayList<DeliveryBean> filtered = new ArrayList<>();
        for (DeliveryBean delivery : allDeliveries) {
            boolean matchesFilter = matchesFilter(delivery, filterType, filterValue);
            boolean matchesSeason = matchesSeason(delivery, season);
            if (matchesFilter && matchesSeason) {
                filtered.add(delivery);
            }
        }
        return filtered;
    }

    public HashMap<String, Integer> calculateSeasonalConsumption(List<DeliveryBean> deliveries) {
        HashMap<String, Integer> seasonalMap = new HashMap<>();
        seasonalMap.put("Spring", 0);
        seasonalMap.put("Summer", 0);
        seasonalMap.put("Fall", 0);
        seasonalMap.put("Winter", 0);

        for (DeliveryBean delivery : deliveries) {
            String season = resolveSeason(delivery.getDeliveredTime());
            if (season != null) {
                seasonalMap.put(season, seasonalMap.get(season) + 1);
            }
        }
        return seasonalMap;
    }

    public HashMap<String, Double> calculateSkuForecast(List<DeliveryBean> deliveries) {
        HashMap<String, Double> forecast = new HashMap<>();
        HashMap<String, Integer> fruitCount = new HashMap<>();
        HashMap<String, Long> totalDeliveryTime = new HashMap<>();

        for (DeliveryBean delivery : deliveries) {
            if (delivery.getDeliveredTime() == null || delivery.getDeliveredAt() == null) {
                continue;
            }
            String fruitId = delivery.getFruitId();
            long deliveryTimeMs = delivery.getDeliveredTime().getTime() - delivery.getDeliveredAt().getTime();
            fruitCount.put(fruitId, fruitCount.getOrDefault(fruitId, 0) + 1);
            totalDeliveryTime.put(fruitId, totalDeliveryTime.getOrDefault(fruitId, 0L) + deliveryTimeMs);
        }

        for (String fruitId : fruitCount.keySet()) {
            int count = fruitCount.get(fruitId);
            long totalTime = totalDeliveryTime.get(fruitId);
            double avgDeliveryTimeDays = ((double) totalTime / count) / (1000.0 * 60 * 60 * 24);
            if (avgDeliveryTimeDays > 0) {
                forecast.put(fruitId, 1.0 / avgDeliveryTimeDays);
            }
        }
        return forecast;
    }

    private boolean matchesFilter(DeliveryBean delivery, String filterType, String filterValue) {
        if (filterType == null || filterValue == null || filterValue.trim().isEmpty()) {
            return true;
        }

        if ("shop".equals(filterType)) {
            return repository.getShopById(delivery.getToLocation())
                    .map(shop -> shop.getShopName() != null && shop.getShopName().toLowerCase().contains(filterValue.toLowerCase()))
                    .orElse(false);
        }

        if (DomainTypes.FlowStep.CITY.equals(filterType)) {
            return repository.getShopById(delivery.getToLocation())
                    .flatMap(shop -> repository.getCityById(shop.getCityId()))
                    .map(city -> city.getCityName() != null && city.getCityName().toLowerCase().contains(filterValue.toLowerCase()))
                    .orElse(false);
        }

        if (DomainTypes.FlowStep.COUNTRY.equals(filterType)) {
            return repository.getShopById(delivery.getToLocation())
                    .flatMap(shop -> repository.getCityById(shop.getCityId()))
                    .flatMap(city -> repository.getCountryById(city.getCountryId()))
                    .map(country -> country.getCountryName() != null && country.getCountryName().toLowerCase().contains(filterValue.toLowerCase()))
                    .orElse(false);
        }

        return true;
    }

    private boolean matchesSeason(DeliveryBean delivery, String season) {
        if (season == null || "all".equals(season)) {
            return true;
        }
        String resolved = resolveSeason(delivery.getDeliveredTime());
        if (resolved == null) {
            return false;
        }
        return season.equalsIgnoreCase(resolved.toLowerCase());
    }

    private String resolveSeason(Timestamp deliveredTime) {
        if (deliveredTime == null) {
            return null;
        }
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(deliveredTime.getTime());
        int month = calendar.get(Calendar.MONTH);
        if (month >= 2 && month <= 4) {
            return "Spring";
        }
        if (month >= 5 && month <= 7) {
            return "Summer";
        }
        if (month >= 8 && month <= 10) {
            return "Fall";
        }
        return "Winter";
    }
}
