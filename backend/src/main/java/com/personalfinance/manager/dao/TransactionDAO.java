package com.personalfinance.manager.dao;

import com.personalfinance.manager.config.DatabaseConnection;
import com.personalfinance.manager.model.Transaction;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {

    // 1. Save a transaction into MySQL
    public boolean addTransaction(Transaction transaction)
            throws SQLException {

        String sql = "INSERT INTO transactions " +
                "(transaction_type, amount, category, transaction_date, description) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, transaction.getTransactionType());
            statement.setBigDecimal(2, transaction.getAmount());
            statement.setString(3, transaction.getCategory());
            statement.setDate(4, java.sql.Date.valueOf(
                    transaction.getTransactionDate()));
            statement.setString(5, transaction.getDescription());

            return statement.executeUpdate() > 0;
        }
    }

    // 2. Retrieve all transactions from MySQL
    public List<Transaction> getAllTransactions()
            throws SQLException {

        List<Transaction> transactions = new ArrayList<>();

        String sql = "SELECT * FROM transactions ORDER BY transaction_date DESC, id DESC";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {

                Transaction transaction = new Transaction();

                transaction.setId(result.getInt("id"));
                transaction.setTransactionType(
                        result.getString("transaction_type"));
                transaction.setAmount(result.getBigDecimal("amount"));
                transaction.setCategory(result.getString("category"));
                transaction.setTransactionDate(
                        result.getDate("transaction_date").toLocalDate());
                transaction.setDescription(
                        result.getString("description"));

                transactions.add(transaction);
            }
        }

        return transactions;
    }

    // 3. Delete a transaction using its ID
    public boolean deleteTransaction(int id)
            throws SQLException {

        String sql = "DELETE FROM transactions WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            return statement.executeUpdate() > 0;
        }
    }
}