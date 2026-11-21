package com.personalfinance.manager.config;

import java.sql.Connection;

public class TestDatabase {

    public static void main(String[] args) {

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection != null) {
                System.out.println("================================");
                System.out.println("DATABASE CONNECTED SUCCESSFULLY!");
                System.out.println("Personal Finance Manager Database is Ready!");
                System.out.println("================================");
            }

        } catch (Exception e) {
            System.out.println("Database Connection Failed!");
            e.printStackTrace();
        }
    }
}