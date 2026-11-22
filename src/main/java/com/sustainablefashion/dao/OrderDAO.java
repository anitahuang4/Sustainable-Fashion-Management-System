package com.sustainablefashion.dao;

import com.sustainablefashion.database.DatabaseConnection;
import com.sustainablefashion.model.Order;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for performing SQL operations on the Orders table.
 */
public class OrderDAO {

    /**
     * Inserts a new order into the database.
     *
     * @param order the order to insert
     * @throws SQLException if a database error occurs
     */
    public void addOrder(Order order) throws SQLException {
        String sql = """
                INSERT INTO Orders
                    (BuyerID, ListingID, OrderDate, Status)
                VALUES (?, ?, ?, ?)
                """;

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(
                        sql,
                        Statement.RETURN_GENERATED_KEYS
                )
        ) {
            // Sets the values for the INSERT statement.
            statement.setInt(1, order.getBuyerID());
            statement.setInt(2, order.getListingID());
            statement.setDate(3, order.getOrderDate());
            statement.setString(4, order.getStatus());

            statement.executeUpdate();

            // Stores the automatically generated OrderID.
            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    order.setOrderID(generatedKeys.getInt(1));
                }
            }
        }
    }

    /**
     * Retrieves an order using its primary key.
     *
     * @param orderID the ID of the order
     * @return the matching order, or null if it does not exist
     * @throws SQLException if a database error occurs
     */
    public Order getOrderByID(int orderID) throws SQLException {
        String sql = """
                SELECT OrderID, BuyerID, ListingID, OrderDate, Status
                FROM Orders
                WHERE OrderID = ?
                """;

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setInt(1, orderID);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapRow(resultSet);
                }
            }
        }

        return null;
    }

    /**
     * Retrieves all orders from the database.
     *
     * @return a list of all orders
     * @throws SQLException if a database error occurs
     */
    public List<Order> getAllOrders() throws SQLException {
        String sql = """
                SELECT OrderID, BuyerID, ListingID, OrderDate, Status
                FROM Orders
                ORDER BY OrderID
                """;

        List<Order> orders = new ArrayList<>();

        try (
                Connection connection = DatabaseConnection.getConnection();
                Statement statement = connection.createStatement();
                ResultSet resultSet = statement.executeQuery(sql)
        ) {
            // Converts every database row into an Order object.
            while (resultSet.next()) {
                orders.add(mapRow(resultSet));
            }
        }

        return orders;
    }

    /**
     * Retrieves all orders placed by a specific buyer.
     *
     * @param buyerID the ID of the buyer
     * @return a list of the buyer's orders
     * @throws SQLException if a database error occurs
     */
    public List<Order> getOrdersByBuyerID(int buyerID)
            throws SQLException {

        String sql = """
                SELECT OrderID, BuyerID, ListingID, OrderDate, Status
                FROM Orders
                WHERE BuyerID = ?
                ORDER BY OrderID
                """;

        List<Order> orders = new ArrayList<>();

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setInt(1, buyerID);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    orders.add(mapRow(resultSet));
                }
            }
        }

        return orders;
    }

    /**
     * Updates an existing order.
     *
     * @param order the order containing updated information
     * @throws SQLException if a database error occurs
     */
    public void updateOrder(Order order) throws SQLException {
        String sql = """
                UPDATE Orders
                SET BuyerID = ?, ListingID = ?, OrderDate = ?, Status = ?
                WHERE OrderID = ?
                """;

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            // Sets the updated values.
            statement.setInt(1, order.getBuyerID());
            statement.setInt(2, order.getListingID());
            statement.setDate(3, order.getOrderDate());
            statement.setString(4, order.getStatus());
            statement.setInt(5, order.getOrderID());

            statement.executeUpdate();
        }
    }

    /**
     * Deletes an order using its primary key.
     *
     * @param orderID the ID of the order to delete
     * @throws SQLException if a database error occurs
     */
    public void deleteOrder(int orderID) throws SQLException {
        String sql = """
                DELETE FROM Orders
                WHERE OrderID = ?
                """;

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setInt(1, orderID);
            statement.executeUpdate();
        }
    }

    /**
     * Converts a database row into an Order object.
     *
     * @param resultSet the result set containing an order row
     * @return an Order object
     * @throws SQLException if a column cannot be read
     */
    private Order mapRow(ResultSet resultSet) throws SQLException {
        return new Order(
                resultSet.getInt("OrderID"),
                resultSet.getInt("BuyerID"),
                resultSet.getInt("ListingID"),
                resultSet.getDate("OrderDate"),
                resultSet.getString("Status")
        );
    }
}
