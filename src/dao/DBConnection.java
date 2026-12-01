package dao;

import java.io.File;
import java.io.FileInputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * Manages JDBC connections with dual-mode support:
 * 1. Cloud / Remote MySQL (Primary when configured and available)
 * 2. Embedded SQLite (Zero-configuration offline fallback)
 *
 * Implements the Singleton pattern for connection lifecycle management.
 */
public final class DBConnection {

    public enum EngineType {
        SQLITE, MYSQL
    }

    private static Connection connection;
    private static EngineType activeEngine = EngineType.SQLITE;

    private DBConnection() {
    }

    /**
     * Initializes the connection using configuration from config.properties.
     * Auto-detects cloud/remote MySQL with seamless SQLite fallback.
     */
    public static synchronized void init() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            return;
        }

        Properties props = loadProperties();
        String mode = props.getProperty("db.mode", "auto").trim().toLowerCase();
        String mysqlUrl = props.getProperty("db.mysql.url", "").trim();
        String mysqlUser = props.getProperty("db.mysql.user", "root").trim();
        String mysqlPassword = props.getProperty("db.mysql.password", "").trim();

        boolean connected = false;

        // Try MySQL if mode is 'mysql' or 'auto' and URL is given
        if (("auto".equals(mode) || "mysql".equals(mode)) && !mysqlUrl.isEmpty()) {
            try {
                // Short login timeout (3 seconds) to prevent hanging if server is unreachable
                DriverManager.setLoginTimeout(3);
                connection = DriverManager.getConnection(mysqlUrl, mysqlUser, mysqlPassword);
                activeEngine = EngineType.MYSQL;
                System.out.println("[DBConnection] Connected to MySQL: " + mysqlUrl);
                connected = true;
            } catch (Exception ex) {
                System.out.println("[DBConnection] MySQL unavailable (" + ex.getMessage() + ")");
                if ("mysql".equals(mode)) {
                    throw new SQLException("Failed to connect to required MySQL server: " + ex.getMessage(), ex);
                }
            }
        }

        // Fallback to embedded SQLite
        if (!connected) {
            new File("data").mkdirs();
            String sqliteUrl = props.getProperty("db.sqlite.url", "jdbc:sqlite:data/expense_manager.db").trim();
            connection = DriverManager.getConnection(sqliteUrl);
            activeEngine = EngineType.SQLITE;
            System.out.println("[DBConnection] Using SQLite database: " + sqliteUrl);

            // Enable foreign keys in SQLite
            try (Statement stmt = connection.createStatement()) {
                stmt.execute("PRAGMA foreign_keys = ON");
            }
        }

        createTables();
        seedData();
    }

    /**
     * Initializes a connection for automated tests with a given URL (e.g. in-memory).
     */
    public static synchronized void initForTests(String testUrl) throws SQLException {
        close();
        connection = DriverManager.getConnection(testUrl);
        activeEngine = testUrl.contains("mysql") ? EngineType.MYSQL : EngineType.SQLITE;
        if (activeEngine == EngineType.SQLITE) {
            try (Statement stmt = connection.createStatement()) {
                stmt.execute("PRAGMA foreign_keys = ON");
            }
        }
        createTables();
        seedData();
    }

    public static synchronized Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            init();
        }
        return connection;
    }

    public static synchronized EngineType getActiveEngine() {
        return activeEngine;
    }

    public static synchronized boolean isMySQL() {
        return activeEngine == EngineType.MYSQL;
    }

    public static synchronized void close() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException ignored) {
            }
            connection = null;
        }
    }

    private static Properties loadProperties() {
        Properties props = new Properties();
        File configFile = new File("config.properties");
        if (configFile.exists()) {
            try (FileInputStream in = new FileInputStream(configFile)) {
                props.load(in);
            } catch (Exception e) {
                System.out.println("[DBConnection] Warning: could not load config.properties: " + e.getMessage());
            }
        }
        return props;
    }

    private static void createTables() throws SQLException {
        boolean mysql = isMySQL();
        String pk = mysql ? "INT PRIMARY KEY AUTO_INCREMENT" : "INTEGER PRIMARY KEY AUTOINCREMENT";
        String txt = mysql ? "VARCHAR(255)" : "TEXT";

        try (Statement stmt = connection.createStatement()) {
            stmt.execute(
                    "CREATE TABLE IF NOT EXISTS users ("
                  + "  user_id    " + pk + ","
                  + "  name       " + txt + " NOT NULL,"
                  + "  email      " + (mysql ? "VARCHAR(191)" : "TEXT") + " NOT NULL UNIQUE,"
                  + "  username   " + (mysql ? "VARCHAR(191)" : "TEXT") + " NOT NULL UNIQUE,"
                  + "  password   " + txt + " NOT NULL,"
                  + "  phone      " + (mysql ? "VARCHAR(50)" : "TEXT") + ","
                  + "  role       " + (mysql ? "VARCHAR(20)" : "TEXT") + " NOT NULL DEFAULT 'USER'"
                  + ")"
            );

            stmt.execute(
                    "CREATE TABLE IF NOT EXISTS categories ("
                  + "  category_id " + pk + ","
                  + "  name        " + (mysql ? "VARCHAR(100)" : "TEXT") + " NOT NULL,"
                  + "  type        " + (mysql ? "VARCHAR(20)" : "TEXT") + " NOT NULL,"
                  + "  UNIQUE(name, type)"
                  + ")"
            );

            stmt.execute(
                    "CREATE TABLE IF NOT EXISTS transactions ("
                  + "  transaction_id " + pk + ","
                  + "  user_id        INT NOT NULL,"
                  + "  category_id    INT NOT NULL,"
                  + "  amount         DECIMAL(12,2) NOT NULL,"
                  + "  date           " + (mysql ? "VARCHAR(10)" : "TEXT") + " NOT NULL,"
                  + "  type           " + (mysql ? "VARCHAR(20)" : "TEXT") + " NOT NULL,"
                  + "  description    " + txt + ","
                  + "  payment_method " + (mysql ? "VARCHAR(50)" : "TEXT") + ","
                  + "  FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,"
                  + "  FOREIGN KEY (category_id) REFERENCES categories(category_id)"
                  + ")"
            );

            stmt.execute(
                    "CREATE TABLE IF NOT EXISTS budgets ("
                  + "  budget_id   " + pk + ","
                  + "  user_id     INT NOT NULL,"
                  + "  category_id INT NOT NULL,"
                  + "  amount      DECIMAL(12,2) NOT NULL,"
                  + "  month       INT NOT NULL,"
                  + "  year        INT NOT NULL,"
                  + "  UNIQUE(user_id, category_id, month, year),"
                  + "  FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,"
                  + "  FOREIGN KEY (category_id) REFERENCES categories(category_id)"
                  + ")"
            );
        }
    }

    private static void seedData() throws SQLException {
        // Seed default admin and categories if missing
        try (Statement stmt = connection.createStatement()) {
            java.sql.ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM users WHERE username = 'admin'");
            if (rs.next() && rs.getInt(1) == 0) {
                String hash = util.PasswordUtil.hash("admin123");
                String sql = "INSERT INTO users (name, email, username, password, phone, role) "
                           + "VALUES ('Administrator', 'admin@example.com', 'admin', '" + hash + "', '9876543210', 'ADMIN')";
                stmt.executeUpdate(sql);
            }

            String[][] defaultCats = {
                {"Food", "EXPENSE"}, {"Transport", "EXPENSE"}, {"Shopping", "EXPENSE"},
                {"Education", "EXPENSE"}, {"Entertainment", "EXPENSE"}, {"Bills", "EXPENSE"},
                {"Healthcare", "EXPENSE"}, {"Rent", "EXPENSE"}, {"Other", "EXPENSE"},
                {"Salary", "INCOME"}, {"Freelance", "INCOME"}, {"Other", "INCOME"}
            };

            for (String[] cat : defaultCats) {
                java.sql.ResultSet crs = stmt.executeQuery(
                    "SELECT COUNT(*) FROM categories WHERE name = '" + cat[0] + "' AND type = '" + cat[1] + "'"
                );
                if (crs.next() && crs.getInt(1) == 0) {
                    stmt.executeUpdate(
                        "INSERT INTO categories (name, type) VALUES ('" + cat[0] + "', '" + cat[1] + "')"
                    );
                }
            }
        }
    }
}
