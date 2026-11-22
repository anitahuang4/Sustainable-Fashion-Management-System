package com.sustainablefashion.service;

import com.sustainablefashion.dao.ListingDAO;
import com.sustainablefashion.dao.RentalDAO;
import com.sustainablefashion.model.Listing;
import com.sustainablefashion.model.Rental;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

/**
 * Service layer for validating rentals and applying rental business rules.
 */
public class RentalService {

    private final RentalDAO rentalDAO;
    private final ListingDAO listingDAO;

    /**
     * Creates a RentalService with the required DAO objects.
     */
    public RentalService() {
        this.rentalDAO = new RentalDAO();
        this.listingDAO = new ListingDAO();
    }

    /**
     * Creates a new rental after validating the renter, listing, and dates.
     *
     * @param rental the rental to create
     * @throws IllegalArgumentException if the rental data is invalid
     * @throws IllegalStateException if the listing is unavailable
     * @throws SQLException if a database error occurs
     */
    public void createRental(Rental rental) throws SQLException {
        // Checks that a valid renter was provided.
        if (rental.getRenterID() <= 0) {
            throw new IllegalArgumentException(
                    "Renter ID is required."
            );
        }

        // Checks that a valid listing was provided.
        if (rental.getListingID() <= 0) {
            throw new IllegalArgumentException(
                    "Listing ID is required."
            );
        }

        // Both rental dates are required.
        if (rental.getStartDate() == null
                || rental.getDueDate() == null) {
            throw new IllegalArgumentException(
                    "Start date and due date are required."
            );
        }

        // Prevents a due date before the rental start date.
        if (rental.getDueDate().before(rental.getStartDate())) {
            throw new IllegalArgumentException(
                    "Due date cannot be before the start date."
            );
        }

        Listing listing = listingDAO.getListingByID(
                rental.getListingID()
        );

        // Checks that the listing exists.
        if (listing == null) {
            throw new IllegalArgumentException(
                    "The selected listing does not exist."
            );
        }

        // Only RENTAL listings can be rented.
        if (!"RENTAL".equals(listing.getListingType())) {
            throw new IllegalArgumentException(
                    "Only rental listings can be rented."
            );
        }

        // Prevents renting an unavailable listing.
        if (!"AVAILABLE".equals(listing.getStatus())) {
            throw new IllegalStateException(
                    "This listing is not available for rental."
            );
        }

        // Prevents overlapping active rentals.
        Rental activeRental =
                rentalDAO.getActiveRentalByListingID(
                        rental.getListingID()
                );

        if (activeRental != null) {
            throw new IllegalStateException(
                    "This listing already has an active rental."
            );
        }

        // New rentals begin as active with no late fee.
        rental.setRentalStatus("ACTIVE");
        rental.setLateFee(BigDecimal.ZERO);

        rentalDAO.addRental(rental);
    }

    /**
     * Retrieves a rental by its ID.
     *
     * @param rentalID the ID of the rental
     * @return the matching rental, or null if not found
     * @throws SQLException if a database error occurs
     */
    public Rental getRentalByID(int rentalID) throws SQLException {
        return rentalDAO.getRentalByID(rentalID);
    }

    /**
     * Retrieves every rental.
     *
     * @return a list of all rentals
     * @throws SQLException if a database error occurs
     */
    public List<Rental> getAllRentals() throws SQLException {
        return rentalDAO.getAllRentals();
    }

    /**
     * Retrieves all rentals belonging to a renter.
     *
     * @param renterID the ID of the renter
     * @return a list of the renter's rentals
     * @throws SQLException if a database error occurs
     */
    public List<Rental> getRentalsByRenterID(int renterID)
            throws SQLException {
        return rentalDAO.getRentalsByRenterID(renterID);
    }

    /**
     * Updates a rental after validating its dates, fee, and status.
     *
     * @param rental the rental containing updated information
     * @throws IllegalArgumentException if the rental information is invalid
     * @throws SQLException if a database error occurs
     */
    public void updateRental(Rental rental) throws SQLException {
        Rental existingRental =
                rentalDAO.getRentalByID(rental.getRentalID());

        // Checks that the rental exists before updating it.
        if (existingRental == null) {
            throw new IllegalArgumentException(
                    "This rental does not exist."
            );
        }

        // Both rental dates are required.
        if (rental.getStartDate() == null
                || rental.getDueDate() == null) {
            throw new IllegalArgumentException(
                    "Start date and due date are required."
            );
        }

        // Prevents an invalid rental date range.
        if (rental.getDueDate().before(rental.getStartDate())) {
            throw new IllegalArgumentException(
                    "Due date cannot be before the start date."
            );
        }

        // Late fees cannot be negative.
        if (rental.getLateFee() == null
                || rental.getLateFee().signum() < 0) {
            throw new IllegalArgumentException(
                    "Late fee cannot be negative."
            );
        }

        validateRentalStatus(rental.getRentalStatus());
        rentalDAO.updateRental(rental);
    }

    /**
     * Marks a rental as returned.
     *
     * @param rentalID the ID of the rental
     * @throws IllegalArgumentException if the rental does not exist
     * @throws SQLException if a database error occurs
     */
    public void markRentalReturned(int rentalID)
            throws SQLException {

        Rental rental = rentalDAO.getRentalByID(rentalID);

        if (rental == null) {
            throw new IllegalArgumentException(
                    "This rental does not exist."
            );
        }

        rental.setRentalStatus("RETURNED");
        rentalDAO.updateRental(rental);
    }

    /**
     * Marks a rental as overdue.
     *
     * @param rentalID the ID of the rental
     * @throws IllegalArgumentException if the rental does not exist
     * @throws SQLException if a database error occurs
     */
    public void markRentalOverdue(int rentalID)
            throws SQLException {

        Rental rental = rentalDAO.getRentalByID(rentalID);

        if (rental == null) {
            throw new IllegalArgumentException(
                    "This rental does not exist."
            );
        }

        rental.setRentalStatus("OVERDUE");
        rentalDAO.updateRental(rental);
    }

    /**
     * Deletes an existing rental.
     *
     * @param rentalID the ID of the rental to delete
     * @throws IllegalArgumentException if the rental does not exist
     * @throws SQLException if a database error occurs
     */
    public void deleteRental(int rentalID) throws SQLException {
        Rental rental = rentalDAO.getRentalByID(rentalID);

        if (rental == null) {
            throw new IllegalArgumentException(
                    "This rental does not exist."
            );
        }

        rentalDAO.deleteRental(rentalID);
    }

    /**
     * Ensures that a rental status is supported by the database.
     *
     * @param status the status to validate
     * @throws IllegalArgumentException if the status is invalid
     */
    private void validateRentalStatus(String status) {
        if (!"ACTIVE".equals(status)
                && !"RETURNED".equals(status)
                && !"OVERDUE".equals(status)) {
            throw new IllegalArgumentException(
                    "Invalid rental status."
            );
        }
    }
}
