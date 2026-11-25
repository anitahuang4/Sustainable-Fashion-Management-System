package com.sustainablefashion.model;

import java.sql.Date;

/**
 * Represents a returned rental record.
 */
public class ReturnRecord {

    private int returnID;
    private int rentalID;
    private Date returnDate;
    private String returnCondition;

    public ReturnRecord() {
    }

    public ReturnRecord(
            int returnID,
            int rentalID,
            Date returnDate,
            String returnCondition
    ) {
        this.returnID = returnID;
        this.rentalID = rentalID;
        this.returnDate = returnDate;
        this.returnCondition = returnCondition;
    }

    public int getReturnID() {
        return returnID;
    }

    public void setReturnID(int returnID) {
        this.returnID = returnID;
    }

    public int getRentalID() {
        return rentalID;
    }

    public void setRentalID(int rentalID) {
        this.rentalID = rentalID;
    }

    public Date getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(Date returnDate) {
        this.returnDate = returnDate;
    }

    public String getReturnCondition() {
        return returnCondition;
    }

    public void setReturnCondition(String returnCondition) {
        this.returnCondition = returnCondition;
    }

    @Override
    public String toString() {
        return "ReturnRecord{" +
                "returnID=" + returnID +
                ", rentalID=" + rentalID +
                ", returnDate=" + returnDate +
                ", returnCondition='" + returnCondition + '\'' +
                '}';
    }
}
