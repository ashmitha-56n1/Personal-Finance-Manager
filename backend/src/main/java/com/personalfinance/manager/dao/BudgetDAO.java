package com.personalfinance.manager.dao;

import com.personalfinance.manager.config.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class BudgetDAO {

    // Save or update a monthly budget
    public boolean saveBudget(String month, BigDecimal amount)
            throws SQLException {

        String sql = "INSERT INTO monthly_budgets " +
                "(budget_month, budget_amount) VALUES (?, ?) " +
                "ON DUPLICATE KEY UPDATE budget_amount = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, month);
            statement.setBigDecimal(2, amount);
            statement.setBigDecimal(3, amount);

            return statement.executeUpdate() > 0;
        }
    }

    // Retrieve a monthly budget
    public BigDecimal getBudget(String month)
            throws SQLException {

        String sql = "SELECT budget_amount FROM monthly_budgets " +
                "WHERE budget_month = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, month);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return result.getBigDecimal("budget_amount");
                }
            }
        }

        return null;
    }
}