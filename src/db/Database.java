package db;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import dao.BudgetDAO;
import dao.CategoryDAO;
import dao.DBConnection;
import dao.TransactionDAO;
import dao.UserDAO;
import model.Budget;
import model.Category;
import model.Transaction;
import model.User;

/**
 * Facade providing a unified interface to the Data Access Layer (DAOs).
 *
 * Implements the Facade Pattern over specialized DAOs:
 * - UserDAO: user management and authentication
 * - CategoryDAO: categories
 * - TransactionDAO: income/expense transactions
 * - BudgetDAO: monthly budget limits and analytics
 * - DBConnection: dual-engine database connection (Cloud MySQL + SQLite fallback)
 */
public final class Database {

    private Database() {
    }

    public static synchronized void init() throws SQLException {
        DBConnection.init();
    }

    public static synchronized void initForTests(String testUrl) throws SQLException {
        DBConnection.initForTests(testUrl);
    }

    public static synchronized void close() {
        DBConnection.close();
    }

    // ---------------- Users ----------------

    public static User login(String username, String password) throws SQLException {
        return UserDAO.authenticate(username, password);
    }

    public static User register(String name, String email, String username,
                                String password, String phone) throws SQLException {
        return UserDAO.register(name, email, username, password, phone);
    }

    public static List<User> getAllUsers() throws SQLException {
        return UserDAO.getAllUsers();
    }

    public static boolean updateUserRole(int userId, String newRole) throws SQLException {
        return UserDAO.updateUserRole(userId, newRole);
    }

    public static boolean deleteUser(int userId) throws SQLException {
        return UserDAO.deleteUser(userId);
    }

    // ---------------- Categories ----------------

    public static List<Category> getCategories(String type) throws SQLException {
        return CategoryDAO.getCategories(type);
    }

    public static Category addCategory(String name, String type) throws SQLException {
        return CategoryDAO.addCategory(name, type);
    }

    public static boolean deleteCategory(int categoryId) throws SQLException {
        return CategoryDAO.deleteCategory(categoryId);
    }

    // ---------------- Transactions ----------------

    public static Transaction addTransaction(int userId, int categoryId, double amount,
                                             LocalDate date, String type, String desc,
                                             String paymentMethod) throws SQLException {
        return TransactionDAO.addTransaction(userId, categoryId, amount, date, type, desc, paymentMethod);
    }

    public static boolean updateTransaction(int transactionId, int categoryId, double amount,
                                            LocalDate date, String type, String desc,
                                            String paymentMethod) throws SQLException {
        return TransactionDAO.updateTransaction(transactionId, categoryId, amount, date, type, desc, paymentMethod);
    }

    public static boolean deleteTransaction(int transactionId) throws SQLException {
        return TransactionDAO.deleteTransaction(transactionId);
    }

    public static Transaction getTransactionById(int transactionId) throws SQLException {
        return TransactionDAO.getTransaction(transactionId);
    }

    public static List<Transaction> searchTransactions(Integer userId, String type, int categoryId,
                                                       LocalDate from, LocalDate to,
                                                       String keyword) throws SQLException {
        return TransactionDAO.searchTransactions(userId, type, categoryId, from, to, keyword);
    }

    public static List<Transaction> getRecentTransactions(int userId, int limit) throws SQLException {
        return TransactionDAO.getRecentTransactions(userId, limit);
    }

    public static double[] getMonthlyTotals(int userId, int month, int year) throws SQLException {
        return TransactionDAO.getMonthlyTotals(userId, month, year);
    }

    public static Map<String, Double> getCategoryTotals(int userId, String type, int month, int year) throws SQLException {
        Map<String, BigDecimal> map = TransactionDAO.getCategoryBreakdown(userId, month, year, type);
        Map<String, Double> result = new java.util.LinkedHashMap<>();
        for (Map.Entry<String, BigDecimal> e : map.entrySet()) {
            result.put(e.getKey(), e.getValue().doubleValue());
        }
        return result;
    }

    // ---------------- Budgets ----------------

    public static Budget createBudget(int userId, int categoryId, double amount,
                                      int month, int year) throws SQLException {
        return BudgetDAO.createBudget(userId, categoryId, amount, month, year);
    }

    public static boolean updateBudget(int budgetId, int categoryId, double amount, int month, int year) throws SQLException {
        return BudgetDAO.updateBudget(budgetId, categoryId, amount, month, year);
    }

    public static Budget getBudgetById(int budgetId) throws SQLException {
        return BudgetDAO.getBudgetById(budgetId);
    }

    public static double getTotalBudget(int userId, int month, int year) throws SQLException {
        List<Budget> list = BudgetDAO.getBudgets(userId, month, year);
        BigDecimal sum = BigDecimal.ZERO;
        for (Budget b : list) {
            sum = sum.add(b.getAmount());
        }
        return sum.doubleValue();
    }

    public static boolean deleteBudget(int budgetId) throws SQLException {
        return BudgetDAO.deleteBudget(budgetId);
    }

    public static List<Budget> getBudgets(int userId, int month, int year) throws SQLException {
        return BudgetDAO.getBudgets(userId, month, year);
    }

    public static int countUsers() throws SQLException {
        return (Integer) BudgetDAO.getSystemOverview().get("userCount");
    }

    public static int countAllTransactions() throws SQLException {
        return (Integer) BudgetDAO.getSystemOverview().get("transactionCount");
    }

    public static double[] getAllTimeTotals() throws SQLException {
        Map<String, Object> map = BudgetDAO.getSystemOverview();
        BigDecimal inc = (BigDecimal) map.get("totalIncome");
        BigDecimal exp = (BigDecimal) map.get("totalExpense");
        return new double[] { inc.doubleValue(), exp.doubleValue() };
    }

    public static String[] getPaymentMethods() {
        return TransactionDAO.PAYMENT_METHODS;
    }

    public static String monthName(int month) {
        String[] names = {
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
        };
        if (month >= 1 && month <= 12) {
            return names[month - 1];
        }
        return String.valueOf(month);
    }
}
