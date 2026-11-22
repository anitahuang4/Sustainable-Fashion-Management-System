package com.sustainablefashion.service;

import com.sustainablefashion.dao.ListingDAO;
import com.sustainablefashion.dao.OrderDAO;
import com.sustainablefashion.model.Listing;
import com.sustainablefashion.model.Order;

import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Service layer for validating orders and applying order business rules.
 */
public class OrderService {

    private final OrderDAO orderDAO;
    private final ListingDAO listingDAO;

    /**
     * Creates an OrderService with the required DAO objects.
     */
    public OrderService() {
        this.orderDAO = new OrderDAO();
        this.listingDAO = new ListingDAO();
    }

    /**
     * Creates a new order after validating the buyer and listing.
     *
     * @param order the order to create
     * @throws IllegalArgumentException if the order data is invalid
     * @throws IllegalStateException if the listing is unavailable
     * @throws SQLException if a database error occurs
     */
    public void createOrder(Order order) throws SQLException {
        // Checks that a valid buyer was provided.
        if (order.getBuyerID() <= 0) {
            throw new IllegalArgumentException("Buyer ID is required.");
        }

        // Checks that a valid listing was provided.
        if (order.getListingID() <= 0) {
            throw new IllegalArgumentException("Listing ID is required.");
        }

        Listing listing = listingDAO.getListingByID(order.getListingID());

        // Checks that the listing exists.
        if (listing == null) {
            throw new IllegalArgumentException(
                    "The selected listing does not exist."
            );
        }

        // Only SALE listings can be purchased.
        if (!"SALE".equals(listing.getListingType())) {
            throw new IllegalArgumentException(
                    "Only sale listings can be purchased."
            );
        }

        // Prevents orders for unavailable listings.
        if (!"AVAILABLE".equals(listing.getStatus())) {
            throw new IllegalStateException(
                    "This listing is not available for purchase."
            );
        }

        // Uses today's date when no order date is provided.
        if (order.getOrderDate() == null) {
            order.setOrderDate(Date.valueOf(LocalDate.now()));
        }

        // New orders always begin in the PENDING state.
        order.setStatus("PENDING");
        orderDAO.addOrder(order);
    }

    /**
     * Retrieves an order by its ID.
     *
     * @param orderID the ID of the order
     * @return the matching order, or null if not found
     * @throws SQLException if a database error occurs
     */
    public Order getOrderByID(int orderID) throws SQLException {
        return orderDAO.getOrderByID(orderID);
    }

    /**
     * Retrieves every order.
     *
     * @return a list of all orders
     * @throws SQLException if a database error occurs
     */
    public List<Order> getAllOrders() throws SQLException {
        return orderDAO.getAllOrders();
    }

    /**
     * Retrieves all orders belonging to a buyer.
     *
     * @param buyerID the ID of the buyer
     * @return a list of the buyer's orders
     * @throws SQLException if a database error occurs
     */
    public List<Order> getOrdersByBuyerID(int buyerID)
            throws SQLException {
        return orderDAO.getOrdersByBuyerID(buyerID);
    }

    /**
     * Updates an existing order after validating its status.
     *
     * @param order the order containing updated information
     * @throws IllegalArgumentException if the order or status is invalid
     * @throws SQLException if a database error occurs
     */
    public void updateOrder(Order order) throws SQLException {
        Order existingOrder = orderDAO.getOrderByID(order.getOrderID());

        // Checks that the order exists before updating it.
        if (existingOrder == null) {
            throw new IllegalArgumentException(
                    "This order does not exist."
            );
        }

        validateStatus(order.getStatus());
        orderDAO.updateOrder(order);
    }

    /**
     * Marks an order as completed.
     *
     * @param orderID the ID of the order
     * @throws IllegalArgumentException if the order does not exist
     * @throws SQLException if a database error occurs
     */
    public void completeOrder(int orderID) throws SQLException {
        Order order = orderDAO.getOrderByID(orderID);

        if (order == null) {
            throw new IllegalArgumentException(
                    "This order does not exist."
            );
        }

        order.setStatus("COMPLETED");
        orderDAO.updateOrder(order);
    }

    /**
     * Cancels an order.
     *
     * @param orderID the ID of the order
     * @throws IllegalArgumentException if the order does not exist
     * @throws SQLException if a database error occurs
     */
    public void cancelOrder(int orderID) throws SQLException {
        Order order = orderDAO.getOrderByID(orderID);

        if (order == null) {
            throw new IllegalArgumentException(
                    "This order does not exist."
            );
        }

        order.setStatus("CANCELLED");
        orderDAO.updateOrder(order);
    }

    /**
     * Deletes an existing order.
     *
     * @param orderID the ID of the order to delete
     * @throws IllegalArgumentException if the order does not exist
     * @throws SQLException if a database error occurs
     */
    public void deleteOrder(int orderID) throws SQLException {
        Order order = orderDAO.getOrderByID(orderID);

        if (order == null) {
            throw new IllegalArgumentException(
                    "This order does not exist."
            );
        }

        orderDAO.deleteOrder(orderID);
    }

    /**
     * Ensures that an order status is supported by the database.
     *
     * @param status the status to validate
     * @throws IllegalArgumentException if the status is invalid
     */
    private void validateStatus(String status) {
        if (!"PENDING".equals(status)
                && !"COMPLETED".equals(status)
                && !"CANCELLED".equals(status)) {
            throw new IllegalArgumentException(
                    "Invalid order status."
            );
        }
    }
}