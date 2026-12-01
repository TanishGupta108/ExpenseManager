package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import model.Category;

/**
 * Data Access Object (DAO) for Category operations.
 */
public final class CategoryDAO {

    private CategoryDAO() {
    }

    public static List<Category> getCategories(String type) throws SQLException {
        List<Category> list = new ArrayList<>();
        String sql = (type == null)
                ? "SELECT category_id, name, type FROM categories ORDER BY name ASC"
                : "SELECT category_id, name, type FROM categories WHERE type = ? ORDER BY name ASC";

        Connection conn = DBConnection.getConnection();
        if (type == null) {
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                while (rs.next()) {
                    list.add(new Category(rs.getInt("category_id"), rs.getString("name"), rs.getString("type")));
                }
            }
        } else {
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, type);
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        list.add(new Category(rs.getInt("category_id"), rs.getString("name"), rs.getString("type")));
                    }
                }
            }
        }
        return list;
    }

    public static Category addCategory(String name, String type) throws SQLException {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Category name cannot be empty.");
        }
        if (!"EXPENSE".equals(type) && !"INCOME".equals(type)) {
            throw new IllegalArgumentException("Category type must be EXPENSE or INCOME.");
        }

        String sql = "INSERT INTO categories (name, type) VALUES (?, ?)";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, name.trim());
            stmt.setString(2, type);
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return new Category(keys.getInt(1), name.trim(), type);
                }
            }
        } catch (SQLException ex) {
            if (ex.getMessage().toLowerCase().contains("unique")) {
                throw new IllegalArgumentException("Category '" + name + "' already exists for " + type + ".");
            }
            throw ex;
        }
        return null;
    }

    public static boolean deleteCategory(int categoryId) throws SQLException {
        String sql = "DELETE FROM categories WHERE category_id = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, categoryId);
            return stmt.executeUpdate() > 0;
        }
    }
}
