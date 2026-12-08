package com.sustainablefashion.service;

import com.sustainablefashion.database.DatabaseConnection;
import com.sustainablefashion.dao.ListingDAO;
import com.sustainablefashion.dao.RentalDAO;
import com.sustainablefashion.dao.ReturnDAO;
import com.sustainablefashion.model.Listing;
import com.sustainablefashion.model.Rental;
import com.sustainablefashion.model.ReturnRecord;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the business rules provided by ReturnService.
 */
public class ReturnServiceTest {

    private ReturnService returnService;
    private ReturnDAO returnDAO;
    private RentalDAO rentalDAO;
    private ListingDAO listingDAO;

    private Integer testReturnID;
    private Integer testRentalID;
    private Integer testListingID;

    /**
     * Creates temporary listing and rental records for return tests.
     */
    @BeforeEach
    void setUp() throws Exception {
        returnService = new ReturnService();
        returnDAO = new ReturnDAO();
        rentalDAO = new RentalDAO();
        listingDAO = new ListingDAO();

        Listing listing = new Listing(
                0,
                16,
                6,
                "RENTAL",
                new BigDecimal("25.00"),
                "AVAILABLE"
        );

        listingDAO.addListing(listing);
        testListingID = listing.getListingID();

        Rental rental = new Rental(
                0,
                testListingID,
                1,
                Date.valueOf("2026-12-01"),
                Date.valueOf("2026-12-05"),
                "ACTIVE",
                BigDecimal.ZERO
        );

        rentalDAO.addRental(rental);
        testRentalID = rental.getRentalID();
    }

    /**
     * Deletes the temporary return, rental, and listing records.
     */
    @AfterEach
    void tearDown() throws Exception {
        if (testReturnID != null) {
            deleteTemporaryReturn(testReturnID);
        }

        if (testRentalID != null) {
            Rental rental = rentalDAO.getRentalByID(testRentalID);

            if (rental != null) {
                rentalDAO.deleteRental(testRentalID);
            }
        }

        if (testListingID != null) {
            Listing listing = listingDAO.getListingByID(testListingID);

            if (listing != null) {
                listingDAO.deleteListing(testListingID);
            }
        }
    }

    /**
     * Tests that a missing rental ID is rejected.
     */
    @Test
    void processReturnRejectsMissingRentalID() {
        ReturnRecord returnRecord = new ReturnRecord(
                0,
                0,
                Date.valueOf("2026-12-05"),
                "Excellent"
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> returnService.processReturn(returnRecord)
        );
    }

    /**
     * Tests that a blank return condition is rejected.
     */
    @Test
    void processReturnRejectsBlankCondition() {
        ReturnRecord returnRecord = new ReturnRecord(
                0,
                testRentalID,
                Date.valueOf("2026-12-05"),
                "   "
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> returnService.processReturn(returnRecord)
        );
    }

    /**
     * Tests that a nonexistent rental is rejected.
     */
    @Test
    void processReturnRejectsNonexistentRental() {
        ReturnRecord returnRecord = new ReturnRecord(
                0,
                9999999,
                Date.valueOf("2026-12-05"),
                "Excellent"
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> returnService.processReturn(returnRecord)
        );
    }

    /**
     * Tests processing a valid return and updating the rental status.
     */
    @Test
    void processReturnAcceptsValidReturn() throws Exception {
        ReturnRecord returnRecord = new ReturnRecord(
                0,
                testRentalID,
                Date.valueOf("2026-12-05"),
                "Excellent"
        );

        returnService.processReturn(returnRecord);
        testReturnID = returnRecord.getReturnID();

        assertTrue(testReturnID > 0);

        Rental updatedRental = rentalDAO.getRentalByID(testRentalID);

        assertNotNull(updatedRental);
        assertEquals("RETURNED", updatedRental.getRentalStatus());
    }

    /**
     * Tests that the same rental cannot be returned twice.
     */
    @Test
    void processReturnRejectsDuplicateReturn() throws Exception {
        ReturnRecord firstReturn = new ReturnRecord(
                0,
                testRentalID,
                Date.valueOf("2026-12-05"),
                "Excellent"
        );

        returnService.processReturn(firstReturn);
        testReturnID = firstReturn.getReturnID();

        ReturnRecord secondReturn = new ReturnRecord(
                0,
                testRentalID,
                Date.valueOf("2026-12-05"),
                "Good"
        );

        assertThrows(
                IllegalStateException.class,
                () -> returnService.processReturn(secondReturn)
        );
    }

    /**
     * Deletes a temporary return because ReturnDAO currently has no delete method.
     *
     * @param returnID the temporary return ID
     * @throws Exception if the database delete fails
     */
    private void deleteTemporaryReturn(int returnID)
            throws Exception {
        String sql = "DELETE FROM Returns WHERE ReturnID = ?";

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {
            statement.setInt(1, returnID);
            statement.executeUpdate();
        }
    }
}
