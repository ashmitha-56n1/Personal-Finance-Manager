package com.personalfinance.manager.handler;

import com.personalfinance.manager.dao.TransactionDAO;
import com.personalfinance.manager.model.Transaction;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TransactionHandler implements HttpHandler {

    private final TransactionDAO dao = new TransactionDAO();

    @Override
    public void handle(HttpExchange exchange) throws IOException {

        exchange.getResponseHeaders().set(
            "Access-Control-Allow-Origin", "*"
        );

        exchange.getResponseHeaders().set(
            "Access-Control-Allow-Methods", "GET, POST, DELETE, OPTIONS"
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

            if (method.equals("GET")) {

                List<Transaction> transactions =
                    dao.getAllTransactions();

                StringBuilder json = new StringBuilder("[");
                
                for (int i = 0; i < transactions.size(); i++) {
                    Transaction t = transactions.get(i);

                    if (i > 0) json.append(",");

                    json.append("{")
                        .append("\"id\":").append(t.getId()).append(",")
                        .append("\"transactionType\":\"").append(escape(t.getTransactionType())).append("\",")
                        .append("\"amount\":").append(t.getAmount()).append(",")
                        .append("\"category\":\"").append(escape(t.getCategory())).append("\",")
                        .append("\"transactionDate\":\"").append(t.getTransactionDate()).append("\",")
                        .append("\"description\":\"").append(escape(t.getDescription())).append("\"")
                        .append("}");
                }

                json.append("]");
                sendResponse(exchange, 200, json.toString());

            } else if (method.equals("POST")) {

                String body = new String(
                    exchange.getRequestBody().readAllBytes(),
                    StandardCharsets.UTF_8
                );

                String type = getValue(body, "transactionType");
                String amount = getValue(body, "amount");
                String category = getValue(body, "category");
                String date = getValue(body, "transactionDate");
                String description = getValue(body, "description");

                if (type == null || amount == null ||
                    category == null || date == null ||
                    (!type.equals("INCOME") && !type.equals("EXPENSE"))) {

                    sendResponse(exchange, 400,
                        "{\"error\":\"Invalid transaction details\"}");
                    return;
                }

                Transaction transaction = new Transaction(
                    type,
                    new BigDecimal(amount),
                    category,
                    LocalDate.parse(date),
                    description == null ? "" : description
                );

                boolean saved = dao.addTransaction(transaction);

                sendResponse(exchange, saved ? 201 : 400,
                    "{\"message\":\"Transaction saved successfully\"}");

            } else if (method.equals("DELETE")) {

                String path = exchange.getRequestURI().getPath();
                String[] parts = path.split("/");

                if (parts.length != 4) {
                    sendResponse(exchange, 400,
                        "{\"error\":\"Transaction ID is required\"}");
                    return;
                }

                int id = Integer.parseInt(parts[3]);

                boolean deleted = dao.deleteTransaction(id);

                if (deleted) {
                    sendResponse(exchange, 200,
                        "{\"message\":\"Transaction deleted successfully\"}");
                } else {
                    sendResponse(exchange, 404,
                        "{\"error\":\"Transaction not found\"}");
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
            "\"\\s*:\\s*(?:\"((?:\\\\.|[^\"\\\\])*)\"|([^,}\\s]+))"
        );

        Matcher matcher = pattern.matcher(json);

        if (!matcher.find()) return null;

        return matcher.group(1) != null
            ? unescape(matcher.group(1))
            : matcher.group(2);
    }

    private String unescape(String value) {
        return value.replace("\\\"", "\"")
                    .replace("\\\\", "\\")
                    .replace("\\n", "\n")
                    .replace("\\r", "\r")
                    .replace("\\t", "\t");
    }

    private String escape(String value) {
        if (value == null) return "";

        return value.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r")
                    .replace("\t", "\\t");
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