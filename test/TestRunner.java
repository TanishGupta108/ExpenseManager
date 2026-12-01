import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import db.Database;
import model.Budget;
import model.Category;
import model.Transaction;
import model.User;
import util.PasswordUtil;

/**
 * A small self-contained test suite — no JUnit, no framework.
 *
 * Each test is one method that throws an exception when something is wrong.
 * The runner calls them in order and prints PASS / FAIL for each one.
 *
 * It runs against a throwaway in-memory database, so your real data file
 * (data/expense_manager.db) is never touched.
 */
public final class TestRunner {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws Exception {
        // In-memory database — disappears when the program exits.
        Database.initForTests("jdbc:sqlite::memory:");

        System.out.println("Simple Expense Manager — Test Suite");
        System.out.println("===================================");

        run("Password hashing stores no plain text", new TestCase() {
            public void run() throws Exception {
                String hash = PasswordUtil.hash("secret123");
                assertTrue(!hash.contains("secret123"),
                        "hash must not contain the plain password");
                assertTrue(PasswordUtil.verify("secret123", hash),
                        "correct password must verify");
                assertTrue(!PasswordUtil.verify("wrong", hash),
                        "wrong password must fail");
            }
        });

        run("Register a new user", new TestCase() {
            public void run() throws Exception {
                User u = Database.register("Test Student", "test@example.com",
                        "testuser", "pass123", "9999999999");
                assertTrue(u.getUserId() > 0, "user id should be generated");
                assertTrue(!u.isAdmin(), "new users must not be admins");
            }
        });

        run("Duplicate username is rejected", new TestCase() {
            public void run() throws Exception {
                try {
                    Database.register("Another", "other@example.com",
                            "testuser", "pass123", "");
                    fail("expected an exception for duplicate username");
                } catch (IllegalArgumentException expected) {
                    assertTrue(true, "");
                }
            }
        });

        run("Login works with correct password", new TestCase() {
            public void run() throws Exception {
                User u = Database.login("testuser", "pass123");
                assertTrue(u != null, "login should return a user");
                assertTrue("testuser".equals(u.getUsername()),
                        "returned the wrong user");
            }
        });

        run("Login fails with wrong password", new TestCase() {
            public void run() throws Exception {
                User u = Database.login("testuser", "nope");
                assertTrue(u == null, "wrong password must return null");
            }
        });

        run("Admin account was seeded", new TestCase() {
            public void run() throws Exception {
                User admin = Database.login("admin", "admin123");
                assertTrue(admin != null, "admin should be able to log in");
                assertTrue(admin.isAdmin(), "admin should have the ADMIN role");
            }
        });

        run("Default categories were seeded", new TestCase() {
            public void run() throws Exception {
                List<Category> expense = Database.getCategories("EXPENSE");
                List<Category> income = Database.getCategories("INCOME");
                assertTrue(expense.size() >= 5, "at least 5 expense categories");
                assertTrue(income.size() >= 2, "at least 2 income categories");
            }
        });

        run("Add income and expense, check monthly totals", new TestCase() {
            public void run() throws Exception {
                User u = Database.login("testuser", "pass123");
                List<Category> expenseCats = Database.getCategories("EXPENSE");
                List<Category> incomeCats = Database.getCategories("INCOME");
                LocalDate date = LocalDate.of(2026, 9, 10);

                Database.addTransaction(u.getUserId(),
                        incomeCats.get(0).getCategoryId(), 5000, date,
                        Transaction.TYPE_INCOME, "Pocket money", "Cash");
                Database.addTransaction(u.getUserId(),
                        expenseCats.get(0).getCategoryId(), 1200, date,
                        Transaction.TYPE_EXPENSE, "Lunch", "UPI");

                double[] totals = Database.getMonthlyTotals(u.getUserId(), 9, 2026);
                assertTrue(totals[0] == 5000, "income should be 5000, was " + totals[0]);
                assertTrue(totals[1] == 1200, "expense should be 1200, was " + totals[1]);
            }
        });

        run("Negative amount is rejected", new TestCase() {
            public void run() throws Exception {
                User u = Database.login("testuser", "pass123");
                List<Category> cats = Database.getCategories("EXPENSE");
                try {
                    Database.addTransaction(u.getUserId(), cats.get(0).getCategoryId(),
                            -100, LocalDate.now(), Transaction.TYPE_EXPENSE, "", "Cash");
                    fail("expected an exception for negative amount");
                } catch (IllegalArgumentException expected) {
                    assertTrue(true, "");
                }
            }
        });

        run("Search filters by type and keyword", new TestCase() {
            public void run() throws Exception {
                User u = Database.login("testuser", "pass123");
                List<Transaction> expenses = Database.searchTransactions(
                        u.getUserId(), Transaction.TYPE_EXPENSE, 0, null, null, null);
                assertTrue(expenses.size() >= 1, "should find the expense we added");
                for (Transaction t : expenses) {
                    assertTrue(t.isExpense(), "filter leaked an income row");
                }

                List<Transaction> byKeyword = Database.searchTransactions(
                        u.getUserId(), null, 0, null, null, "lunch");
                assertTrue(byKeyword.size() == 1, "keyword search should find 'Lunch'");
            }
        });

        run("Create budget and calculate Over Budget status", new TestCase() {
            public void run() throws Exception {
                User u = Database.login("testuser", "pass123");
                List<Category> cats = Database.getCategories("EXPENSE");
                // We already spent 1200 in Food this month; set a 1000 budget.
                Budget b = Database.createBudget(u.getUserId(),
                        cats.get(0).getCategoryId(), 1000, 9, 2026);
                assertTrue(b.getBudgetId() > 0, "budget id should be generated");

                List<Budget> budgets = Database.getBudgets(u.getUserId(), 9, 2026);
                Budget food = null;
                for (Budget x : budgets) {
                    if (x.getCategoryId() == cats.get(0).getCategoryId()) {
                        food = x;
                    }
                }
                assertTrue(food != null, "budget should appear in the month list");
                assertTrue(food.getSpentAmount().compareTo(new java.math.BigDecimal("1200")) == 0,
                        "spent should be 1200, was " + food.getSpentAmount());
                assertTrue(Budget.STATUS_OVER.equals(food.getStatus()),
                        "status should be Over Budget, was " + food.getStatus());
            }
        });

        run("Duplicate budget for same month is rejected", new TestCase() {
            public void run() throws Exception {
                User u = Database.login("testuser", "pass123");
                List<Category> cats = Database.getCategories("EXPENSE");
                try {
                    Database.createBudget(u.getUserId(),
                            cats.get(0).getCategoryId(), 500, 9, 2026);
                    fail("expected an exception for duplicate budget");
                } catch (IllegalArgumentException expected) {
                    assertTrue(true, "");
                }
            }
        });

        run("Budget status Within / Warning / Reached", new TestCase() {
            public void run() throws Exception {
                User u = Database.login("testuser", "pass123");
                List<Category> cats = Database.getCategories("EXPENSE");
                int transportId = -1;
                for (Category c : cats) {
                    if ("Transport".equals(c.getName())) {
                        transportId = c.getCategoryId();
                    }
                }
                assertTrue(transportId > 0, "Transport category should exist");

                // No spending yet → Within Budget
                Database.createBudget(u.getUserId(), transportId, 1000, 10, 2026);
                List<Budget> list = Database.getBudgets(u.getUserId(), 10, 2026);
                Budget b = list.get(0);
                assertTrue(Budget.STATUS_WITHIN.equals(b.getStatus()),
                        "fresh budget should be Within, was " + b.getStatus());

                // Spend 850 → Warning (85% ≥ 80%)
                Database.addTransaction(u.getUserId(), transportId, 850,
                        LocalDate.of(2026, 10, 5), Transaction.TYPE_EXPENSE,
                        "Bus pass", "Cash");
                b = Database.getBudgets(u.getUserId(), 10, 2026).get(0);
                assertTrue(Budget.STATUS_WARNING.equals(b.getStatus()),
                        "85% should be Warning, was " + b.getStatus());

                // Spend 150 more → exactly 1000 → Budget Reached
                Database.addTransaction(u.getUserId(), transportId, 150,
                        LocalDate.of(2026, 10, 6), Transaction.TYPE_EXPENSE,
                        "Taxi", "Cash");
                b = Database.getBudgets(u.getUserId(), 10, 2026).get(0);
                assertTrue(Budget.STATUS_REACHED.equals(b.getStatus()),
                        "exactly at limit should be Reached, was " + b.getStatus());
            }
        });

        run("Category totals are grouped correctly", new TestCase() {
            public void run() throws Exception {
                User u = Database.login("testuser", "pass123");
                Map<String, Double> totals = Database.getCategoryTotals(
                        u.getUserId(), "EXPENSE", 9, 2026);
                assertTrue(totals.size() >= 1, "should have at least one category");
                double sum = 0;
                for (double v : totals.values()) {
                    sum += v;
                }
                double[] month = Database.getMonthlyTotals(u.getUserId(), 9, 2026);
                assertTrue(Math.abs(sum - month[1]) < 0.01,
                        "category totals should add up to monthly expense");
            }
        });

        run("Delete transaction updates totals", new TestCase() {
            public void run() throws Exception {
                User u = Database.login("testuser", "pass123");
                // Restrict to September so we delete a row from that month.
                List<Transaction> list = Database.searchTransactions(
                        u.getUserId(), Transaction.TYPE_EXPENSE, 0,
                        LocalDate.of(2026, 9, 1), LocalDate.of(2026, 9, 30), null);
                int beforeCount = list.size();
                double beforeTotal = Database.getMonthlyTotals(
                        u.getUserId(), 9, 2026)[1];

                Database.deleteTransaction(list.get(0).getTransactionId());

                int afterCount = Database.searchTransactions(
                        u.getUserId(), Transaction.TYPE_EXPENSE, 0,
                        LocalDate.of(2026, 9, 1), LocalDate.of(2026, 9, 30),
                        null).size();
                double afterTotal = Database.getMonthlyTotals(
                        u.getUserId(), 9, 2026)[1];
                assertTrue(afterCount == beforeCount - 1, "one row should be gone");
                assertTrue(afterTotal < beforeTotal,
                        "expense total should have dropped");
            }
        });

        run("Admin can see all users; user count is correct", new TestCase() {
            public void run() throws Exception {
                List<User> users = Database.getAllUsers();
                assertTrue(users.size() >= 2,
                        "should have at least admin + testuser");
                boolean foundAdmin = false;
                for (User u : users) {
                    if (u.isAdmin()) {
                        foundAdmin = true;
                    }
                }
                assertTrue(foundAdmin, "at least one admin should exist");
            }
        });

        run("BigDecimal precision prevents floating point drift", new TestCase() {
            public void run() throws Exception {
                java.math.BigDecimal a = new java.math.BigDecimal("0.10");
                java.math.BigDecimal b = new java.math.BigDecimal("0.20");
                java.math.BigDecimal sum = a.add(b);
                assertTrue(sum.compareTo(new java.math.BigDecimal("0.30")) == 0,
                        "0.10 + 0.20 must equal exact 0.30 in BigDecimal");
                // In primitive double, 0.1 + 0.2 != 0.3 due to IEEE-754 drift
                assertTrue((0.1 + 0.2) != 0.3,
                        "Primitive double has floating point drift (demonstrating why BigDecimal is used)");
            }
        });

        run("Test database runs on the SQLite engine", new TestCase() {
            public void run() throws Exception {
                assertTrue(dao.DBConnection.getActiveEngine() == dao.DBConnection.EngineType.SQLITE,
                        "in-memory test database should be SQLite");
            }
        });

        System.out.println();
        System.out.println(passed + " passed, " + failed + " failed, "
                + (passed + failed) + " total");
        Database.close();
        System.exit(failed == 0 ? 0 : 1);
    }

    // ------------------------------------------------------------------
    // Tiny test framework
    // ------------------------------------------------------------------

    interface TestCase {
        void run() throws Exception;
    }

    private static void run(String name, TestCase test) {
        try {
            test.run();
            System.out.println("  PASS  " + name);
            passed++;
        } catch (Throwable t) {
            System.out.println("  FAIL  " + name);
            System.out.println("        " + t.getMessage());
            failed++;
        }
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void fail(String message) {
        throw new AssertionError(message);
    }
}
