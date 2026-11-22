package com.sustainablefashion.service;

import com.sustainablefashion.database.DatabaseConnection;
import com.sustainablefashion.dao.RentalDAO;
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

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the validation and business logic in RentalService.
 */
public class RentalServiceTest {

    private RentalService rentalService;
    private RentalDAO rentalDAO;
    private Integer testRentalID;
    private Integer testListingID;
    private Integer testItemID;

    /**
     * Creates a temporary rental listing before each test.
     */
    @BeforeEach
    void setUp() throws SQLException {
        rentalService = new RentalService();
        rentalDAO = new RentalDAO();
        createTemporaryListing();
    }

    /**
     * Deletes temporary records after each test.
     */
    @AfterEach
    void tearDown() throws SQLException {
        if (testRentalID != null) {
            rentalDAO.deleteRental(testRentalID);
        }

        deleteTemporaryListing();
    }

    /**
     * Tests that a valid rental can be created.
     */
    @Test
    void createRentalCreatesValidRental()
            throws SQLException {

        Rental rental = createTestRental();

        rentalService.createRental(rental);
        testRentalID = rental.getRentalID();

        assertTrue(testRentalID > 0);
        assertEquals("ACTIVE", rental.getRentalStatus());
        assertEquals(
                BigDecimal.ZERO,
                rental.getLateFee()
        );
    }

    /**
     * Tests that a due date before the start date is rejected.
     */
    @Test
    void createRentalRejectsInvalidDateRange() {
        Rental rental = createTestRental();

        rental.setStartDate(Date.valueOf("2026-03-10"));
        rental.setDueDate(Date.valueOf("2026-03-05"));

        assertThrows(
                IllegalArgumentException.class,
                () -> rentalService.createRental(rental)
        );
    }

    /**
     * Tests that an invalid renter ID is rejected.
     */
    @Test
    void createRentalRejectsInvalidRenterID() {
        Rental rental = createTestRental();
        rental.setRenterID(0);

        assertThrows(
                IllegalArgumentException.class,
                () -> rentalService.createRental(rental)
        );
    }

    /**
     * Tests that a rental can be marked as returned.
     */
    @Test
    void markRentalReturnedUpdatesStatus()
            throws SQLException {

        Rental rental = createTestRental();

        rentalService.createRental(rental);
        testRentalID = rental.getRentalID();

        rentalService.markRentalReturned(testRentalID);

        Rental returnedRental =
                rentalService.getRentalByID(testRentalID);

        assertNotNull(returnedRental);
        assertEquals(
                "RETURNED",
                returnedRental.getRentalStatus()
        );
    }

    /**
     * Creates a temporary test rental.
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
                VALUES (1, 'Rental Service Test Brand', 'M', 'Good')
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
                    new BigDecimal("35.00")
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
     * Deletes temporary test records.
     */
    private void deleteTemporaryListing() throws SQLException {
        if (testListingID != null) {
            String sql = """
                    DELETE FROM Listings
                    WHERE ListingID = ?
                    """;

            try (
                    Connection connection =
                            DatabaseConnection.getConnection();
                    PreparedStatement statement =
                            connection.prepareStatement(sql)
            ) {
                statement.setInt(1, testListingID);
                statement.executeUpdate();
            }
        }

        if (testItemID != null) {
            String sql = """
                    DELETE FROM ClothingItems
                    WHERE ItemID = ?
                    """;

            try (
                    Connection connection =
                            DatabaseConnection.getConnection();
                    PreparedStatement statement =
                            connection.prepareStatement(sql)
            ) {
                statement.setInt(1, testItemID);
                statement.executeUpdate();
            }
        }
    }
}
