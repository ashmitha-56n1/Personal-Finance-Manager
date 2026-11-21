package com.personalfinance.manager.server;

import com.sun.net.httpserver.HttpServer;
import com.personalfinance.manager.handler.TransactionHandler;
import com.personalfinance.manager.handler.BudgetHandler;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

public class FinanceServer {

    public static void start() throws IOException {

        HttpServer server = HttpServer.create(
            new InetSocketAddress(8080), 0
        );

        // Transaction API
        server.createContext(
            "/api/transactions",
            new TransactionHandler()
        );
        //Budget API
        server.createContext(
            "/api/budget",
            new BudgetHandler()
        );
        // Home page
        server.createContext("/", exchange -> {

            String response =
                "<html>" +
                "<head><title>Personal Finance Manager</title></head>" +
                "<body style='font-family:Arial;text-align:center;padding:50px'>" +
                "<h1>Personal Finance Manager</h1>" +
                "<h2>Java Backend is Running Successfully!</h2>" +
                "<p>Welcome to our application.</p>" +
                "</body></html>";

            byte[] data = response.getBytes(StandardCharsets.UTF_8);

            exchange.getResponseHeaders().set(
                "Content-Type", "text/html; charset=UTF-8"
            );

            exchange.sendResponseHeaders(200, data.length);

            try (var output = exchange.getResponseBody()) {
                output.write(data);
            }
        });

        server.start();

        System.out.println("================================");
        System.out.println("PERSONAL FINANCE MANAGER");
        System.out.println("Server running on port 8080");
        System.out.println("Transaction API is ready!");
        System.out.println("================================");
    }
}