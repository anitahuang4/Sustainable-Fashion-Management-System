package com.sustainablefashion.dao;

import com.sustainablefashion.database.DatabaseConnection;
import com.sustainablefashion.model.Payment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data access object for Payments.
 *
 * This class executes SQL statements that create, read, update,
 * and delete payment records.
 */
public class PaymentDAO {

    /**
     * Adds a payment to the database and assigns its generated ID.
     *
     * @param payment the payment to add
     * @throws SQLException if a database error occurs
     */
    public void addPayment(Payment payment) throws SQLException {
        String sql = """
            INSERT INTO Payments
                (OrderID, Amount, PaymentDate, PaymentStatus)
            VALUES (?, ?, ?, ?)
        """;

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt =
                    conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)
        ) {
            pstmt.setInt(1, payment.getOrderID());
            pstmt.setBigDecimal(2, payment.getAmount());
            pstmt.setDate(3, payment.getPaymentDate());
            pstmt.setString(4, payment.getPaymentStatus());

            pstmt.executeUpdate();

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    payment.setPaymentID(generatedKeys.getInt(1));
                }
            }
        }
    }

    /**
     * Retrieves a payment by its ID.
     *
     * @param paymentID the payment ID
     * @return the matching payment, or null if it does not exist
     * @throws SQLException if a database error occurs
     */
    public Payment getPaymentByID(int paymentID) throws SQLException {
        String sql = """
            SELECT PaymentID, OrderID, Amount, PaymentDate, PaymentStatus
            FROM Payments
            WHERE PaymentID = ?
        """;

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setInt(1, paymentID);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }

        return null;
    }

    /**
     * Retrieves a payment by its order ID.
     *
     * @param orderID the order ID
     * @return the matching payment, or null if it does not exist
     * @throws SQLException if a database error occurs
     */
    public Payment getPaymentByOrderID(int orderID) throws SQLException {
        String sql = """
            SELECT PaymentID, OrderID, Amount, PaymentDate, PaymentStatus
            FROM Payments
            WHERE OrderID = ?
        """;

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setInt(1, orderID);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }

        return null;
    }

    /**
     * Retrieves all payments.
     *
     * @return all payments, or an empty list if none exist
     * @throws SQLException if a database error occurs
     */
    public List<Payment> getAllPayments() throws SQLException {
        String sql = """
            SELECT PaymentID, OrderID, Amount, PaymentDate, PaymentStatus
            FROM Payments
            ORDER BY PaymentID
        """;

        List<Payment> payments = new ArrayList<>();

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery()
        ) {
            while (rs.next()) {
                payments.add(mapRow(rs));
            }
        }

        return payments;
    }

    /**
     * Updates an existing payment.
     *
     * @param payment the payment containing updated information
     * @throws SQLException if a database error occurs
     */
    public void updatePayment(Payment payment) throws SQLException {
        String sql = """
            UPDATE Payments
            SET OrderID = ?, Amount = ?, PaymentDate = ?, PaymentStatus = ?
            WHERE PaymentID = ?
        """;

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setInt(1, payment.getOrderID());
            pstmt.setBigDecimal(2, payment.getAmount());
            pstmt.setDate(3, payment.getPaymentDate());
            pstmt.setString(4, payment.getPaymentStatus());
            pstmt.setInt(5, payment.getPaymentID());

            pstmt.executeUpdate();
        }
    }

    /**
     * Deletes a payment by ID.
     *
     * @param paymentID the payment ID to delete
     * @throws SQLException if a database error occurs
     */
    public void deletePayment(int paymentID) throws SQLException {
        String sql = """
            DELETE FROM Payments
            WHERE PaymentID = ?
        """;

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setInt(1, paymentID);
            pstmt.executeUpdate();
        }
    }

    /**
     * Converts a database row into a Payment object.
     *
     * @param rs the result set row
     * @return the mapped payment
     * @throws SQLException if a column cannot be read
     */
    private Payment mapRow(ResultSet rs) throws SQLException {
        return new Payment(
                rs.getInt("PaymentID"),
                rs.getInt("OrderID"),
                rs.getBigDecimal("Amount"),
                rs.getDate("PaymentDate"),
                rs.getString("PaymentStatus")
        );
    }
}
