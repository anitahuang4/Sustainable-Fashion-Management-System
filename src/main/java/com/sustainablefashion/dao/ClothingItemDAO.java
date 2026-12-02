package com.sustainablefashion.dao;

import com.sustainablefashion.database.DatabaseConnection;
import com.sustainablefashion.model.ClothingItem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ClothingItemDAO {

    /**
     * Adds a clothing item to the database and assigns its generated ID.
     *
     * @param clothingItem the clothing item to add
     * @throws SQLException if a database error occurs
     */
    public void addClothingItem(ClothingItem clothingItem) throws SQLException {
        String sql = """
            INSERT INTO ClothingItems (CategoryID, Brand, Size, `Condition`)
            VALUES (?, ?, ?, ?)
        """;

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)
        ) {
            pstmt.setInt(1, clothingItem.getCategoryID());
            pstmt.setString(2, clothingItem.getBrand());
            pstmt.setString(3, clothingItem.getSize());
            pstmt.setString(4, clothingItem.getCondition());
            pstmt.executeUpdate();

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    clothingItem.setItemID(generatedKeys.getInt(1));
                }
            }
        }
    }

    /**
     * Retrieves a clothing item by its ID.
     *
     * @param itemID the ID of the clothing item
     * @return the matching clothing item, or null if none is found
     * @throws SQLException if a database error occurs
     */
    public ClothingItem getClothingItemByID(int itemID) throws SQLException {
        String sql = """
            SELECT ItemID, CategoryID, Brand, Size, `Condition`
            FROM ClothingItems
            WHERE ItemID = ?
        """;

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setInt(1, itemID);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }

        return null;
    }

    /**
     * Retrieves all clothing items.
     *
     * @return all clothing items, or an empty list if none exist
     * @throws SQLException if a database error occurs
     */
    public List<ClothingItem> getAllClothingItems() throws SQLException {
        String sql = """
            SELECT ItemID, CategoryID, Brand, Size, `Condition`
            FROM ClothingItems
            ORDER BY ItemID
        """;

        List<ClothingItem> clothingItems = new ArrayList<>();

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery()
        ) {
            while (rs.next()) {
                clothingItems.add(mapRow(rs));
            }
        }

        return clothingItems;
    }

    /**
     * Retrieves all clothing items assigned to a category.
     *
     * @param categoryID the category ID to search for
     * @return matching clothing items, or an empty list if none exist
     * @throws SQLException if a database error occurs
     */
    public List<ClothingItem> getClothingItemsByCategoryID(int categoryID) throws SQLException {
        String sql = """
            SELECT ItemID, CategoryID, Brand, Size, `Condition`
            FROM ClothingItems
            WHERE CategoryID = ?
            ORDER BY ItemID
        """;

        List<ClothingItem> clothingItems = new ArrayList<>();

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setInt(1, categoryID);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    clothingItems.add(mapRow(rs));
                }
            }
        }

        return clothingItems;
    }

    /**
     * Checks whether a category is referenced by any clothing item.
     *
     * @param categoryID the category ID to check
     * @return true if at least one clothing item uses the category
     * @throws SQLException if a database error occurs
     */
    public boolean hasClothingItemsByCategoryID(int categoryID) throws SQLException {
        String sql = """
            SELECT 1
            FROM ClothingItems
            WHERE CategoryID = ?
            LIMIT 1
        """;

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setInt(1, categoryID);

            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Updates an existing clothing item.
     *
     * @param clothingItem the clothing item containing updated values
     * @throws SQLException if a database error occurs
     */
    public void updateClothingItem(ClothingItem clothingItem) throws SQLException {
        String sql = """
            UPDATE ClothingItems
            SET CategoryID = ?, Brand = ?, Size = ?, `Condition` = ?
            WHERE ItemID = ?
        """;

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setInt(1, clothingItem.getCategoryID());
            pstmt.setString(2, clothingItem.getBrand());
            pstmt.setString(3, clothingItem.getSize());
            pstmt.setString(4, clothingItem.getCondition());
            pstmt.setInt(5, clothingItem.getItemID());
            pstmt.executeUpdate();
        }
    }

    /**
     * Deletes a clothing item by its ID.
     *
     * @param itemID the ID of the clothing item to delete
     * @throws SQLException if a database error occurs
     */
    public void deleteClothingItem(int itemID) throws SQLException {
        String sql = """
            DELETE FROM ClothingItems
            WHERE ItemID = ?
        """;

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setInt(1, itemID);
            pstmt.executeUpdate();
        }
    }

    private ClothingItem mapRow(ResultSet rs) throws SQLException {
        return new ClothingItem(
                rs.getInt("ItemID"),
                rs.getInt("CategoryID"),
                rs.getString("Brand"),
                rs.getString("Size"),
                rs.getString("Condition")
        );
    }
}
