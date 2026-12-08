package com.sustainablefashion.service;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;

import com.sustainablefashion.dao.ListingDAO;
import com.sustainablefashion.model.Listing;

public class ListingService {
    
    private final ListingDAO listingDAO;

    public ListingService() {
        this.listingDAO = new ListingDAO();
    }

    /**
     * Creates a new listing after validating the listing information
     * and ensuring the item does not already have an active listing.
     *
     * @param listing the listing to create
     * @throws IllegalArgumentException if the listing information is invalid
     * @throws SQLException if a database error occurs
     */
    public void createListing(Listing listing) throws SQLException {
        // Checks if price is positive
        if (listing.getPrice() == null || listing.getPrice().signum() <= 0) {
            throw new IllegalArgumentException("Listing price must be greater than zero.");
        }

        // Checks if listing type is SALE or RENTAL
        if (!"SALE".equals(listing.getListingType()) && !"RENTAL".equals(listing.getListingType())) { 
            throw new IllegalArgumentException("Invalid listing type.");
        }

        // Checks if item already has an active listing
        Listing existing = listingDAO.getActiveListingByItemID(listing.getItemID());
        if (existing != null) {
            throw new IllegalArgumentException("This item already has an active listing.");    
        }

        // Ensures a new listing starts as AVAILABLE
        listing.setStatus("AVAILABLE");
        listingDAO.addListing(listing);
    }

    /**
     * Retrieves a listing by its listing ID.
     *
     * @param listingID the ID of the listing to retrieve
     * @return the matching Listing object, or null if no listing is found
     * @throws SQLException if a database error occurs
     */
    public Listing getListingByID(int listingID) throws SQLException {
        return listingDAO.getListingByID(listingID);
    }

    /**
     * Retrieves all listings.
     *
     * @return a list of all Listing objects, or an empty list if no listings are found
     * @throws SQLException if a database error occurs
     */
    public List<Listing> getAllListings() throws SQLException {
        return listingDAO.getAllListings();
    }

    /**
     * Retrieves all listings associated with a specific seller.
     *
     * @param sellerID the ID of the seller whose listings are retrieved
     * @return a list of Listing objects associated with the seller, or an empty list if no listings are found
     * @throws SQLException if a database error occurs
     */
    public List<Listing> getListingsBySellerID(int sellerID) throws SQLException {
        return listingDAO.getListingsBySellerID(sellerID);
    }

    /**
     * Retrieves all listings with a specific status.
     *
     * @param status the status of the listings to retrieve
     * @return list of listings with the specified status
     * @throws SQLException if a database error occurs
     */
    public List<Listing> getListingsByStatus(String status) throws SQLException {
        return listingDAO.getListingsByStatus(status);
    }

    /**
     * Retrieves all available listings.
     *
     * @return list of available listings
     * @throws SQLException if a database error occurs
     */
    public List<Listing> getAvailableListings() throws SQLException {
        return listingDAO.getListingsByStatus("AVAILABLE");
    }

    /**
     * Updates an existing listing after validating the proposed changes.
     *
     * @param listing the listing containing the updated information
     * @throws IllegalArgumentException if the listing does not exist or the updated information is invalid
     * @throws IllegalStateException if the listing has already been sold
     * @throws SQLException if a database error occurs
     */
    public void updateListing(Listing listing) throws SQLException {
        Listing existing = listingDAO.getListingByID(listing.getListingID());

        // Checks if the listing exists
        if (existing == null) {
            throw new IllegalArgumentException("This listing does not exist.");
        }

        // Checks if the listing is sold
        if ("SOLD".equals(existing.getStatus())) {
            throw new IllegalStateException("This listing has already been sold.");
        }

        // Checks if new price is positive
        if (listing.getPrice() == null || listing.getPrice().signum() <= 0) {
            throw new IllegalArgumentException("Listing price must be greater than zero.");
        }

        listingDAO.updateListing(listing);
    }

    /**
     * Deletes an existing listing if it is eligible for deletion.
     *
     * @param listing the listing to delete
     * @throws IllegalArgumentException if the listing does not exist
     * @throws IllegalStateException if the listing has been sold, rented, or
     *                              referenced by another record
     * @throws SQLException if a database error occurs
     */
    public void deleteListing(Listing listing) throws SQLException {
        // Checks if the listing exists
        Listing existing = listingDAO.getListingByID(listing.getListingID());
        if (existing == null) {
            throw new IllegalArgumentException("This listing does not exist.");
        }

        // Checks if listing is SOLD or RENTED
        if ("SOLD".equals(existing.getStatus()) || "RENTED".equals(existing.getStatus())) {
            throw new IllegalStateException("This listing cannot be deleted as it has been rented or sold.");
        }

        try {
            listingDAO.deleteListing(listing.getListingID());
        } catch (SQLIntegrityConstraintViolationException exception) {
            throw new IllegalStateException(
                    "This listing cannot be deleted because it is associated "
                            + "with an existing order, rental, or review.",
                    exception
            );
        }
    }

}
