package com.sustainablefashion.dao;

import com.sustainablefashion.model.Listing;
import com.sustainablefashion.model.Order;
import com.sustainablefashion.model.Payment;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the database operations provided by PaymentDAO.
 */
public class PaymentDAOTest {

    private PaymentDAO paymentDAO;
    private ListingDAO listingDAO;
    private OrderDAO orderDAO;

    private Integer testPaymentID;
    private Integer testOrderID;
    private Integer testListingID;

    /**
     * Creates temporary database records needed for payment tests.
     */
    @BeforeEach
    void setUp() throws Exception {
        paymentDAO = new PaymentDAO();
        listingDAO = new ListingDAO();
        orderDAO = new OrderDAO();

        Listing listing = new Listing(
                0,
                16,
                6,
                "SALE",
                new BigDecimal("60.00"),
                "AVAILABLE"
        );

        listingDAO.addListing(listing);
        testListingID = listing.getListingID();

        Order order = new Order(
                0,
                1,
                testListingID,
                Date.valueOf("2026-12-05"),
                "PENDING"
        );

        orderDAO.addOrder(order);
        testOrderID = order.getOrderID();
    }

    /**
     * Deletes temporary payment, order, and listing records.
     */
    @AfterEach
    void tearDown() throws Exception {
        if (testPaymentID != null) {
            Payment payment =
                    paymentDAO.getPaymentByID(testPaymentID);

            if (payment != null) {
                paymentDAO.deletePayment(testPaymentID);
            }
        }

        if (testOrderID != null) {
            orderDAO.deleteOrder(testOrderID);
        }

        if (testListingID != null) {
            listingDAO.deleteListing(testListingID);
        }
    }

    /**
     * Tests that all payments can be retrieved.
     */
    @Test
    void getAllPaymentsReturnsPayments() throws Exception {
        List<Payment> payments =
                paymentDAO.getAllPayments();

        assertNotNull(payments);
        assertFalse(payments.isEmpty());
    }

    /**
     * Tests retrieving a payment by ID.
     */
    @Test
    void getPaymentByIDReturnsPayment() throws Exception {
        Payment payment =
                paymentDAO.getPaymentByID(1);

        assertNotNull(payment);
        assertEquals(1, payment.getPaymentID());
        assertEquals(1, payment.getOrderID());
        assertEquals(
                new BigDecimal("80.00"),
                payment.getAmount()
        );
        assertEquals("COMPLETED",
                payment.getPaymentStatus());
    }

    /**
     * Tests retrieving a payment by order ID.
     */
    @Test
    void getPaymentByOrderIDReturnsPayment() throws Exception {
        Payment payment =
                paymentDAO.getPaymentByOrderID(1);

        assertNotNull(payment);
        assertEquals(1, payment.getOrderID());
    }

    /**
     * Tests that a nonexistent payment returns null.
     */
    @Test
    void getPaymentByIDReturnsNullWhenNotFound()
            throws Exception {
        Payment payment =
                paymentDAO.getPaymentByID(9999999);

        assertNull(payment);
    }

    /**
     * Tests inserting a payment.
     */
    @Test
    void addPaymentAddsPayment() throws Exception {
        Payment payment = new Payment(
                0,
                testOrderID,
                new BigDecimal("60.00"),
                Date.valueOf("2026-12-05"),
                "PENDING"
        );

        paymentDAO.addPayment(payment);
        testPaymentID = payment.getPaymentID();

        assertTrue(testPaymentID > 0);

        Payment savedPayment =
                paymentDAO.getPaymentByID(testPaymentID);

        assertNotNull(savedPayment);
        assertEquals(testOrderID,
                savedPayment.getOrderID());
        assertEquals(
                new BigDecimal("60.00"),
                savedPayment.getAmount()
        );
    }

    /**
     * Tests updating a payment.
     */
    @Test
    void updatePaymentUpdatesPayment() throws Exception {
        Payment payment = new Payment(
                0,
                testOrderID,
                new BigDecimal("60.00"),
                Date.valueOf("2026-12-05"),
                "PENDING"
        );

        paymentDAO.addPayment(payment);
        testPaymentID = payment.getPaymentID();

        payment.setAmount(new BigDecimal("65.00"));
        payment.setPaymentStatus("COMPLETED");
        paymentDAO.updatePayment(payment);

        Payment updatedPayment =
                paymentDAO.getPaymentByID(testPaymentID);

        assertNotNull(updatedPayment);
        assertEquals(
                new BigDecimal("65.00"),
                updatedPayment.getAmount()
        );
        assertEquals(
                "COMPLETED",
                updatedPayment.getPaymentStatus()
        );
    }

    /**
     * Tests deleting a payment.
     */
    @Test
    void deletePaymentDeletesPayment() throws Exception {
        Payment payment = new Payment(
                0,
                testOrderID,
                new BigDecimal("60.00"),
                Date.valueOf("2026-12-05"),
                "PENDING"
        );

        paymentDAO.addPayment(payment);
        testPaymentID = payment.getPaymentID();

        paymentDAO.deletePayment(testPaymentID);

        assertNull(
                paymentDAO.getPaymentByID(testPaymentID)
        );
    }
}
