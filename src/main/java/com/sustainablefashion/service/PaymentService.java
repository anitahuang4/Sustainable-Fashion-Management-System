package com.sustainablefashion.service;

import com.sustainablefashion.dao.OrderDAO;
import com.sustainablefashion.dao.PaymentDAO;
import com.sustainablefashion.model.Payment;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.SQLException;
import java.util.List;

/**
 * Service layer for payment-related business rules.
 */
public class PaymentService {

    private final PaymentDAO paymentDAO;
    private final OrderDAO orderDAO;

    /**
     * Creates a PaymentService with the required DAOs.
     */
    public PaymentService() {
        paymentDAO = new PaymentDAO();
        orderDAO = new OrderDAO();
    }

    /**
     * Creates a payment after validating the payment information.
     *
     * @param payment the payment to create
     * @throws IllegalArgumentException if the payment is invalid
     * @throws SQLException if a database error occurs
     */
    public void createPayment(Payment payment) throws SQLException {
        validatePayment(payment);

        if (orderDAO.getOrderByID(payment.getOrderID()) == null) {
            throw new IllegalArgumentException(
                    "The selected order does not exist."
            );
        }

        if (paymentDAO.getPaymentByOrderID(payment.getOrderID()) != null) {
            throw new IllegalArgumentException(
                    "This order already has a payment."
            );
        }

        paymentDAO.addPayment(payment);
    }

    /**
     * Retrieves a payment by ID.
     *
     * @param paymentID the payment ID
     * @return the matching payment, or null if not found
     * @throws SQLException if a database error occurs
     */
    public Payment getPaymentByID(int paymentID) throws SQLException {
        return paymentDAO.getPaymentByID(paymentID);
    }

    /**
     * Retrieves all payments.
     *
     * @return all payments
     * @throws SQLException if a database error occurs
     */
    public List<Payment> getAllPayments() throws SQLException {
        return paymentDAO.getAllPayments();
    }

    /**
     * Updates an existing payment.
     *
     * @param payment the payment containing updated information
     * @throws IllegalArgumentException if the payment is invalid
     * @throws SQLException if a database error occurs
     */
    public void updatePayment(Payment payment) throws SQLException {
        validatePayment(payment);

        if (paymentDAO.getPaymentByID(payment.getPaymentID()) == null) {
            throw new IllegalArgumentException(
                    "This payment does not exist."
            );
        }

        if (orderDAO.getOrderByID(payment.getOrderID()) == null) {
            throw new IllegalArgumentException(
                    "The selected order does not exist."
            );
        }

        Payment existingPayment =
                paymentDAO.getPaymentByOrderID(payment.getOrderID());

        if (existingPayment != null
                && existingPayment.getPaymentID()
                != payment.getPaymentID()) {
            throw new IllegalArgumentException(
                    "This order already has another payment."
            );
        }

        paymentDAO.updatePayment(payment);
    }

    /**
     * Deletes an existing payment.
     *
     * @param paymentID the payment ID to delete
     * @throws IllegalArgumentException if the payment does not exist
     * @throws SQLException if a database error occurs
     */
    public void deletePayment(int paymentID) throws SQLException {
        if (paymentDAO.getPaymentByID(paymentID) == null) {
            throw new IllegalArgumentException(
                    "This payment does not exist."
            );
        }

        paymentDAO.deletePayment(paymentID);
    }

    /**
     * Validates payment fields.
     *
     * @param payment the payment to validate
     */
    private void validatePayment(Payment payment) {
        if (payment == null) {
            throw new IllegalArgumentException("Payment is required.");
        }

        if (payment.getOrderID() <= 0) {
            throw new IllegalArgumentException(
                    "Order ID must be greater than zero."
            );
        }

        BigDecimal amount = payment.getAmount();

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Payment amount must be greater than zero."
            );
        }

        Date paymentDate = payment.getPaymentDate();

        if (paymentDate == null) {
            throw new IllegalArgumentException(
                    "Payment date is required."
            );
        }

        if (!isValidStatus(payment.getPaymentStatus())) {
            throw new IllegalArgumentException(
                    "Invalid payment status."
            );
        }
    }

    /**
     * Checks whether a payment status is allowed by the database schema.
     *
     * @param status the status to check
     * @return true if the status is valid
     */
    private boolean isValidStatus(String status) {
        return "PENDING".equals(status)
                || "COMPLETED".equals(status)
                || "FAILED".equals(status)
                || "REFUNDED".equals(status);
    }
}
