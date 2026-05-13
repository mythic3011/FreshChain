/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.freshchain.legacy.manual;
//


import com.freshchain.bean.UserBean;
import com.freshchain.db.UserDB;
import com.freshchain.shared.web.DomainTypes;

public class TestCreateT {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/ITP4511_db";
        String username = "root";
        String password = "";

        // Initialize DB class
        UserDB userDb = new UserDB(url, username, password);

        // Create table if not exists
        userDb.createUserTable();

        // Sample users
        UserBean user1 = new UserBean();
        user1.setUsername("admin");
        user1.setPassword("admin123");
        user1.setRole(DomainTypes.Role.ADMIN);
        user1.setStore_id(null);
        user1.setWarehouse_id(null);

        UserBean user2 = new UserBean();
        user2.setUsername("storeStaff");
        user2.setPassword("store123");
        user2.setRole(DomainTypes.Role.STORE_STAFF);
        user2.setStore_id("S001");
        user2.setWarehouse_id(null);

        UserBean user3 = new UserBean();
        user3.setUsername("warehouseStaff");
        user3.setPassword("warehouse123");
        user3.setRole(DomainTypes.Role.WAREHOUSE_STAFF);
        user3.setStore_id(null);
        user3.setWarehouse_id("W001");

        // Insert users
        boolean added1 = userDb.addUser(user1);
        boolean added2 = userDb.addUser(user2);
        boolean added3 = userDb.addUser(user3);

        // Output result
        System.out.println("User admin added: " + added1);
        System.out.println("User storeStaff added: " + added2);
        System.out.println("User warehouseStaff added: " + added3);
    }
}
