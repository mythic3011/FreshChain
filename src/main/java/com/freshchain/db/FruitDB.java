/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.freshchain.db;

/**
 * @author denys
 */

import com.freshchain.bean.FruitBean;
import com.freshchain.bean.FruitLocationBean;
import com.freshchain.bean.StockBean;

import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.Map;

public class FruitDB {
    private String dburl;
    private String dbUser;
    private String dbPassword;

    public FruitDB(String dburl, String dbUser, String dbPassword) {
        this.dburl = dburl;
        this.dbUser = dbUser;
        this.dbPassword = dbPassword;
    }

    private Connection getConnection() throws SQLException, IOException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(dburl, dbUser, dbPassword);
        } catch (ClassNotFoundException e) {
            throw new IOException("JDBC Driver not found", e);
        }
    }

    public void createFruitTable() {
        String sql = "CREATE TABLE IF NOT EXISTS fruit ("
                + "fruit_id CHAR(5) NOT NULL UNIQUE,"
                + "fruit_name VARCHAR(100) NOT NULL,"
                + "source_city_id VARCHAR(50),"
                + "PRIMARY KEY (fruit_id))";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public boolean addFruit(FruitBean fruit) {
        String sql = "INSERT INTO fruit (fruit_id, fruit_name, source_city_id) VALUES (?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, fruit.getFruitId());
            ps.setString(2, fruit.getFruitName());
            ps.setString(3, fruit.getSourceCityId());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean removeFruit(String fruitId) {
        String sql = "DELETE FROM fruit WHERE fruit_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, fruitId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean editFruit(FruitBean fruit) {
        String sql = "UPDATE fruit SET fruit_name = ?, source_city_id = ? WHERE fruit_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, fruit.getFruitName());
            ps.setString(2, fruit.getSourceCityId());
            ps.setString(3, fruit.getFruitId());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public ArrayList<FruitBean> getAllFruits() {
        ArrayList<FruitBean> fruits = new ArrayList<>();
        String sql = "SELECT * FROM fruit";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                FruitBean fruit = new FruitBean();
                fruit.setFruitId(rs.getString("fruit_id"));
                fruit.setFruitName(rs.getString("fruit_name"));
                fruit.setSourceCityId(rs.getString("source_city_id"));
                fruits.add(fruit);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return fruits;
    }

    public ArrayList<FruitLocationBean> getAllFruitWithLocation() {
        ArrayList<FruitLocationBean> list = new ArrayList<>();
        String sql = "SELECT f.fruit_id, f.fruit_name, c.city_name, co.country_name " +
                "FROM fruit f " +
                "JOIN city c ON f.source_city_id = c.city_id " +
                "JOIN country co ON c.country_id = co.country_id";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                FruitLocationBean bean = new FruitLocationBean();
                bean.setFruitId(rs.getString("fruit_id"));
                bean.setFruitName(rs.getString("fruit_name"));
                bean.setCityName(rs.getString("city_name"));
                bean.setCountryName(rs.getString("country_name"));
                list.add(bean);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public String getCityIdByShopId(String shopId) {
        String cityId = null;
        try (Connection conn = DriverManager.getConnection(dburl, dbUser, dbPassword);
             PreparedStatement stmt = conn.prepareStatement(
                     "SELECT city_id FROM store WHERE storeId = ?")) {
            stmt.setString(1, shopId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                cityId = rs.getString("city_id");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return cityId;
    }

    // Get fruits from other shops in same city
    public ArrayList<StockBean> getStockInSameCityShops(String cityId, String currentShopId,
                                                        Map<String, String> fruitMap, Map<String, String[]> storeMap) {

        ArrayList<StockBean> stockList = new ArrayList<>();

        String sql = "SELECT st.stock_id, st.location_type, st.location_id, st.fruit_id, st.quantity, st.level, " +
                "f.fruitName, s.storeName, s.cityName, s.countryName " +
                "FROM stock st " +
                "JOIN fruit f ON st.fruit_id = f.fruitId " +
                "JOIN store s ON st.location_id = s.storeId " +
                "WHERE st.location_type = 'store' " +
                "AND s.city_id = ? " +
                "AND s.storeId != ?";

        try (Connection conn = DriverManager.getConnection(dburl, dbUser, dbPassword);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, cityId);
            stmt.setString(2, currentShopId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                StockBean bean = new StockBean();
                bean.setStockId(rs.getString("stock_id"));
                bean.setLocationType(rs.getString("location_type"));
                bean.setLocationId(rs.getString("location_id"));
                bean.setFruitId(rs.getString("fruit_id"));
                bean.setQuantity(rs.getInt("quantity"));
                bean.setLevel(rs.getString("level"));

                stockList.add(bean);

                // Populate helper maps
                fruitMap.put(bean.getFruitId(), rs.getString("fruitName"));
                storeMap.put(bean.getLocationId(), new String[]{
                        rs.getString("storeName"),
                        rs.getString("cityName"),
                        rs.getString("countryName")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return stockList;
    }
}
