package com.sustainablefashion.dao;

import com.sustainablefashion.database.DatabaseConnection;
import com.sustainablefashion.model.Rental;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the CRUD operations provided by RentalDAO.
 */
public class RentalDAOTest {

    private RentalDAO rentalDAO;
    private Integer testRentalID;
    private Integer testListingID;
    private Integer testItemID;

    /**
     * Creates a temporary rental listing before each test.
     */
    @BeforeEach
    void setUp() throws SQLException {
        rentalDAO = new RentalDAO();
        createTemporaryListing();
    }

    /**
     * Deletes temporary test records after each test.
     */
    @AfterEach
    void tearDown() throws SQLException {
        if (testRentalID != null) {
            rentalDAO.deleteRental(testRentalID);
        }

        deleteTemporaryListing();
    }

    /**
     * Tests that a new rental can be inserted and retrieved.
     */
    @Test
    void addRentalAddsRental() throws SQLException {
        Rental rental = createTestRental();

        rentalDAO.addRental(rental);
        testRentalID = rental.getRentalID();

        assertTrue(testRentalID > 0);

        Rental savedRental =
                rentalDAO.getRentalByID(testRentalID);

        assertNotNull(savedRental);
        assertEquals(rental.getListingID(),
                savedRental.getListingID());
        assertEquals(rental.getRenterID(),
                savedRental.getRenterID());
        assertEquals(rental.getRentalStatus(),
                savedRental.getRentalStatus());
    }

    /**
     * Tests that a rental can be retrieved by ID.
     */
    @Test
    void getRentalByIDReturnsRental() throws SQLException {
        Rental rental = createTestRental();

        rentalDAO.addRental(rental);
        testRentalID = rental.getRentalID();

        Rental result =
                rentalDAO.getRentalByID(testRentalID);

        assertNotNull(result);
        assertEquals(testRentalID, result.getRentalID());
    }

    /**
     * Tests that an invalid rental ID returns null.
     */
    @Test
    void getRentalByIDReturnsNullWhenNotFound()
            throws SQLException {

        Rental result =
                rentalDAO.getRentalByID(9999999);

        assertNull(result);
    }

    /**
     * Tests that all rentals can be retrieved.
     */
    @Test
    void getAllRentalsReturnsRentals() throws SQLException {
        List<Rental> rentals = rentalDAO.getAllRentals();

        assertNotNull(rentals);
        assertFalse(rentals.isEmpty());
    }

    /**
     * Tests that rentals can be retrieved by renter ID.
     */
    @Test
    void getRentalsByRenterIDReturnsRentals()
            throws SQLException {

        List<Rental> rentals =
                rentalDAO.getRentalsByRenterID(11);

        assertNotNull(rentals);
        assertFalse(rentals.isEmpty());

        for (Rental rental : rentals) {
            assertEquals(11, rental.getRenterID());
        }
    }

    /**
     * Tests that an active rental can be found by listing ID.
     */
    @Test
    void getActiveRentalByListingIDReturnsRental()
            throws SQLException {

        Rental rental = createTestRental();

        rentalDAO.addRental(rental);
        testRentalID = rental.getRentalID();

        Rental result =
                rentalDAO.getActiveRentalByListingID(
                        testListingID
                );

        assertNotNull(result);
        assertEquals(testRentalID, result.getRentalID());
    }

    /**
     * Tests that a rental can be updated.
     */
    @Test
    void updateRentalUpdatesRental() throws SQLException {
        Rental rental = createTestRental();

        rentalDAO.addRental(rental);
        testRentalID = rental.getRentalID();

        rental.setRentalStatus("OVERDUE");
        rental.setLateFee(new BigDecimal("10.00"));

        rentalDAO.updateRental(rental);

        Rental updatedRental =
                rentalDAO.getRentalByID(testRentalID);

        assertNotNull(updatedRental);
        assertEquals("OVERDUE",
                updatedRental.getRentalStatus());
        assertEquals(
                new BigDecimal("10.00"),
                updatedRental.getLateFee()
        );
    }

    /**
     * Tests that a rental can be deleted.
     */
    @Test
    void deleteRentalDeletesRental() throws SQLException {
        Rental rental = createTestRental();

        rentalDAO.addRental(rental);
        testRentalID = rental.getRentalID();

        rentalDAO.deleteRental(testRentalID);

        assertNull(rentalDAO.getRentalByID(testRentalID));
        testRentalID = null;
    }

    /**
     * Creates a temporary rental object.
     */
    private Rental createTestRental() {
        return new Rental(
                0,
                testListingID,
                11,
                Date.valueOf("2026-03-01"),
                Date.valueOf("2026-03-05"),
                "ACTIVE",
                BigDecimal.ZERO
        );
    }

    /**
     * Creates a temporary clothing item and rental listing.
     */
    private void createTemporaryListing() throws SQLException {
        String itemSQL = """
                INSERT INTO ClothingItems
                    (CategoryID, Brand, Size, `Condition`)
                VALUES (1, 'Rental Test Brand', 'M', 'Good')
                """;

        try (
                Connection connection =
                        DatabaseConnection.getConnection();
                PreparedStatement itemStatement =
                        connection.prepareStatement(
                                itemSQL,
                                Statement.RETURN_GENERATED_KEYS
                        )
        ) {
            itemStatement.executeUpdate();

            try (ResultSet keys =
                         itemStatement.getGeneratedKeys()) {
                keys.next();
                testItemID = keys.getInt(1);
            }
        }

        String listingSQL = """
                INSERT INTO Listings
                    (ItemID, SellerID, ListingType, Price, Status)
                VALUES (?, 6, 'RENTAL', ?, 'AVAILABLE')
                """;

        try (
                Connection connection =
                        DatabaseConnection.getConnection();
                PreparedStatement listingStatement =
                        connection.prepareStatement(
                                listingSQL,
                                Statement.RETURN_GENERATED_KEYS
                        )
        ) {
            listingStatement.setInt(1, testItemID);
            listingStatement.setBigDecimal(
                    2,
                    new BigDecimal("30.00")
            );
            listingStatement.executeUpdate();

            try (ResultSet keys =
                         listingStatement.getGeneratedKeys()) {
                keys.next();
                testListingID = keys.getInt(1);
            }
        }
    }

    /**
     * Deletes the temporary listing and clothing item.
     */
    private void deleteTemporaryListing() throws SQLException {
        if (testListingID != null) {
            String deleteListingSQL = """
                    DELETE FROM Listings
                    WHERE ListingID = ?
                    """;

            try (
                    Connection connection =
                            DatabaseConnection.getConnection();
                    PreparedStatement statement =
                            connection.prepareStatement(
                                    deleteListingSQL
                            )
            ) {
                statement.setInt(1, testListingID);
                statement.executeUpdate();
            }
        }

        if (testItemID != null) {
            String deleteItemSQL = """
                    DELETE FROM ClothingItems
                    WHERE ItemID = ?
                    """;

            try (
                    Connection connection =
                            DatabaseConnection.getConnection();
                    PreparedStatement statement =
                            connection.prepareStatement(
                                    deleteItemSQL
                            )
            ) {
                statement.setInt(1, testItemID);
                statement.executeUpdate();
            }
        }
    }
}
