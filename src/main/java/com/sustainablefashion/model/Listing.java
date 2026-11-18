package com.sustainablefashion.model;

import java.math.BigDecimal;

public class Listing {

    private int listingID;
    private int itemID;
    private int sellerID;
    private String listingType;
    private BigDecimal price;
    private String status;

    public Listing() {
    }

    public Listing(
            int listingID,
            int itemID,
            int sellerID,
            String listingType,
            BigDecimal price,
            String status
    ) {
        this.listingID = listingID;
        this.itemID = itemID;
        this.sellerID = sellerID;
        this.listingType = listingType;
        this.price = price;
        this.status = status;
    }

    public int getListingID() {
        return listingID;
    }

    public void setListingID(int listingID) {
        this.listingID = listingID;
    }

    public int getItemID() {
        return itemID;
    }

    public void setItemID(int itemID) {
        this.itemID = itemID;
    }

    public int getSellerID() {
        return sellerID;
    }

    public void setSellerID(int sellerID) {
        this.sellerID = sellerID;
    }

    public String getListingType() {
        return listingType;
    }

    public void setListingType(String listingType) {
        this.listingType = listingType;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Listing{" +
                "listingID=" + listingID +
                ", itemID=" + itemID +
                ", sellerID=" + sellerID +
                ", listingType='" + listingType + '\'' +
                ", price=" + price +
                ", status='" + status + '\'' +
                '}';
    }
}
