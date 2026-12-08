package com.sustainablefashion.dao;

import com.sustainablefashion.database.DatabaseConnection;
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
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the database operations provided by ReturnDAO.
 */
public class ReturnDAOTest {

    private ReturnDAO returnDAO;
    private ListingDAO listingDAO;
    private RentalDAO rentalDAO;

    private Integer testReturnID;
    private Integer testRentalID;
    private Integer testListingID;

    /**
     * Creates temporary listing and rental records needed for return tests.
     */
    @BeforeEach
    void setUp() throws Exception {
        returnDAO = new ReturnDAO();
        listingDAO = new ListingDAO();
        rentalDAO = new RentalDAO();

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
     * Tests that all returns can be retrieved.
     */
    @Test
    void getAllReturnsReturnsRecords() throws Exception {
        List<ReturnRecord> returns = returnDAO.getAllReturns();

        assertNotNull(returns);
        assertFalse(returns.isEmpty());
    }

    /**
     * Tests retrieving a return by its ID.
     */
    @Test
    void getReturnByIDReturnsReturn() throws Exception {
        ReturnRecord returnRecord = returnDAO.getReturnByID(1);

        assertNotNull(returnRecord);
        assertEquals(1, returnRecord.getReturnID());
        assertEquals(1, returnRecord.getRentalID());
        assertEquals(Date.valueOf("2026-02-05"),
                returnRecord.getReturnDate());
        assertEquals("Excellent", returnRecord.getReturnCondition());
    }

    /**
     * Tests retrieving a return by its rental ID.
     */
    @Test
    void getReturnByRentalIDReturnsReturn() throws Exception {
        ReturnRecord returnRecord =
                returnDAO.getReturnByRentalID(1);

        assertNotNull(returnRecord);
        assertEquals(1, returnRecord.getRentalID());
    }

    /**
     * Tests that a nonexistent return ID returns null.
     */
    @Test
    void getReturnByIDReturnsNullWhenNotFound() throws Exception {
        ReturnRecord returnRecord =
                returnDAO.getReturnByID(9999999);

        assertNull(returnRecord);
    }

    /**
     * Tests that a nonexistent rental ID returns null.
     */
    @Test
    void getReturnByRentalIDReturnsNullWhenNotFound()
            throws Exception {
        ReturnRecord returnRecord =
                returnDAO.getReturnByRentalID(9999999);

        assertNull(returnRecord);
    }

    /**
     * Tests inserting a return and assigning its generated ID.
     */
    @Test
    void addReturnAddsReturn() throws Exception {
        ReturnRecord returnRecord = new ReturnRecord(
                0,
                testRentalID,
                Date.valueOf("2026-12-05"),
                "Excellent"
        );

        returnDAO.addReturn(returnRecord);
        testReturnID = returnRecord.getReturnID();

        assertTrue(testReturnID > 0);

        ReturnRecord savedReturn =
                returnDAO.getReturnByID(testReturnID);

        assertNotNull(savedReturn);
        assertEquals(testRentalID, savedReturn.getRentalID());
        assertEquals(returnRecord.getReturnDate(),
                savedReturn.getReturnDate());
        assertEquals(returnRecord.getReturnCondition(),
                savedReturn.getReturnCondition());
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
