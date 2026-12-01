package dao;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import model.Budget;

/**
 * Data Access Object (DAO) for monthly category budgets.
 * Dynamically computes spent amount and budget alerts on-the-fly.
 */
public final class BudgetDAO {

    private BudgetDAO() {
    }

    public static Budget createBudget(int userId, int categoryId, BigDecimal amount,
                                      int month, int year) throws SQLException {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Budget amount must be greater than zero.");
        }
        if (month < 1 || month > 12) {
            throw new IllegalArgumentException("Month must be between 1 and 12.");
        }
        if (year < 2000 || year > 2100) {
            throw new IllegalArgumentException("Invalid year.");
        }

        String sql = "INSERT INTO budgets (user_id, category_id, amount, month, year) VALUES (?, ?, ?, ?, ?)";
        Connection conn = DBConnection.getConnection();

        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, categoryId);
            stmt.setBigDecimal(3, amount.setScale(2, RoundingMode.HALF_UP));
            stmt.setInt(4, month);
            stmt.setInt(5, year);
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    Budget b = new Budget(id, userId, categoryId, amount, month, year);
                    b.setSpentAmount(getSpentForCategory(userId, categoryId, month, year));
                    return b;
                }
            }
        } catch (SQLException ex) {
            if (ex.getMessage().toLowerCase().contains("unique")) {
                throw new IllegalArgumentException("A budget for this category and month already exists.");
            }
            throw ex;
        }
        return null;
    }

    public static Budget createBudget(int userId, int categoryId, double amount,
                                      int month, int year) throws SQLException {
        return createBudget(userId, categoryId, BigDecimal.valueOf(amount), month, year);
    }

    public static boolean updateBudget(int budgetId, int categoryId, BigDecimal amount,
                                       int month, int year) throws SQLException {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Budget amount must be greater than zero.");
        }
        String sql = "UPDATE budgets SET category_id = ?, amount = ?, month = ?, year = ? WHERE budget_id = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, categoryId);
            stmt.setBigDecimal(2, amount.setScale(2, RoundingMode.HALF_UP));
            stmt.setInt(3, month);
            stmt.setInt(4, year);
            stmt.setInt(5, budgetId);
            return stmt.executeUpdate() > 0;
        }
    }

    public static boolean updateBudget(int budgetId, int categoryId, double amount,
                                       int month, int year) throws SQLException {
        return updateBudget(budgetId, categoryId, BigDecimal.valueOf(amount), month, year);
    }

    public static Budget getBudgetById(int budgetId) throws SQLException {
        String sql = "SELECT b.*, c.name AS category_name FROM budgets b "
                   + "JOIN categories c ON b.category_id = c.category_id "
                   + "WHERE b.budget_id = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, budgetId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Budget b = new Budget(
                            rs.getInt("budget_id"),
                            rs.getInt("user_id"),
                            rs.getInt("category_id"),
                            rs.getBigDecimal("amount"),
                            rs.getInt("month"),
                            rs.getInt("year")
                    );
                    b.setCategoryName(rs.getString("category_name"));
                    b.setSpentAmount(getSpentForCategory(b.getUserId(), b.getCategoryId(), b.getMonth(), b.getYear()));
                    return b;
                }
            }
        }
        return null;
    }

    public static boolean deleteBudget(int budgetId) throws SQLException {
        String sql = "DELETE FROM budgets WHERE budget_id = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, budgetId);
            return stmt.executeUpdate() > 0;
        }
    }

    public static List<Budget> getBudgets(int userId, int month, int year) throws SQLException {
        String sql = "SELECT b.*, c.name AS category_name "
                   + "FROM budgets b "
                   + "JOIN categories c ON b.category_id = c.category_id "
                   + "WHERE b.user_id = ? AND b.month = ? AND b.year = ? "
                   + "ORDER BY c.name ASC";

        List<Budget> list = new ArrayList<>();
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, month);
            stmt.setInt(3, year);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Budget b = new Budget(
                            rs.getInt("budget_id"),
                            rs.getInt("user_id"),
                            rs.getInt("category_id"),
                            rs.getBigDecimal("amount"),
                            rs.getInt("month"),
                            rs.getInt("year")
                    );
                    b.setCategoryName(rs.getString("category_name"));
                    b.setSpentAmount(getSpentForCategory(userId, b.getCategoryId(), month, year));
                    list.add(b);
                }
            }
        }
        return list;
    }

    public static BigDecimal getSpentForCategory(int userId, int categoryId, int month, int year) throws SQLException {
        String from = String.format("%04d-%02d-01", year, month);
        int lastDay = LocalDate.of(year, month, 1).lengthOfMonth();
        String to = String.format("%04d-%02d-%02d", year, month, lastDay);

        String sql = "SELECT COALESCE(SUM(amount), 0) FROM transactions "
                   + "WHERE user_id = ? AND category_id = ? AND type = 'EXPENSE' AND date >= ? AND date <= ?";

        Connection conn = DBConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, categoryId);
            stmt.setString(3, from);
            stmt.setString(4, to);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal(1).setScale(2, RoundingMode.HALF_UP);
                }
            }
        }
        return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }

    public static Map<String, Object> getSystemOverview() throws SQLException {
        Map<String, Object> map = new HashMap<>();
        Connection conn = DBConnection.getConnection();
        try (Statement stmt = conn.createStatement()) {
            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM users")) {
                map.put("userCount", rs.next() ? rs.getInt(1) : 0);
            }
            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM transactions")) {
                map.put("transactionCount", rs.next() ? rs.getInt(1) : 0);
            }
            try (ResultSet rs = stmt.executeQuery(
                    "SELECT COALESCE(SUM(amount), 0) FROM transactions WHERE type = 'INCOME'")) {
                map.put("totalIncome", rs.next() ? rs.getBigDecimal(1).setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO);
            }
            try (ResultSet rs = stmt.executeQuery(
                    "SELECT COALESCE(SUM(amount), 0) FROM transactions WHERE type = 'EXPENSE'")) {
                map.put("totalExpense", rs.next() ? rs.getBigDecimal(1).setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO);
            }
            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM budgets")) {
                map.put("budgetCount", rs.next() ? rs.getInt(1) : 0);
            }
        }
        return map;
    }
}
