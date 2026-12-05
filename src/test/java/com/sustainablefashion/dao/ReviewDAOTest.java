package com.sustainablefashion.dao;

import com.sustainablefashion.model.Review;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the database operations provided by ReviewDAO.
 */
public class ReviewDAOTest {

    private ReviewDAO reviewDAO;
    private Integer testReviewID;

    /**
     * Creates a ReviewDAO before each test.
     */
    @BeforeEach
    void setUp() {
        reviewDAO = new ReviewDAO();
        testReviewID = null;
    }

    /**
     * Deletes the temporary review after each test.
     */
    @AfterEach
    void tearDown() throws Exception {
        if (testReviewID != null) {
            Review review = reviewDAO.getReviewByID(testReviewID);

            if (review != null) {
                reviewDAO.deleteReview(testReviewID);
            }
        }
    }

    /**
     * Tests that all reviews can be retrieved.
     */
    @Test
    void getAllReviewsReturnsReviews() throws Exception {
        List<Review> reviews = reviewDAO.getAllReviews();

        assertNotNull(reviews);
        assertFalse(reviews.isEmpty());
    }

    /**
     * Tests retrieving a review by its ID.
     */
    @Test
    void getReviewByIDReturnsReview() throws Exception {
        Review review = reviewDAO.getReviewByID(1);

        assertNotNull(review);
        assertEquals(1, review.getReviewID());
        assertEquals(1, review.getListingID());
        assertEquals(1, review.getUserID());
        assertEquals(5, review.getRating());
    }

    /**
     * Tests that a nonexistent review returns null.
     */
    @Test
    void getReviewByIDReturnsNullWhenNotFound() throws Exception {
        Review review = reviewDAO.getReviewByID(9999999);

        assertNull(review);
    }

    /**
     * Tests retrieving reviews by listing ID.
     */
    @Test
    void getReviewsByListingIDReturnsReviews() throws Exception {
        List<Review> reviews =
                reviewDAO.getReviewsByListingID(1);

        assertNotNull(reviews);
        assertFalse(reviews.isEmpty());

        for (Review review : reviews) {
            assertEquals(1, review.getListingID());
        }
    }

    /**
     * Tests inserting a review.
     */
    @Test
    void addReviewAddsReview() throws Exception {
        Review review = new Review(
                0,
                1,
                1,
                4,
                "Temporary review for testing."
        );

        reviewDAO.addReview(review);
        testReviewID = review.getReviewID();

        assertTrue(testReviewID > 0);

        Review savedReview =
                reviewDAO.getReviewByID(testReviewID);

        assertNotNull(savedReview);
        assertEquals(1, savedReview.getListingID());
        assertEquals(1, savedReview.getUserID());
        assertEquals(4, savedReview.getRating());
    }

    /**
     * Tests updating a review.
     */
    @Test
    void updateReviewUpdatesReview() throws Exception {
        Review review = new Review(
                0,
                1,
                1,
                4,
                "Original review."
        );

        reviewDAO.addReview(review);
        testReviewID = review.getReviewID();

        review.setRating(5);
        review.setDescription("Updated review.");
        reviewDAO.updateReview(review);

        Review updatedReview =
                reviewDAO.getReviewByID(testReviewID);

        assertNotNull(updatedReview);
        assertEquals(5, updatedReview.getRating());
        assertEquals("Updated review.",
                updatedReview.getDescription());
    }

    /**
     * Tests deleting a review.
     */
    @Test
    void deleteReviewDeletesReview() throws Exception {
        Review review = new Review(
                0,
                1,
                1,
                3,
                "Review to delete."
        );

        reviewDAO.addReview(review);
        testReviewID = review.getReviewID();

        reviewDAO.deleteReview(testReviewID);

        assertNull(reviewDAO.getReviewByID(testReviewID));
    }
}
