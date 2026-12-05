package com.sustainablefashion.service;

import com.sustainablefashion.dao.ReviewDAO;
import com.sustainablefashion.model.Review;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the business rules provided by ReviewService.
 */
public class ReviewServiceTest {

    private ReviewService reviewService;
    private ReviewDAO reviewDAO;
    private Integer testReviewID;

    /**
     * Creates the service and DAO before each test.
     */
    @BeforeEach
    void setUp() {
        reviewService = new ReviewService();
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
     * Tests that ratings below 1 are rejected.
     */
    @Test
    void createReviewRejectsRatingBelowOne() {
        Review review = new Review(
                0,
                1,
                1,
                0,
                "Invalid rating."
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> reviewService.createReview(review)
        );
    }

    /**
     * Tests that ratings above 5 are rejected.
     */
    @Test
    void createReviewRejectsRatingAboveFive() {
        Review review = new Review(
                0,
                1,
                1,
                6,
                "Invalid rating."
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> reviewService.createReview(review)
        );
    }

    /**
     * Tests that blank descriptions are rejected.
     */
    @Test
    void createReviewRejectsBlankDescription() {
        Review review = new Review(
                0,
                1,
                1,
                5,
                "   "
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> reviewService.createReview(review)
        );
    }

    /**
     * Tests that nonexistent listings are rejected.
     */
    @Test
    void createReviewRejectsNonexistentListing() {
        Review review = new Review(
                0,
                9999999,
                1,
                5,
                "Invalid listing."
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> reviewService.createReview(review)
        );
    }

    /**
     * Tests that a valid review can be created.
     */
    @Test
    void createReviewAcceptsValidReview() throws Exception {
        Review review = new Review(
                0,
                1,
                1,
                5,
                "Valid temporary review."
        );

        reviewService.createReview(review);
        testReviewID = review.getReviewID();

        assertTrue(testReviewID > 0);
    }
}