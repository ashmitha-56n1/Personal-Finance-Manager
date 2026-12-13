package com.personalfinance.manager.server;

import com.sun.net.httpserver.HttpServer;
import com.personalfinance.manager.handler.TransactionHandler;
import com.personalfinance.manager.handler.BudgetHandler;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class FinanceServer {

    public static void start() throws IOException {

        int port = Integer.parseInt(
            System.getenv().getOrDefault("PORT", "8080")
        );

        HttpServer server = HttpServer.create(
            new InetSocketAddress(port), 0
        );

        // Transaction API
        server.createContext(
            "/api/transactions",
            new TransactionHandler()
        );

        // Budget API
        server.createContext(
            "/api/budget",
            new BudgetHandler()
        );

        // Frontend directory
        Path frontendDir = Path.of("frontend")
            .toAbsolutePath().normalize();

        if (!Files.isDirectory(frontendDir)) {
            frontendDir = Path.of("../frontend")
                .toAbsolutePath().normalize();
        }

        final Path webRoot = frontendDir;

        // Serve frontend files
        server.createContext("/", exchange -> {

            if (!exchange.getRequestMethod().equals("GET")) {
                exchange.sendResponseHeaders(405, -1);
                exchange.close();
                return;
            }

            String requestPath = exchange.getRequestURI().getPath();

            if (requestPath.equals("/")) {
                requestPath = "/index.html";
            }

            Path file = webRoot.resolve(
                requestPath.substring(1)
            ).normalize();

            if (!file.startsWith(webRoot)
                    || !Files.isRegularFile(file)) {

                exchange.sendResponseHeaders(404, -1);
                exchange.close();
                return;
            }

            byte[] data = Files.readAllBytes(file);

            String contentType = Files.probeContentType(file);

            if (contentType == null) {
                contentType = "application/octet-stream";
            }

            exchange.getResponseHeaders().set(
                "Content-Type", contentType
            );

            exchange.sendResponseHeaders(200, data.length);

            try (var output = exchange.getResponseBody()) {
                output.write(data);
            }
        });

        server.start();

        System.out.println("================================");
        System.out.println("PERSONAL FINANCE MANAGER");
        System.out.println("Server running on port " + port);
        System.out.println("Frontend is ready!");
        System.out.println("Transaction API is ready!");
        System.out.println("Budget API is ready!");
        System.out.println("================================");
    }
}