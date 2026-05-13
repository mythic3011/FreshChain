/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/TagHandler.java to edit this template
 */


/**
 * @author denys
 */

package com.freshchain.tag;

import jakarta.servlet.jsp.JspException;
import jakarta.servlet.jsp.JspWriter;
import jakarta.servlet.jsp.tagext.SimpleTagSupport;

import java.io.IOException;


public class StoreDashboardTag extends SimpleTagSupport {
    @Override
    public void doTag() throws JspException, IOException {
        JspWriter out = getJspContext().getOut();

        out.write("<div class='dashboard'>");
        out.write("<a href='requests/requests/createReservation.jsp' class='link-button'>➕ Create Reservation</a><br>");
        out.write("<a href='requests/requests/viewReservation.jsp' class='link-button'>📄 View My Reservations</a><br>");
        out.write("<a href='fruitLocation.jsp' class='link-button'>🍉 View Fruit Locations</a><br>");
        out.write("<a href='store/viewOtherShopStocks.jsp' class='link-button'>🔄 Borrow Fruits from Nearby Shops</a><br>");
        out.write("<a href='stock' class='link-button'>📦 Manage Store Stock</a><br>");
        out.write("<a href='viewAllBorrowRequests' class='link-button'>🛠️ Manage Borrow Requests</a>");
        out.write("</div>");
    }
}

