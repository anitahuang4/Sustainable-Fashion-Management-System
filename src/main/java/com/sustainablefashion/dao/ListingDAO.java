package com.sustainablefashion.dao;

import com.sustainablefashion.database.DatabaseConnection;
import com.sustainablefashion.model.Listing;
import java.util.List;
import java.util.ArrayList;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class ListingDAO {

    // INSERT/CREATE operation
    /**
     * Adds a new listing to the database.
     *
     * @param listing the listing to add
     * @throws SQLException if a database error occurs
     */
    public void addListing(Listing listing) throws SQLException {
        String sql = """
                INSERT INTO Listings (ItemID, SellerID, ListingType, Price, Status)
                VALUES (?, ?, ?, ?, ?)
            """;

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)
        ) {
            pstmt.setInt(1, listing.getItemID());
            pstmt.setInt(2, listing.getSellerID());
            pstmt.setString(3, listing.getListingType());
            pstmt.setBigDecimal(4, listing.getPrice());
            pstmt.setString(5, listing.getStatus());

            pstmt.executeUpdate();

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    listing.setListingID(generatedKeys.getInt(1));
                }
                
            }
        }
    }

    // READ operations
    /**
     * Retrieves a listing from the database by its listing ID.
     * 
     * @param listingID the ID of the listing to retrieve
     * @return the matching Listing object, or null if no listing is found
     * @throws SQLException if a database error occurs
     */
    public Listing getListingByID(int listingID) throws SQLException {
        String sql = """
            SELECT *
            FROM Listings
            WHERE ListingID = ?
        """;

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setInt(1, listingID);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Listing(
                        listingID,
                        rs.getInt("ItemID"),
                        rs.getInt("SellerID"),
                        rs.getString("ListingType"),
                        rs.getBigDecimal("Price"),
                        rs.getString("Status")
                    );
                }
            }
        }

        return null;
    }

    /**
     * Retrieves all listings from the database.
     * 
     * @return list of all Listing objects, or empty list if no listings are found
     * @throws SQLException if a database error occurs
     */
    public List<Listing> getAllListings() throws SQLException {
        String sql = """
            SELECT *
            FROM Listings
            ORDER BY ListingID
        """;

        try (
            Connection conn = DatabaseConnection.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql)
        ) {
            List<Listing> listings = new ArrayList<>();

            while (rs.next()) {
                listings.add(new Listing(
                    rs.getInt("ListingID"),
                    rs.getInt("ItemID"),
                    rs.getInt("SellerID"),
                    rs.getString("ListingType"),
                    rs.getBigDecimal("Price"),
                    rs.getString("Status")
                ));
            }

            return listings;
        }
    }

    /**
     * Retrieves all listings associated with a specific seller.
     * 
     * @param sellerID the ID of the seller whose listings are retrieved
     * @return list of Listing objects associated with the seller, or an empty list if no listings are found
     * @throws SQLException if a database error occurs
     */
    public List<Listing> getListingsBySellerID(int sellerID) throws SQLException {
        String sql = """
            SELECT *
            FROM Listings
            WHERE SellerID = ?
        """;

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setInt(1, sellerID);

            try (ResultSet rs = pstmt.executeQuery()) {
                List<Listing> listings = new ArrayList<>();

                while (rs.next()) {
                    listings.add(new Listing(
                        rs.getInt("ListingID"),
                        rs.getInt("ItemID"),
                        rs.getInt("SellerID"),
                        rs.getString("ListingType"),
                        rs.getBigDecimal("Price"),
                        rs.getString("Status")
                    ));
                }

                return listings;
            }
        }
    }

    /**
     * Retrieves all listings with a specific status.
     *
     * @param status the status of the listings to retrieve
     * @return list of Listing objects with the specified status,
     *         or an empty list if no listings are found
     * @throws SQLException if a database error occurs
     */
    public List<Listing> getListingsByStatus(String status) throws SQLException {
        String sql = """
            SELECT *
            FROM Listings
            WHERE Status = ?
            ORDER BY ListingID
            """;

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setString(1, status);

            try (ResultSet rs = pstmt.executeQuery()) {
                List<Listing> listings = new ArrayList<>();

                while (rs.next()) {
                    listings.add(new Listing(
                        rs.getInt("ListingID"),
                        rs.getInt("ItemID"),
                        rs.getInt("SellerID"),
                        rs.getString("ListingType"),
                        rs.getBigDecimal("Price"),
                        rs.getString("Status")
                    ));
                }

                return listings;
            }
        }
    }

    /**
     * Retrieves an active listing associated with a specific item.
     * 
     * @param itemID the ID of the item that is being listed
     * @return the active Listing associated with the item, or null if no active listing is found
     * @throws SQLException if a database error occurs
     */
    public Listing getActiveListingByItemID(int itemID) throws SQLException{
        String sql = """
            SELECT *
            FROM Listings
            WHERE ItemID = ? AND Status = 'AVAILABLE'
        """;

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setInt(1, itemID);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Listing(
                        rs.getInt("ListingID"),
                        itemID,
                        rs.getInt("SellerID"),
                        rs.getString("ListingType"),
                        rs.getBigDecimal("Price"),
                        rs.getString("Status")
                    );
                }
            }
        }

        return null;
    }

    // UPDATE operation
    /**
     * Updates an existing listing in the database.
     * 
     * @param listing the listing to update
     * @throws SQLException if a database error occurs
     */
    public void updateListing(Listing listing) throws SQLException {
        String sql = """
            UPDATE Listings
            SET ItemID = ?, SellerID = ?, ListingType = ?, Price = ?, Status = ?
            WHERE ListingID = ?
        """;

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setInt(1, listing.getItemID());
            pstmt.setInt(2, listing.getSellerID());
            pstmt.setString(3, listing.getListingType());
            pstmt.setBigDecimal(4, listing.getPrice());
            pstmt.setString(5, listing.getStatus());
            pstmt.setInt(6, listing.getListingID());

            pstmt.executeUpdate();
        }
    }

    // DELETE operation
    /**
     * Delete an existing listing from the database.
     * 
     * @param listingID the listingID of the listing to delete
     * @throws SQLException if a database error occurs
     */
    public void deleteListing(int listingID) throws SQLException {
        String sql = """
            DELETE FROM Listings
            WHERE ListingID = ?
        """;

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setInt(1, listingID);

            pstmt.executeUpdate();
        }
    }
}
