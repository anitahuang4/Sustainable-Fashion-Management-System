package com.sustainablefashion.service;

import com.sustainablefashion.dao.ListingDAO;
import com.sustainablefashion.dao.ReviewDAO;
import com.sustainablefashion.dao.UserDAO;
import com.sustainablefashion.model.Review;

import java.sql.SQLException;
import java.util.List;

/**
 * Service layer for review-related business rules.
 */
public class ReviewService {

    private final ReviewDAO reviewDAO;
    private final ListingDAO listingDAO;
    private final UserDAO userDAO;

    /**
     * Creates a ReviewService with the required DAOs.
     */
    public ReviewService() {
        reviewDAO = new ReviewDAO();
        listingDAO = new ListingDAO();
        userDAO = new UserDAO();
    }

    /**
     * Creates a review after validating its information.
     *
     * @param review the review to create
     * @throws IllegalArgumentException if the review is invalid
     * @throws SQLException if a database error occurs
     */
    public void createReview(Review review) throws SQLException {
        validateReview(review);

        if (listingDAO.getListingByID(review.getListingID()) == null) {
            throw new IllegalArgumentException(
                    "The selected listing does not exist."
            );
        }

        if (userDAO.getUserByID(review.getUserID()) == null) {
            throw new IllegalArgumentException(
                    "The selected user does not exist."
            );
        }

        review.setDescription(review.getDescription().trim());
        reviewDAO.addReview(review);
    }

    /**
     * Retrieves a review by ID.
     *
     * @param reviewID the review ID
     * @return the matching review, or null if not found
     * @throws SQLException if a database error occurs
     */
    public Review getReviewByID(int reviewID) throws SQLException {
        return reviewDAO.getReviewByID(reviewID);
    }

    /**
     * Retrieves all reviews.
     *
     * @return all reviews
     * @throws SQLException if a database error occurs
     */
    public List<Review> getAllReviews() throws SQLException {
        return reviewDAO.getAllReviews();
    }

    /**
     * Retrieves all reviews for a listing.
     *
     * @param listingID the listing ID
     * @return reviews for the listing
     * @throws SQLException if a database error occurs
     */
    public List<Review> getReviewsByListingID(int listingID)
            throws SQLException {
        return reviewDAO.getReviewsByListingID(listingID);
    }

    /**
     * Updates an existing review after validation.
     *
     * @param review the review containing updated information
     * @throws IllegalArgumentException if the review is invalid
     * @throws SQLException if a database error occurs
     */
    public void updateReview(Review review) throws SQLException {
        validateReview(review);

        if (reviewDAO.getReviewByID(review.getReviewID()) == null) {
            throw new IllegalArgumentException(
                    "This review does not exist."
            );
        }

        if (listingDAO.getListingByID(review.getListingID()) == null) {
            throw new IllegalArgumentException(
                    "The selected listing does not exist."
            );
        }

        if (userDAO.getUserByID(review.getUserID()) == null) {
            throw new IllegalArgumentException(
                    "The selected user does not exist."
            );
        }

        review.setDescription(review.getDescription().trim());
        reviewDAO.updateReview(review);
    }

    /**
     * Deletes an existing review.
     *
     * @param reviewID the review ID to delete
     * @throws IllegalArgumentException if the review does not exist
     * @throws SQLException if a database error occurs
     */
    public void deleteReview(int reviewID) throws SQLException {
        if (reviewDAO.getReviewByID(reviewID) == null) {
            throw new IllegalArgumentException(
                    "This review does not exist."
            );
        }

        reviewDAO.deleteReview(reviewID);
    }

    /**
     * Validates review fields.
     *
     * @param review the review to validate
     */
    private void validateReview(Review review) {
        if (review == null) {
            throw new IllegalArgumentException("Review is required.");
        }

        if (review.getListingID() <= 0) {
            throw new IllegalArgumentException(
                    "Listing ID must be greater than zero."
            );
        }

        if (review.getUserID() <= 0) {
            throw new IllegalArgumentException(
                    "User ID must be greater than zero."
            );
        }

        if (review.getRating() < 1 || review.getRating() > 5) {
            throw new IllegalArgumentException(
                    "Rating must be between 1 and 5."
            );
        }

        if (review.getDescription() == null
                || review.getDescription().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Review description is required."
            );
        }
    }
}
