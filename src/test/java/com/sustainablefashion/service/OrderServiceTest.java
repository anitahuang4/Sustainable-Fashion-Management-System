package com.sustainablefashion.service;

import com.sustainablefashion.database.DatabaseConnection;
import com.sustainablefashion.dao.OrderDAO;
import com.sustainablefashion.model.Order;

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
 * Tests the validation and business logic in OrderService.
 */
public class OrderServiceTest {

    private OrderService orderService;
    private OrderDAO orderDAO;
    private Integer testOrderID;
    private Integer testListingID;
    private Integer testItemID;

    /**
     * Creates a temporary sale listing before each test.
     */
    @BeforeEach
    void setUp() throws SQLException {
        orderService = new OrderService();
        orderDAO = new OrderDAO();
        createTemporaryListing();
    }

    /**
     * Deletes temporary records after each test.
     */
    @AfterEach
    void tearDown() throws SQLException {
        if (testOrderID != null) {
            orderDAO.deleteOrder(testOrderID);
        }

        deleteTemporaryListing();
    }

    /**
     * Tests that a valid order can be created.
     */
    @Test
    void createOrderCreatesValidOrder()
            throws SQLException {

        Order order = createTestOrder();

        orderService.createOrder(order);
        testOrderID = order.getOrderID();

        assertTrue(testOrderID > 0);
        assertEquals("PENDING", order.getStatus());
    }

    /**
     * Tests that an invalid buyer ID is rejected.
     */
    @Test
    void createOrderRejectsInvalidBuyerID() {
        Order order = createTestOrder();
        order.setBuyerID(0);

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.createOrder(order)
        );
    }

    /**
     * Tests that a nonexistent listing is rejected.
     */
    @Test
    void createOrderRejectsNonexistentListing() {
        Order order = createTestOrder();
        order.setListingID(9999999);

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.createOrder(order)
        );
    }

    /**
     * Tests that an order can be marked as completed.
     */
    @Test
    void completeOrderUpdatesStatus()
            throws SQLException {

        Order order = createTestOrder();

        orderService.createOrder(order);
        testOrderID = order.getOrderID();

        orderService.completeOrder(testOrderID);

        Order completedOrder =
                orderService.getOrderByID(testOrderID);

        assertNotNull(completedOrder);
        assertEquals(
                "COMPLETED",
                completedOrder.getStatus()
        );
    }

    /**
     * Creates a temporary test order.
     */
    private Order createTestOrder() {
        return new Order(
                0,
                1,
                testListingID,
                Date.valueOf("2026-03-01"),
                "PENDING"
        );
    }

    /**
     * Creates a temporary clothing item and sale listing.
     */
    private void createTemporaryListing() throws SQLException {
        String itemSQL = """
                INSERT INTO ClothingItems
                    (CategoryID, Brand, Size, `Condition`)
                VALUES (1, 'Order Service Test Brand', 'M', 'Good')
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
                VALUES (?, 6, 'SALE', ?, 'AVAILABLE')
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
                    new BigDecimal("55.00")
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
