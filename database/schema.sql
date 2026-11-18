CREATE DATABASE IF NOT EXISTS sustainable_fashion;
USE sustainable_fashion;

CREATE TABLE Users (
    UserID INT AUTO_INCREMENT PRIMARY KEY,
    Name VARCHAR(100) NOT NULL,
    Email VARCHAR(150) NOT NULL UNIQUE,
    Role VARCHAR(20) NOT NULL,

    CONSTRAINT chk_user_role
        CHECK (Role IN ('CUSTOMER', 'SELLER', 'RENTER', 'ADMIN'))
);

CREATE TABLE Categories (
    CategoryID INT AUTO_INCREMENT PRIMARY KEY,
    CategoryName VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE ClothingItems (
    ItemID INT AUTO_INCREMENT PRIMARY KEY,
    CategoryID INT NOT NULL,
    Brand VARCHAR(100) NOT NULL,
    Size VARCHAR(20) NOT NULL,
    `Condition` VARCHAR(50) NOT NULL,

    CONSTRAINT fk_clothing_category
        FOREIGN KEY (CategoryID)
        REFERENCES Categories(CategoryID)
);

CREATE TABLE Listings (
    ListingID INT AUTO_INCREMENT PRIMARY KEY,
    ItemID INT NOT NULL,
    SellerID INT NOT NULL,
    ListingType VARCHAR(20) NOT NULL,
    Price DECIMAL(10, 2) NOT NULL,
    Status VARCHAR(20) NOT NULL,

    CONSTRAINT chk_listing_type
        CHECK (ListingType IN ('SALE', 'RENTAL')),

    CONSTRAINT chk_listing_price
        CHECK (Price >= 0),

    CONSTRAINT chk_listing_status
        CHECK (Status IN ('AVAILABLE', 'RENTED', 'SOLD', 'INACTIVE')),

    CONSTRAINT fk_listing_item
        FOREIGN KEY (ItemID)
        REFERENCES ClothingItems(ItemID),

    CONSTRAINT fk_listing_seller
        FOREIGN KEY (SellerID)
        REFERENCES Users(UserID)
);

CREATE TABLE Orders (
    OrderID INT AUTO_INCREMENT PRIMARY KEY,
    BuyerID INT NOT NULL,
    ListingID INT NOT NULL UNIQUE,
    OrderDate DATE NOT NULL,
    Status VARCHAR(20) NOT NULL,

    CONSTRAINT chk_order_status
        CHECK (Status IN ('PENDING', 'COMPLETED', 'CANCELLED')),

    CONSTRAINT fk_order_buyer
        FOREIGN KEY (BuyerID)
        REFERENCES Users(UserID),

    CONSTRAINT fk_order_listing
        FOREIGN KEY (ListingID)
        REFERENCES Listings(ListingID)
);

CREATE TABLE Rentals (
    RentalID INT AUTO_INCREMENT PRIMARY KEY,
    ListingID INT NOT NULL,
    RenterID INT NOT NULL,
    StartDate DATE NOT NULL,
    DueDate DATE NOT NULL,
    RentalStatus VARCHAR(20) NOT NULL,
    LateFee DECIMAL(10, 2) NOT NULL DEFAULT 0.00,

    CONSTRAINT chk_rental_dates
        CHECK (DueDate >= StartDate),

    CONSTRAINT chk_rental_status
        CHECK (RentalStatus IN ('ACTIVE', 'RETURNED', 'OVERDUE')),

    CONSTRAINT chk_late_fee
        CHECK (LateFee >= 0),

    CONSTRAINT fk_rental_listing
        FOREIGN KEY (ListingID)
        REFERENCES Listings(ListingID),

    CONSTRAINT fk_rental_renter
        FOREIGN KEY (RenterID)
        REFERENCES Users(UserID)
);

CREATE TABLE Returns (
    ReturnID INT AUTO_INCREMENT PRIMARY KEY,
    RentalID INT NOT NULL UNIQUE,
    ReturnDate DATE NOT NULL,
    ReturnCondition VARCHAR(50) NOT NULL,

    CONSTRAINT fk_return_rental
        FOREIGN KEY (RentalID)
        REFERENCES Rentals(RentalID)
);

CREATE TABLE Reviews (
    ReviewID INT AUTO_INCREMENT PRIMARY KEY,
    ListingID INT NOT NULL,
    UserID INT NOT NULL,
    Rating INT NOT NULL,
    Description VARCHAR(500) NOT NULL,

    CONSTRAINT chk_review_rating
        CHECK (Rating BETWEEN 1 AND 5),

    CONSTRAINT fk_review_listing
        FOREIGN KEY (ListingID)
        REFERENCES Listings(ListingID),

    CONSTRAINT fk_review_user
        FOREIGN KEY (UserID)
        REFERENCES Users(UserID)
);

CREATE TABLE Payments (
    PaymentID INT AUTO_INCREMENT PRIMARY KEY,
    OrderID INT NOT NULL UNIQUE,
    Amount DECIMAL(10, 2) NOT NULL,
    PaymentDate DATE NOT NULL,
    PaymentStatus VARCHAR(20) NOT NULL,

    CONSTRAINT chk_payment_amount
        CHECK (Amount >= 0),

    CONSTRAINT chk_payment_status
        CHECK (PaymentStatus IN ('PENDING', 'COMPLETED', 'FAILED', 'REFUNDED')),

    CONSTRAINT fk_payment_order
        FOREIGN KEY (OrderID)
        REFERENCES Orders(OrderID)
);