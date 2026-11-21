package com.personalfinance.manager.handler;

import com.personalfinance.manager.dao.BudgetDAO;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class BudgetHandler implements HttpHandler {

    private final BudgetDAO dao = new BudgetDAO();

    @Override
    public void handle(HttpExchange exchange) throws IOException {

        exchange.getResponseHeaders().set(
            "Access-Control-Allow-Origin", "*"
        );

        exchange.getResponseHeaders().set(
            "Access-Control-Allow-Methods", "GET, POST, OPTIONS"
        );

        exchange.getResponseHeaders().set(
            "Access-Control-Allow-Headers", "Content-Type"
        );

        try {

            String method = exchange.getRequestMethod();

            if (method.equals("OPTIONS")) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            if (method.equals("POST")) {

                String body = new String(
                    exchange.getRequestBody().readAllBytes(),
                    StandardCharsets.UTF_8
                );

                String month = getValue(body, "budgetMonth");
                String amount = getValue(body, "budgetAmount");

                if (month == null || amount == null ||
                    !month.matches("\\d{4}-\\d{2}")) {

                    sendResponse(exchange, 400,
                        "{\"error\":\"Invalid budget details\"}");
                    return;
                }

                BigDecimal budgetAmount = new BigDecimal(amount);

                if (budgetAmount.compareTo(BigDecimal.ZERO) <= 0) {
                    sendResponse(exchange, 400,
                        "{\"error\":\"Budget must be greater than zero\"}");
                    return;
                }

                dao.saveBudget(month, budgetAmount);

                sendResponse(exchange, 200,
                    "{\"message\":\"Budget saved successfully\"}");

            } else if (method.equals("GET")) {

                String query = exchange.getRequestURI().getQuery();

                String month = null;

                if (query != null && query.startsWith("month=")) {
                    month = query.substring(6);
                }

                if (month == null || !month.matches("\\d{4}-\\d{2}")) {
                    sendResponse(exchange, 400,
                        "{\"error\":\"Valid month is required\"}");
                    return;
                }

                BigDecimal amount = dao.getBudget(month);

                if (amount == null) {
                    sendResponse(exchange, 200,
                        "{\"budgetAmount\":null}");
                } else {
                    sendResponse(exchange, 200,
                        "{\"budgetAmount\":" + amount + "}");
                }

            } else {

                sendResponse(exchange, 405,
                    "{\"error\":\"Method not allowed\"}");

            }

        } catch (Exception e) {

            e.printStackTrace();

            sendResponse(exchange, 500,
                "{\"error\":\"Server error\"}");

        }
    }

    private String getValue(String json, String key) {

        Pattern pattern = Pattern.compile(
            "\"" + Pattern.quote(key) +
            "\"\\s*:\\s*(?:\"([^\"]*)\"|([^,}\\s]+))"
        );

        Matcher matcher = pattern.matcher(json);

        if (!matcher.find()) return null;

        return matcher.group(1) != null
            ? matcher.group(1)
            : matcher.group(2);
    }

    private void sendResponse(
        HttpExchange exchange, int status, String response
    ) throws IOException {

        byte[] data = response.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
            "Content-Type", "application/json; charset=UTF-8"
        );

        exchange.sendResponseHeaders(status, data.length);

        try (var output = exchange.getResponseBody()) {
            output.write(data);
        }
    }
}