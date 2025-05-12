/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ict.db;

import ict.bean.UserBean;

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
            Class.forName("com.mysql.jdbc.Driver");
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
            pStmnt.setString(2, user.getPassword());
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
        String sql = "SELECT * FROM user WHERE username=? AND password=?";
        try (Connection cnnct = getConnection();
             PreparedStatement pStmnt = cnnct.prepareStatement(sql)) {
            pStmnt.setString(1, username);
            pStmnt.setString(2, password);
            ResultSet rs = pStmnt.executeQuery();
            return rs.next();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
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
            pStmnt.setString(1, user.getPassword());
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
}
