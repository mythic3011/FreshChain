/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.freshchain.db;

import com.freshchain.bean.UserBean;
import com.freshchain.security.PasswordHasher;

import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;

public class UserDB {
    private String dburl = "";
    private String dbUser = "";
    private String dbPassword = "";

    public UserDB(String dburl, String dbUser, String dbPassword) {
        this.dburl = dburl;
        this.dbUser = dbUser;
        this.dbPassword = dbPassword;
    }

    public Connection getConnection() throws SQLException, IOException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(dburl, dbUser, dbPassword);
        } catch (ClassNotFoundException e) {
            throw new IOException("JDBC Driver not found", e);
        }
    }

    public void createUserTable() {
        try (Connection cnnct = getConnection();
             Statement stmnt = cnnct.createStatement()) {
            String sql = "CREATE TABLE IF NOT EXISTS user ("
                    + "id INT NOT NULL AUTO_INCREMENT,"
                    + "username VARCHAR(100) NOT NULL UNIQUE,"
                    + "password VARCHAR(255) NOT NULL,"
                    + "role VARCHAR(50),"
                    + "store_id VARCHAR(50),"
                    + "warehouse_id VARCHAR(50),"
                    + "PRIMARY KEY (id))";
            stmnt.execute(sql);
            System.out.println("User table created.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public boolean addUser(UserBean user) {
        String sql = "INSERT INTO user (username, password, role, store_id, warehouse_id) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection cnnct = getConnection();
             PreparedStatement pStmnt = cnnct.prepareStatement(sql)) {
            pStmnt.setString(1, user.getUsername());
            pStmnt.setString(2, PasswordHasher.hash(user.getPassword()));
            pStmnt.setString(3, user.getRole());
            pStmnt.setString(4, user.getStore_id());
            pStmnt.setString(5, user.getWarehouse_id());
            int rowCount = pStmnt.executeUpdate();
            return rowCount > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean isValidUser(String username, String password) {
        String sql = "SELECT password FROM user WHERE username=?";
        try (Connection cnnct = getConnection();
             PreparedStatement pStmnt = cnnct.prepareStatement(sql)) {
            pStmnt.setString(1, username);
            ResultSet rs = pStmnt.executeQuery();
            if (!rs.next()) {
                return false;
            }
            return PasswordHasher.verify(password, rs.getString("password"));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public void migratePasswordToHash(String username, String plainTextPassword) {
        String sql = "UPDATE user SET password = ? WHERE username = ?";
        try (Connection cnnct = getConnection();
             PreparedStatement pStmnt = cnnct.prepareStatement(sql)) {
            pStmnt.setString(1, PasswordHasher.hash(plainTextPassword));
            pStmnt.setString(2, username);
            pStmnt.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public UserBean getUserByUsername(String username) {
        String sql = "SELECT * FROM user WHERE username=?";
        try (Connection cnnct = getConnection();
             PreparedStatement pStmnt = cnnct.prepareStatement(sql)) {
            pStmnt.setString(1, username);
            ResultSet rs = pStmnt.executeQuery();
            if (rs.next()) {
                UserBean user = new UserBean();
                user.setUid(String.valueOf(rs.getInt("id")));
                user.setUsername(rs.getString("username"));
                user.setPassword(rs.getString("password"));
                user.setRole(rs.getString("role"));
                user.setStore_id(rs.getString("store_id"));
                user.setWarehouse_id(rs.getString("warehouse_id"));
                return user;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public ArrayList<UserBean> getAllUsers() {
        ArrayList<UserBean> users = new ArrayList<>();
        String sql = "SELECT * FROM user";
        try (Connection cnnct = getConnection();
             Statement stmnt = cnnct.createStatement();
             ResultSet rs = stmnt.executeQuery(sql)) {
            while (rs.next()) {
                UserBean user = new UserBean();
                user.setUid(String.valueOf(rs.getInt("id")));
                user.setUsername(rs.getString("username"));
                user.setPassword(rs.getString("password"));
                user.setRole(rs.getString("role"));
                user.setStore_id(rs.getString("store_id"));
                user.setWarehouse_id(rs.getString("warehouse_id"));
                users.add(user);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return users;
    }

    public boolean updateUser(UserBean user) {
        String sql = "UPDATE user SET password = ?, role = ?, store_id = ?, warehouse_id = ? WHERE username = ?";
        try (Connection cnnct = getConnection();
             PreparedStatement pStmnt = cnnct.prepareStatement(sql)) {
            pStmnt.setString(1, PasswordHasher.hash(user.getPassword()));
            pStmnt.setString(2, user.getRole());
            pStmnt.setString(3, user.getStore_id());
            pStmnt.setString(4, user.getWarehouse_id());
            pStmnt.setString(5, user.getUsername());
            int rowCount = pStmnt.executeUpdate();
            return rowCount > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteUser(String id) {
        String sql = "DELETE FROM user WHERE id = ?";
        try {
            Connection cnnct = getConnection();
            PreparedStatement pStmnt = cnnct.prepareStatement(sql);
            pStmnt.setString(1, id);
            int rowCount = pStmnt.executeUpdate();
            return rowCount > 0;
        } catch (SQLException | IOException e) {
            e.printStackTrace();
        }
        return false;
    }

    public ArrayList<UserBean> getAllUsersWithDetails() {
        ArrayList<UserBean> users = new ArrayList<>();
        String sql = "SELECT u.id, u.username, u.password, u.role, u.store_id, u.warehouse_id, " +
                "s.shop_name, w.warehouse_name, " +
                "COALESCE(cs.city_name, cw.city_name) as city_name, " +
                "COALESCE(cos.country_name, cow.country_name) as country_name " +
                "FROM user u " +
                "LEFT JOIN shop s ON u.store_id = s.shop_id " +
                "LEFT JOIN warehouse w ON u.warehouse_id = w.warehouse_id " +
                "LEFT JOIN city cs ON s.city_id = cs.city_id " +
                "LEFT JOIN country cos ON cs.country_id = cos.country_id " +
                "LEFT JOIN city cw ON w.city_id = cw.city_id " +
                "LEFT JOIN country cow ON cw.country_id = cow.country_id";

        try (Connection cnnct = getConnection();
             Statement stmnt = cnnct.createStatement();
             ResultSet rs = stmnt.executeQuery(sql)) {
            while (rs.next()) {
                UserBean user = new UserBean();
                user.setUid(String.valueOf(rs.getInt("id")));
                user.setUsername(rs.getString("username"));
                user.setPassword(rs.getString("password"));
                user.setRole(rs.getString("role"));
                user.setStore_id(rs.getString("store_id"));
                user.setWarehouse_id(rs.getString("warehouse_id"));
                user.setShopName(rs.getString("shop_name"));
                user.setWarehouseName(rs.getString("warehouse_name"));
                user.setCityName(rs.getString("city_name"));
                user.setCountryName(rs.getString("country_name"));
                users.add(user);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return users;
    }
}
