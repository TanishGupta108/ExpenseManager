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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import model.Transaction;

/**
 * Data Access Object (DAO) for Income and Expense transactions.
 * Uses PreparedStatement for all queries to ensure SQL injection safety.
 */
public final class TransactionDAO {

    public static final String[] PAYMENT_METHODS = {
        "Cash", "UPI", "Debit Card", "Credit Card", "Net Banking"
    };

    private TransactionDAO() {
    }

    public static Transaction addTransaction(int userId, int categoryId, BigDecimal amount,
                                             LocalDate date, String type, String description,
                                             String paymentMethod) throws SQLException {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
        if (date == null) {
            throw new IllegalArgumentException("Date cannot be empty.");
        }
        if (!Transaction.TYPE_INCOME.equals(type) && !Transaction.TYPE_EXPENSE.equals(type)) {
            throw new IllegalArgumentException("Type must be INCOME or EXPENSE.");
        }

        String sql = "INSERT INTO transactions (user_id, category_id, amount, date, type, description, payment_method) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        Connection conn = DBConnection.getConnection();

        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, categoryId);
            stmt.setBigDecimal(3, amount.setScale(2, RoundingMode.HALF_UP));
            stmt.setString(4, date.toString());
            stmt.setString(5, type);
            stmt.setString(6, description != null ? description.trim() : "");
            stmt.setString(7, paymentMethod != null ? paymentMethod.trim() : "Cash");
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    Transaction t = new Transaction(id, userId, categoryId, amount, date, type, description, paymentMethod);
                    return t;
                }
            }
        }
        return null;
    }

    /** Double overload for backwards compatibility */
    public static Transaction addTransaction(int userId, int categoryId, double amount,
                                             LocalDate date, String type, String description,
                                             String paymentMethod) throws SQLException {
        return addTransaction(userId, categoryId, BigDecimal.valueOf(amount), date, type, description, paymentMethod);
    }

    public static boolean updateTransaction(int transactionId, int categoryId, BigDecimal amount,
                                            LocalDate date, String type, String description,
                                            String paymentMethod) throws SQLException {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
        if (date == null) {
            throw new IllegalArgumentException("Date cannot be empty.");
        }

        String sql = "UPDATE transactions SET category_id = ?, amount = ?, date = ?, type = ?, description = ?, payment_method = ? "
                   + "WHERE transaction_id = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, categoryId);
            stmt.setBigDecimal(2, amount.setScale(2, RoundingMode.HALF_UP));
            stmt.setString(3, date.toString());
            stmt.setString(4, type);
            stmt.setString(5, description != null ? description.trim() : "");
            stmt.setString(6, paymentMethod != null ? paymentMethod.trim() : "Cash");
            stmt.setInt(7, transactionId);
            return stmt.executeUpdate() > 0;
        }
    }

    public static boolean updateTransaction(int transactionId, int categoryId, double amount,
                                            LocalDate date, String type, String description,
                                            String paymentMethod) throws SQLException {
        return updateTransaction(transactionId, categoryId, BigDecimal.valueOf(amount), date, type, description, paymentMethod);
    }

    public static boolean deleteTransaction(int transactionId) throws SQLException {
        String sql = "DELETE FROM transactions WHERE transaction_id = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, transactionId);
            return stmt.executeUpdate() > 0;
        }
    }

    public static Transaction getTransaction(int transactionId) throws SQLException {
        String sql = "SELECT t.*, c.name AS category_name "
                   + "FROM transactions t "
                   + "JOIN categories c ON t.category_id = c.category_id "
                   + "WHERE t.transaction_id = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, transactionId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public static List<Transaction> searchTransactions(Integer userId, String type, int categoryId,
                                                       LocalDate fromDate, LocalDate toDate,
                                                       String keyword) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT t.*, c.name AS category_name "
              + "FROM transactions t "
              + "JOIN categories c ON t.category_id = c.category_id "
              + "WHERE 1=1 "
        );
        List<Object> params = new ArrayList<>();

        if (userId != null && userId > 0) {
            sql.append("AND t.user_id = ? ");
            params.add(userId);
        }
        if (type != null && !type.trim().isEmpty() && !"ALL".equalsIgnoreCase(type)) {
            sql.append("AND t.type = ? ");
            params.add(type);
        }
        if (categoryId > 0) {
            sql.append("AND t.category_id = ? ");
            params.add(categoryId);
        }
        if (fromDate != null) {
            sql.append("AND t.date >= ? ");
            params.add(fromDate.toString());
        }
        if (toDate != null) {
            sql.append("AND t.date <= ? ");
            params.add(toDate.toString());
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (LOWER(t.description) LIKE ? OR LOWER(c.name) LIKE ?) ");
            String pat = "%" + keyword.trim().toLowerCase() + "%";
            params.add(pat);
            params.add(pat);
        }

        sql.append("ORDER BY t.date DESC, t.transaction_id DESC");

        List<Transaction> list = new ArrayList<>();
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public static List<Transaction> getRecentTransactions(int userId, int limit) throws SQLException {
        String sql = "SELECT t.*, c.name AS category_name "
                   + "FROM transactions t "
                   + "JOIN categories c ON t.category_id = c.category_id "
                   + (userId > 0 ? "WHERE t.user_id = ? " : "")
                   + "ORDER BY t.date DESC, t.transaction_id DESC "
                   + "LIMIT ?";
        Connection conn = DBConnection.getConnection();
        List<Transaction> list = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            int idx = 1;
            if (userId > 0) {
                stmt.setInt(idx++, userId);
            }
            stmt.setInt(idx, limit);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    /**
     * Calculates monthly total income and total expense.
     * Returns BigDecimal array: [totalIncome, totalExpense]
     */
    public static BigDecimal[] getMonthlyTotalsBigDecimal(int userId, int month, int year) throws SQLException {
        String from = String.format("%04d-%02d-01", year, month);
        int lastDay = LocalDate.of(year, month, 1).lengthOfMonth();
        String to = String.format("%04d-%02d-%02d", year, month, lastDay);

        String sql = "SELECT type, COALESCE(SUM(amount), 0) AS total "
                   + "FROM transactions "
                   + "WHERE user_id = ? AND date >= ? AND date <= ? "
                   + "GROUP BY type";

        BigDecimal income = BigDecimal.ZERO;
        BigDecimal expense = BigDecimal.ZERO;

        Connection conn = DBConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setString(2, from);
            stmt.setString(3, to);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String type = rs.getString("type");
                    BigDecimal total = rs.getBigDecimal("total");
                    if (Transaction.TYPE_INCOME.equalsIgnoreCase(type)) {
                        income = total;
                    } else if (Transaction.TYPE_EXPENSE.equalsIgnoreCase(type)) {
                        expense = total;
                    }
                }
            }
        }
        return new BigDecimal[] {
            income.setScale(2, RoundingMode.HALF_UP),
            expense.setScale(2, RoundingMode.HALF_UP)
        };
    }

    /** Double array overload for backwards compatibility: [income, expense] */
    public static double[] getMonthlyTotals(int userId, int month, int year) throws SQLException {
        BigDecimal[] totals = getMonthlyTotalsBigDecimal(userId, month, year);
        return new double[] { totals[0].doubleValue(), totals[1].doubleValue() };
    }

    /**
     * Returns category totals for a given month and type, ordered by highest spend first.
     */
    public static Map<String, BigDecimal> getCategoryBreakdown(int userId, int month, int year, String type) throws SQLException {
        String from = String.format("%04d-%02d-01", year, month);
        int lastDay = LocalDate.of(year, month, 1).lengthOfMonth();
        String to = String.format("%04d-%02d-%02d", year, month, lastDay);

        String sql = "SELECT c.name, COALESCE(SUM(t.amount), 0) AS total "
                   + "FROM transactions t "
                   + "JOIN categories c ON t.category_id = c.category_id "
                   + "WHERE t.user_id = ? AND t.type = ? AND t.date >= ? AND t.date <= ? "
                   + "GROUP BY c.name "
                   + "ORDER BY total DESC";

        Map<String, BigDecimal> map = new LinkedHashMap<>();
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setString(2, type);
            stmt.setString(3, from);
            stmt.setString(4, to);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    map.put(rs.getString("name"), rs.getBigDecimal("total").setScale(2, RoundingMode.HALF_UP));
                }
            }
        }
        return map;
    }

    private static Transaction mapRow(ResultSet rs) throws SQLException {
        LocalDate d = LocalDate.parse(rs.getString("date"));
        Transaction t = new Transaction(
                rs.getInt("transaction_id"),
                rs.getInt("user_id"),
                rs.getInt("category_id"),
                rs.getBigDecimal("amount"),
                d,
                rs.getString("type"),
                rs.getString("description"),
                rs.getString("payment_method")
        );
        t.setCategoryName(rs.getString("category_name"));
        return t;
    }
}
