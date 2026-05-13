/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.freshchain.db;

/**
 * @author denys
 */

import com.freshchain.bean.CountryBean;

import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;

public class CountryDB {
    private String dburl;
    private String dbUser;
    private String dbPassword;

    public CountryDB(String dburl, String dbUser, String dbPassword) {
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

    public void createCountryTable() {
        String sql = "CREATE TABLE IF NOT EXISTS country ("
                + "country_id CHAR(5) NOT NULL PRIMARY KEY,"
                + "country_name VARCHAR(100) NOT NULL"
                + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public boolean addCountry(CountryBean country) {
        String sql = "INSERT INTO country (country_id, country_name) VALUES (?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, country.getCountryId());
            ps.setString(2, country.getCountryName());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public ArrayList<CountryBean> getAllCountries() {
        ArrayList<CountryBean> list = new ArrayList<>();
        String sql = "SELECT * FROM country";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                CountryBean country = new CountryBean();
                country.setCountryId(rs.getString("country_id"));
                country.setCountryName(rs.getString("country_name"));
                list.add(country);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public void deleteCountry(String countryId) {
        String sql = "DELETE FROM country WHERE country_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, countryId);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }    public void updateCountry(CountryBean country) {
        String sql = "UPDATE country SET country_name = ? WHERE country_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, country.getCountryName());
            ps.setString(2, country.getCountryId());
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public CountryBean getCountryById(String countryId) {
        String sql = "SELECT * FROM country WHERE country_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, countryId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                CountryBean country = new CountryBean();
                country.setCountryId(rs.getString("country_id"));
                country.setCountryName(rs.getString("country_name"));
                return country;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}