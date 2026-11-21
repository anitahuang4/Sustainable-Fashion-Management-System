package com.sustainablefashion.model;

import java.math.BigDecimal;
import java.sql.Date;

public class Order {
    
    private int orderID;
    private int buyerID;
    private int listingID;
    private Date orderDate;
    private String status;

    public Order() {
    }

    public Order(
        int orderID,
        int buyerID,
        int listingID,
        Date orderDate,
        String status
    ) {
        this.orderID = orderID;
        this.buyerID = buyerID;
        this.listingID = listingID;
        this.orderDate = orderDate;
        this.status = status;
    }

    public int getOrderID() {
        return orderID;
    }

    public void setOrderID(int orderID) {
        this.orderID = orderID;
    }

    public int getBuyerID() {
        return buyerID;
    }

    public void setBuyerID(int buyerID) {
        this.buyerID = buyerID;
    }

    public int getListingID() {
        return listingID;
    }

    public void setListingID(int listingID) {
        this.listingID = listingID;
    }

    public Date getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(Date orderDate) {
        this.orderDate = orderDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Order{" +
                "orderID=" + orderID +
                ", buyerID=" + buyerID +
                ", listingID=" + listingID +
                ", orderDate=" + orderDate +
                ", status=" + status +
                "}";
    }
}
