/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.freshchain.legacy.manual;

/**
 * @author denys
 */

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class CreateBorrowRequestsTable {
    public static void main(String[] args) {
        String dbUrl = "jdbc:mysql://localhost:3306/itp4511_db";
        String dbUser = "root";
        String dbPass = "";

        String sql = "CREATE TABLE IF NOT EXISTS borrow_requests (" +
                "request_id   VARCHAR(50) PRIMARY KEY," +
                "from_shop_id VARCHAR(20) NOT NULL," +
                "to_shop_id   VARCHAR(20) NOT NULL," +
                "fruit_id     VARCHAR(20) NOT NULL," +
                "quantity     INT NOT NULL," +
                "status       VARCHAR(10) NOT NULL DEFAULT 'Pending'," +
                "created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                ");";

        try (Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPass);
             Statement stmt = conn.createStatement()) {

            stmt.executeUpdate(sql);
            System.out.println("✅ borrow_requests table created successfully.");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
