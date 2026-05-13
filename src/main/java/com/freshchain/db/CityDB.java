/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.freshchain.db;

/**
 * @author denys
 */

import com.freshchain.bean.CityBean;

import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;

public class CityDB {
    private String dburl;
    private String dbUser;
    private String dbPassword;

    public CityDB(String dburl, String dbUser, String dbPassword) {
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

    public void createCityTable() {
        String sql = "CREATE TABLE IF NOT EXISTS city ("
                + "city_id CHAR(5) NOT NULL PRIMARY KEY,"
                + "city_name VARCHAR(100) NOT NULL,"
                + "country_id CHAR(5) NOT NULL,"
                + "FOREIGN KEY (country_id) REFERENCES country(country_id)"
                + " ON DELETE CASCADE ON UPDATE CASCADE"
                + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public boolean addCity(CityBean city) {
        String sql = "INSERT INTO city (city_id, city_name, country_id) VALUES (?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, city.getCityId());
            ps.setString(2, city.getCityName());
            ps.setString(3, city.getCountryId());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public ArrayList<CityBean> getAllCities() {
        ArrayList<CityBean> list = new ArrayList<>();
        String sql = "SELECT * FROM city";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                CityBean city = new CityBean();
                city.setCityId(rs.getString("city_id"));
                city.setCityName(rs.getString("city_name"));
                city.setCountryId(rs.getString("country_id"));
                list.add(city);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public ArrayList<CityBean> getCitiesByCountryId(String countryId) {
        ArrayList<CityBean> list = new ArrayList<>();
        String sql = "SELECT * FROM city WHERE country_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, countryId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                CityBean city = new CityBean();
                city.setCityId(rs.getString("city_id"));
                city.setCityName(rs.getString("city_name"));
                city.setCountryId(rs.getString("country_id"));
                list.add(city);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public void deleteCity(String cityId) {
        String sql = "DELETE FROM city WHERE city_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cityId);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }    public void updateCity(CityBean city) {
        String sql = "UPDATE city SET city_name = ?, country_id = ? WHERE city_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, city.getCityName());
            ps.setString(2, city.getCountryId());
            ps.setString(3, city.getCityId());
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public CityBean getCityById(String cityId) {
        String sql = "SELECT * FROM city WHERE city_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cityId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                CityBean city = new CityBean();
                city.setCityId(rs.getString("city_id"));
                city.setCityName(rs.getString("city_name"));
                city.setCountryId(rs.getString("country_id"));
                return city;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
