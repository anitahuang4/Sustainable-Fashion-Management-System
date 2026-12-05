package com.sustainablefashion.dao;

import com.sustainablefashion.database.DatabaseConnection;
import com.sustainablefashion.model.Review;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data access object for Reviews.
 *
 * This class executes SQL statements that create, read, update,
 * and delete review records.
 */
public class ReviewDAO {

    /**
     * Adds a review to the database and assigns its generated ID.
     *
     * @param review the review to add
     * @throws SQLException if a database error occurs
     */
    public void addReview(Review review) throws SQLException {
        String sql = """
            INSERT INTO Reviews
                (ListingID, UserID, Rating, Description)
            VALUES (?, ?, ?, ?)
        """;

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt =
                    conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)
        ) {
            pstmt.setInt(1, review.getListingID());
            pstmt.setInt(2, review.getUserID());
            pstmt.setInt(3, review.getRating());
            pstmt.setString(4, review.getDescription());

            pstmt.executeUpdate();

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    review.setReviewID(generatedKeys.getInt(1));
                }
            }
        }
    }

    /**
     * Retrieves a review by its ID.
     *
     * @param reviewID the review ID
     * @return the matching review, or null if it does not exist
     * @throws SQLException if a database error occurs
     */
    public Review getReviewByID(int reviewID) throws SQLException {
        String sql = """
            SELECT ReviewID, ListingID, UserID, Rating, Description
            FROM Reviews
            WHERE ReviewID = ?
        """;

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setInt(1, reviewID);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }

        return null;
    }

    /**
     * Retrieves all reviews.
     *
     * @return all reviews, or an empty list if none exist
     * @throws SQLException if a database error occurs
     */
    public List<Review> getAllReviews() throws SQLException {
        String sql = """
            SELECT ReviewID, ListingID, UserID, Rating, Description
            FROM Reviews
            ORDER BY ReviewID
        """;

        List<Review> reviews = new ArrayList<>();

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery()
        ) {
            while (rs.next()) {
                reviews.add(mapRow(rs));
            }
        }

        return reviews;
    }

    /**
     * Retrieves all reviews for a specific listing.
     *
     * @param listingID the listing ID
     * @return reviews associated with the listing
     * @throws SQLException if a database error occurs
     */
    public List<Review> getReviewsByListingID(int listingID)
            throws SQLException {
        String sql = """
            SELECT ReviewID, ListingID, UserID, Rating, Description
            FROM Reviews
            WHERE ListingID = ?
            ORDER BY ReviewID
        """;

        List<Review> reviews = new ArrayList<>();

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setInt(1, listingID);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    reviews.add(mapRow(rs));
                }
            }
        }

        return reviews;
    }

    /**
     * Updates an existing review.
     *
     * @param review the review containing updated values
     * @throws SQLException if a database error occurs
     */
    public void updateReview(Review review) throws SQLException {
        String sql = """
            UPDATE Reviews
            SET ListingID = ?, UserID = ?, Rating = ?, Description = ?
            WHERE ReviewID = ?
        """;

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setInt(1, review.getListingID());
            pstmt.setInt(2, review.getUserID());
            pstmt.setInt(3, review.getRating());
            pstmt.setString(4, review.getDescription());
            pstmt.setInt(5, review.getReviewID());

            pstmt.executeUpdate();
        }
    }

    /**
     * Deletes a review by ID.
     *
     * @param reviewID the review ID to delete
     * @throws SQLException if a database error occurs
     */
    public void deleteReview(int reviewID) throws SQLException {
        String sql = """
            DELETE FROM Reviews
            WHERE ReviewID = ?
        """;

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setInt(1, reviewID);
            pstmt.executeUpdate();
        }
    }

    /**
     * Converts a database row into a Review object.
     *
     * @param rs the result set row
     * @return the mapped review
     * @throws SQLException if a column cannot be read
     */
    private Review mapRow(ResultSet rs) throws SQLException {
        return new Review(
                rs.getInt("ReviewID"),
                rs.getInt("ListingID"),
                rs.getInt("UserID"),
                rs.getInt("Rating"),
                rs.getString("Description")
        );
    }
}
