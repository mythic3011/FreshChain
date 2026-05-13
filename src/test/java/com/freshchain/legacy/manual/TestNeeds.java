package com.freshchain.legacy.manual;

import com.freshchain.bean.CountryFruitNeedBean;
import com.freshchain.bean.CountryFruitStockBean;
import com.freshchain.bean.StockBean;
import com.freshchain.db.StockDB;

import java.util.List;

public class TestNeeds {
    public static void main(String[] args) {
        StockDB db = new StockDB("jdbc:mysql://localhost:3306/itp4511_db", "root", "");
        List<StockBean> allStock = db.getStocksByLocation("L001");
        List<CountryFruitNeedBean> needsByCountry = db.getTotalNeedsByCountry();
        List<CountryFruitStockBean> stockByCountry = db.getTotalStockByCountry();

        System.out.println("All stock: " + allStock);
        System.out.println("Needs by country: " + needsByCountry);
        System.out.println("Stock by country: " + stockByCountry);
    }
}
