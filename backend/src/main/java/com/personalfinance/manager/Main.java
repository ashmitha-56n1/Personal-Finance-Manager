package com.personalfinance.manager;

import com.personalfinance.manager.server.FinanceServer;
import java.io.IOException;

public class Main {

    public static void main(String[] args) {

        System.out.println("Starting Personal Finance Manager...");

        try {
            FinanceServer.start();
        } catch (IOException e) {
            System.out.println("Server could not start!");
            e.printStackTrace();
        }
    }
}