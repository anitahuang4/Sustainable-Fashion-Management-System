package com.sustainablefashion.model;

import java.math.BigDecimal;
import java.sql.Date;

public class Rental {
    
    private int rentalID;
    private int listingID;
    private int renterID;
    private Date startDate;
    private Date dueDate;
    private String rentalStatus;
    private BigDecimal lateFee;

    public Rental() {
    }

    public Rental(
        int rentalID,
        int listingID,
        int renterID,
        Date startDate,
        Date dueDate,
        String rentalStatus,
        BigDecimal lateFee
    ) {
        this.rentalID = rentalID;
        this.listingID = listingID;
        this.renterID = renterID;
        this.startDate = startDate;
        this.dueDate = dueDate;
        this.rentalStatus = rentalStatus;
        this.lateFee = lateFee;
    }

    public int getRentalID() {
        return this.rentalID;
    }

    public void setRentalID(int rentalID) {
        this.rentalID = rentalID;
    }

    public int getListingID() {
        return this.listingID;
    }

    public void setListingID(int listingID) {
        this.listingID = listingID;
    }

    public int getRenterID() {
        return this.renterID;
    }

    public void setRenterID(int renterID) {
        this.renterID = renterID;
    }

    public Date getStartDate() {
        return this.startDate;
    }

    public void setStartDate(Date startDate) {
        this.startDate = startDate;
    }

    public Date getDueDate() {
        return this.dueDate;
    }

    public void setDueDate(Date dueDate) {
        this.dueDate = dueDate;
    }

    public String getRentalStatus() {
        return this.rentalStatus;
    }

    public void setRentalStatus(String rentalStatus) {
        this.rentalStatus = rentalStatus;
    }

    public BigDecimal getLateFee() {
        return this.lateFee;
    }

    public void setLateFee(BigDecimal lateFee) {
        this.lateFee = lateFee;
    }

    @Override 
    public String toString() {
        return "Rental{" +
                "rentalID=" + rentalID +
                ", listingID=" + listingID +
                ", renterID=" + renterID +
                ", startDate=" + startDate +
                ", dueDate=" + dueDate +
                ", rentalStatus=" + rentalStatus +
                ", lateFee=" + lateFee +
                "}";
    }
}
