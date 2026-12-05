package com.sustainablefashion.model;

/**
 * Represents a review submitted by a user for a listing.
 */
public class Review {

    private int reviewID;
    private int listingID;
    private int userID;
    private int rating;
    private String description;

    /**
     * Creates an empty review.
     */
    public Review() {
    }

    /**
     * Creates a review with the provided information.
     *
     * @param reviewID the review ID
     * @param listingID the reviewed listing ID
     * @param userID the user who wrote the review
     * @param rating the rating from 1 to 5
     * @param description the review description
     */
    public Review(
            int reviewID,
            int listingID,
            int userID,
            int rating,
            String description
    ) {
        this.reviewID = reviewID;
        this.listingID = listingID;
        this.userID = userID;
        this.rating = rating;
        this.description = description;
    }

    public int getReviewID() {
        return reviewID;
    }

    public void setReviewID(int reviewID) {
        this.reviewID = reviewID;
    }

    public int getListingID() {
        return listingID;
    }

    public void setListingID(int listingID) {
        this.listingID = listingID;
    }

    public int getUserID() {
        return userID;
    }

    public void setUserID(int userID) {
        this.userID = userID;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return "Review{" +
                "reviewID=" + reviewID +
                ", listingID=" + listingID +
                ", userID=" + userID +
                ", rating=" + rating +
                ", description='" + description + '\'' +
                '}';
    }
}
