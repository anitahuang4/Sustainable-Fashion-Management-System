package com.sustainablefashion.dao;

import com.sustainablefashion.database.DatabaseConnection;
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
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the CRUD operations provided by OrderDAO.
 */
public class OrderDAOTest {

    private OrderDAO orderDAO;
    private Integer testOrderID;
    private Integer testListingID;
    private Integer testItemID;

    /**
     * Creates a temporary clothing item and sale listing
     * before each test.
     */
    @BeforeEach
    void setUp() throws SQLException {
        orderDAO = new OrderDAO();
        createTemporaryListing();
    }

    /**
     * Deletes temporary test records after each test.
     */
    @AfterEach
    void tearDown() throws SQLException {
        if (testOrderID != null) {
            orderDAO.deleteOrder(testOrderID);
        }

        deleteTemporaryListing();
    }

    /**
     * Tests that a new order can be inserted and retrieved.
     */
    @Test
    void addOrderAddsOrder() throws SQLException {
        Order order = createTestOrder();

        orderDAO.addOrder(order);
        testOrderID = order.getOrderID();

        assertTrue(testOrderID > 0);

        Order savedOrder = orderDAO.getOrderByID(testOrderID);

        assertNotNull(savedOrder);
        assertEquals(order.getBuyerID(), savedOrder.getBuyerID());
        assertEquals(order.getListingID(), savedOrder.getListingID());
        assertEquals(order.getOrderDate(), savedOrder.getOrderDate());
        assertEquals(order.getStatus(), savedOrder.getStatus());
    }

    /**
     * Tests that an existing order can be retrieved by ID.
     */
    @Test
    void getOrderByIDReturnsOrder() throws SQLException {
        Order order = createTestOrder();

        orderDAO.addOrder(order);
        testOrderID = order.getOrderID();

        Order result = orderDAO.getOrderByID(testOrderID);

        assertNotNull(result);
        assertEquals(testOrderID, result.getOrderID());
    }

    /**
     * Tests that an invalid order ID returns null.
     */
    @Test
    void getOrderByIDReturnsNullWhenNotFound()
            throws SQLException {

        Order result = orderDAO.getOrderByID(9999999);

        assertNull(result);
    }

    /**
     * Tests that all orders can be retrieved.
     */
    @Test
    void getAllOrdersReturnsOrders() throws SQLException {
        List<Order> orders = orderDAO.getAllOrders();

        assertNotNull(orders);
        assertFalse(orders.isEmpty());
    }

    /**
     * Tests that orders can be retrieved by buyer ID.
     */
    @Test
    void getOrdersByBuyerIDReturnsOrders()
            throws SQLException {

        List<Order> orders = orderDAO.getOrdersByBuyerID(1);

        assertNotNull(orders);
        assertFalse(orders.isEmpty());

        for (Order order : orders) {
            assertEquals(1, order.getBuyerID());
        }
    }

    /**
     * Tests that an existing order can be updated.
     */
    @Test
    void updateOrderUpdatesOrder() throws SQLException {
        Order order = createTestOrder();

        orderDAO.addOrder(order);
        testOrderID = order.getOrderID();

        order.setStatus("COMPLETED");
        orderDAO.updateOrder(order);

        Order updatedOrder = orderDAO.getOrderByID(testOrderID);

        assertNotNull(updatedOrder);
        assertEquals("COMPLETED", updatedOrder.getStatus());
    }

    /**
     * Tests that an order can be deleted.
     */
    @Test
    void deleteOrderDeletesOrder() throws SQLException {
        Order order = createTestOrder();

        orderDAO.addOrder(order);
        testOrderID = order.getOrderID();

        orderDAO.deleteOrder(testOrderID);

        assertNull(orderDAO.getOrderByID(testOrderID));
        testOrderID = null;
    }

    /**
     * Creates an order using the temporary listing.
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
                VALUES (1, 'Order Test Brand', 'M', 'Good')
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
                    new BigDecimal("45.00")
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
