package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import model.User;
import util.PasswordUtil;

/**
 * Data Access Object (DAO) for User entity operations.
 * Encapsulates all authentication, registration, and user management SQL queries.
 */
public final class UserDAO {

    private UserDAO() {
    }

    public static User authenticate(String username, String password) throws SQLException {
        if (username == null || password == null || username.trim().isEmpty() || password.trim().isEmpty()) {
            return null;
        }

        String sql = "SELECT user_id, name, email, username, password, phone, role FROM users WHERE username = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username.trim());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String storedHash = rs.getString("password");
                    if (PasswordUtil.verify(password, storedHash)) {
                        return mapRow(rs);
                    }
                }
            }
        }
        return null;
    }

    public static User register(String name, String email, String username,
                                String password, String phone) throws SQLException {
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Name cannot be empty.");
        if (email == null || email.trim().isEmpty()) throw new IllegalArgumentException("Email cannot be empty.");
        if (username == null || username.trim().isEmpty()) throw new IllegalArgumentException("Username cannot be empty.");
        if (password == null || password.trim().length() < 4) throw new IllegalArgumentException("Password must be at least 4 characters.");

        String hash = PasswordUtil.hash(password);
        String sql = "INSERT INTO users (name, email, username, password, phone, role) VALUES (?, ?, ?, ?, ?, 'USER')";
        Connection conn = DBConnection.getConnection();

        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, name.trim());
            stmt.setString(2, email.trim().toLowerCase());
            stmt.setString(3, username.trim());
            stmt.setString(4, hash);
            stmt.setString(5, phone != null ? phone.trim() : "");
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    return new User(id, name.trim(), email.trim().toLowerCase(),
                            username.trim(), phone != null ? phone.trim() : "", "USER");
                }
            }
        } catch (SQLException ex) {
            String msg = ex.getMessage().toLowerCase();
            if (msg.contains("unique") && msg.contains("username")) {
                throw new IllegalArgumentException("Username '" + username + "' is already taken.");
            }
            if (msg.contains("unique") && msg.contains("email")) {
                throw new IllegalArgumentException("Email '" + email + "' is already registered.");
            }
            throw ex;
        }
        return null;
    }

    public static List<User> getAllUsers() throws SQLException {
        List<User> list = new ArrayList<>();
        String sql = "SELECT user_id, name, email, username, phone, role FROM users ORDER BY user_id ASC";
        Connection conn = DBConnection.getConnection();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new User(
                        rs.getInt("user_id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("username"),
                        rs.getString("phone"),
                        rs.getString("role")
                ));
            }
        }
        return list;
    }

    public static boolean updateUserRole(int userId, String newRole) throws SQLException {
        if (!"USER".equals(newRole) && !"ADMIN".equals(newRole)) {
            throw new IllegalArgumentException("Invalid role: " + newRole);
        }
        String sql = "UPDATE users SET role = ? WHERE user_id = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newRole);
            stmt.setInt(2, userId);
            return stmt.executeUpdate() > 0;
        }
    }

    public static boolean deleteUser(int userId) throws SQLException {
        String sql = "DELETE FROM users WHERE user_id = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            return stmt.executeUpdate() > 0;
        }
    }

    private static User mapRow(ResultSet rs) throws SQLException {
        return new User(
                rs.getInt("user_id"),
                rs.getString("name"),
                rs.getString("email"),
                rs.getString("username"),
                rs.getString("phone"),
                rs.getString("role")
        );
    }
}
