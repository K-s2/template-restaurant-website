package com.example.restaraunt.template.restaraunt.Controller;

import java.sql.Connection;
import java.sql.DriverManager;

public class TestJdbc {
    public static void main(String[] args) {
        String url = "jdbc:postgresql://127.0.0.1:5432/restaurant_db";
        String user = "restaurant_user";
        String password = "restaurant123";
        try {
            Connection conn = DriverManager.getConnection(url, user, password);
            System.out.println("Connected!");
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}