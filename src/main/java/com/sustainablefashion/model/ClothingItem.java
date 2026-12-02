package com.sustainablefashion.model;

public class ClothingItem {

    private int itemID;
    private int categoryID;
    private String brand;
    private String size;
    private String condition;

    public ClothingItem() {
    }

    public ClothingItem(
            int itemID,
            int categoryID,
            String brand,
            String size,
            String condition
    ) {
        this.itemID = itemID;
        this.categoryID = categoryID;
        this.brand = brand;
        this.size = size;
        this.condition = condition;
    }

    public int getItemID() {
        return itemID;
    }

    public void setItemID(int itemID) {
        this.itemID = itemID;
    }

    public int getCategoryID() {
        return categoryID;
    }

    public void setCategoryID(int categoryID) {
        this.categoryID = categoryID;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        this.size = size;
    }

    public String getCondition() {
        return condition;
    }

    public void setCondition(String condition) {
        this.condition = condition;
    }

    @Override
    public String toString() {
        return "ClothingItem{" +
                "itemID=" + itemID +
                ", categoryID=" + categoryID +
                ", brand='" + brand + '\'' +
                ", size='" + size + '\'' +
                ", condition='" + condition + '\'' +
                '}';
    }
}
