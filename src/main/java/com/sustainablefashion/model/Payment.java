package com.sustainablefashion.model;

import java.math.BigDecimal;
import java.sql.Date;

/**
 * Represents a payment associated with an order.
 */
public class Payment {

    private int paymentID;
    private int orderID;
    private BigDecimal amount;
    private Date paymentDate;
    private String paymentStatus;

    /**
     * Creates an empty payment.
     */
    public Payment() {
    }

    /**
     * Creates a payment with the provided information.
     *
     * @param paymentID the payment ID
     * @param orderID the associated order ID
     * @param amount the payment amount
     * @param paymentDate the payment date
     * @param paymentStatus the payment status
     */
    public Payment(
            int paymentID,
            int orderID,
            BigDecimal amount,
            Date paymentDate,
            String paymentStatus
    ) {
        this.paymentID = paymentID;
        this.orderID = orderID;
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.paymentStatus = paymentStatus;
    }

    public int getPaymentID() {
        return paymentID;
    }

    public void setPaymentID(int paymentID) {
        this.paymentID = paymentID;
    }

    public int getOrderID() {
        return orderID;
    }

    public void setOrderID(int orderID) {
        this.orderID = orderID;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public Date getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(Date paymentDate) {
        this.paymentDate = paymentDate;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    @Override
    public String toString() {
        return "Payment{" +
                "paymentID=" + paymentID +
                ", orderID=" + orderID +
                ", amount=" + amount +
                ", paymentDate=" + paymentDate +
                ", paymentStatus='" + paymentStatus + '\'' +
                '}';
    }
}
