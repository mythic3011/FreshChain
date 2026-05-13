/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.freshchain.legacy.manual;

import com.freshchain.shared.web.DomainTypes;
/**
 * @author denys
 */

import com.freshchain.bean.StockBean;
import com.freshchain.db.StockDB;

public class TestAddStock {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/ITP4511_db";
        String username = "root";
        String password = "";

        StockDB stockDB = new StockDB(url, username, password);
        stockDB.createStockTable();

        StockBean stock1 = new StockBean();
        stock1.setStockId("S001");
        stock1.setLocationType(DomainTypes.Location.SHOP);
        stock1.setLocationId("L001");
        stock1.setFruitId("F001");
        stock1.setQuantity(100);

        StockBean stock2 = new StockBean();
        stock2.setStockId("S002");
        stock2.setLocationType(DomainTypes.Location.WAREHOUSE);
        stock2.setLocationId("L002");
        stock2.setFruitId("F002");
        stock2.setQuantity(200);

        StockBean stock3 = new StockBean();
        stock3.setStockId("S003");
        stock3.setLocationType(DomainTypes.Location.SHOP);
        stock3.setLocationId("L003");
        stock3.setFruitId("F003");
        stock3.setQuantity(150);

        boolean r1 = stockDB.addStock(stock1);
        boolean r2 = stockDB.addStock(stock2);
        boolean r3 = stockDB.addStock(stock3);

        if (r1 && r2 && r3) {
            System.out.println("Sample stock records inserted successfully.");
        } else {
            System.out.println("Failed to insert stock records.");
        }
    }
}
