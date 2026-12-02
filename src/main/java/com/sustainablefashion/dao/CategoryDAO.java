package com.sustainablefashion.dao;

import com.sustainablefashion.database.DatabaseConnection;
import com.sustainablefashion.model.Category;
import java.util.List;
import java.util.ArrayList;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class CategoryDAO {

    /**
     * Adds a category to the database and assigns its generated ID.
     *
     * @param category the category to add
     * @throws SQLException if a database error occurs
     */
    public void addCategory(Category category) throws SQLException {
        String sql = """
            INSERT INTO Categories (CategoryName)
            VALUES (?)
        """;

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)
        ) {
            pstmt.setString(1, category.getCategoryName());

            pstmt.executeUpdate();

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    category.setCategoryID(generatedKeys.getInt(1));
                }
            }
        }
    }

    /**
     * Retrieves a category from the database by its ID.
     *
     * @param categoryID the ID of the category to retrieve
     * @return the matching category, or null if no category is found
     * @throws SQLException if a database error occurs
     */
    public Category getCategoryByID(int categoryID) throws SQLException {
        String sql = """
            SELECT *
            FROM Categories
            WHERE CategoryID = ?
        """;

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
        ) {
            pstmt.setInt(1, categoryID);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs); 
                }
            }
        }

        return null;
    }

    /**
     * Retrieves all categories from the database.
     *
     * @return a list of all categories
     * @throws SQLException if a database error occurs
     */
    public List<Category> getAllCategories() throws SQLException {
        String sql = """
            SELECT CategoryID, CategoryName
            FROM Categories
            ORDER BY CategoryID
        """;

        List<Category> categories = new ArrayList<>();

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery()
        ) {
            while (rs.next()) {
                categories.add(mapRow(rs));
            }
        }

        return categories;
    }

    /**
     * Updates an existing category.
     *
     * @param category the category containing the updated values
     * @throws SQLException if a database error occurs
     */
    public void updateCategory(Category category) throws SQLException {
        String sql = """
            UPDATE Categories
            SET CategoryName = ?
            WHERE CategoryID = ?
        """;

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setString(1, category.getCategoryName());
            pstmt.setInt(2, category.getCategoryID());
            pstmt.executeUpdate();
        }
    }

    /**
     * Deletes a category by its ID.
     *
     * @param categoryID the ID of the category to delete
     * @throws SQLException if a database error occurs
     */
    public void deleteCategory(int categoryID) throws SQLException {
        String sql = """
            DELETE FROM Categories
            WHERE CategoryID = ?
        """;

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setInt(1, categoryID);
            pstmt.executeUpdate();
        }
    }

    private Category mapRow(ResultSet rs) throws SQLException {
        return new Category(
            rs.getInt("CategoryID"),
            rs.getString("CategoryName")
        );
    }

}

