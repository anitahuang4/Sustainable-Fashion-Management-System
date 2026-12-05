package com.sustainablefashion.service;

import com.sustainablefashion.dao.ListingDAO;
import com.sustainablefashion.dao.OrderDAO;
import com.sustainablefashion.dao.PaymentDAO;
import com.sustainablefashion.model.Listing;
import com.sustainablefashion.model.Order;
import com.sustainablefashion.model.Payment;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Date;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the business rules provided by PaymentService.
 */
public class PaymentServiceTest {

    private PaymentService paymentService;
    private PaymentDAO paymentDAO;
    private ListingDAO listingDAO;
    private OrderDAO orderDAO;

    private Integer testPaymentID;
    private Integer testOrderID;
    private Integer testListingID;

    /**
     * Creates temporary records needed for payment service tests.
     */
    @BeforeEach
    void setUp() throws Exception {
        paymentService = new PaymentService();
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
     * Tests that zero payment amounts are rejected.
     */
    @Test
    void createPaymentRejectsZeroAmount() {
        Payment payment = new Payment(
                0,
                testOrderID,
                BigDecimal.ZERO,
                Date.valueOf("2026-12-05"),
                "PENDING"
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.createPayment(payment)
        );
    }

    /**
     * Tests that negative payment amounts are rejected.
     */
    @Test
    void createPaymentRejectsNegativeAmount() {
        Payment payment = new Payment(
                0,
                testOrderID,
                new BigDecimal("-10.00"),
                Date.valueOf("2026-12-05"),
                "PENDING"
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.createPayment(payment)
        );
    }

    /**
     * Tests that invalid payment statuses are rejected.
     */
    @Test
    void createPaymentRejectsInvalidStatus() {
        Payment payment = new Payment(
                0,
                testOrderID,
                new BigDecimal("60.00"),
                Date.valueOf("2026-12-05"),
                "INVALID"
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.createPayment(payment)
        );
    }

    /**
     * Tests that nonexistent orders are rejected.
     */
    @Test
    void createPaymentRejectsNonexistentOrder() {
        Payment payment = new Payment(
                0,
                9999999,
                new BigDecimal("60.00"),
                Date.valueOf("2026-12-05"),
                "PENDING"
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.createPayment(payment)
        );
    }

    /**
     * Tests that a valid payment can be created.
     */
    @Test
    void createPaymentAcceptsValidPayment()
            throws Exception {
        Payment payment = new Payment(
                0,
                testOrderID,
                new BigDecimal("60.00"),
                Date.valueOf("2026-12-05"),
                "PENDING"
        );

        paymentService.createPayment(payment);
        testPaymentID = payment.getPaymentID();

        assertTrue(testPaymentID > 0);
    }

    /**
     * Tests that a payment cannot be created twice for one order.
     */
    @Test
    void createPaymentRejectsDuplicateOrderPayment()
            throws Exception {
        Payment firstPayment = new Payment(
                0,
                testOrderID,
                new BigDecimal("60.00"),
                Date.valueOf("2026-12-05"),
                "PENDING"
        );

        paymentService.createPayment(firstPayment);
        testPaymentID = firstPayment.getPaymentID();

        Payment secondPayment = new Payment(
                0,
                testOrderID,
                new BigDecimal("60.00"),
                Date.valueOf("2026-12-05"),
                "PENDING"
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.createPayment(secondPayment)
        );
    }
}
