USE sustainable_fashion;

INSERT INTO Users (UserID, Name, Email, Role) VALUES
(1, 'User One', 'user1@example.com', 'CUSTOMER'),
(2, 'User Two', 'user2@example.com', 'CUSTOMER'),
(3, 'User Three', 'user3@example.com', 'CUSTOMER'),
(4, 'User Four', 'user4@example.com', 'CUSTOMER'),
(5, 'User Five', 'user5@example.com', 'CUSTOMER'),
(6, 'User Six', 'user6@example.com', 'SELLER'),
(7, 'User Seven', 'user7@example.com', 'SELLER'),
(8, 'User Eight', 'user8@example.com', 'SELLER'),
(9, 'User Nine', 'user9@example.com', 'SELLER'),
(10, 'User Ten', 'user10@example.com', 'SELLER'),
(11, 'User Eleven', 'user11@example.com', 'RENTER'),
(12, 'User Twelve', 'user12@example.com', 'RENTER'),
(13, 'User Thirteen', 'user13@example.com', 'RENTER'),
(14, 'User Fourteen', 'user14@example.com', 'ADMIN'),
(15, 'User Fifteen', 'user15@example.com', 'CUSTOMER');

INSERT INTO Categories (CategoryID, CategoryName) VALUES
(1, 'Dresses'),
(2, 'Jackets'),
(3, 'Shirts'),
(4, 'Pants'),
(5, 'Skirts'),
(6, 'Sweaters'),
(7, 'Coats'),
(8, 'Jeans'),
(9, 'Blouses'),
(10, 'Shorts'),
(11, 'Suits'),
(12, 'Activewear'),
(13, 'Formalwear'),
(14, 'Accessories'),
(15, 'Jumpsuits');

INSERT INTO ClothingItems (ItemID, CategoryID, Brand, Size, `Condition`) VALUES
(1, 1, 'Brand A', 'S', 'Excellent'),
(2, 2, 'Brand B', 'M', 'Good'),
(3, 3, 'Brand C', 'L', 'Excellent'),
(4, 4, 'Brand D', 'M', 'Fair'),
(5, 5, 'Brand E', 'S', 'Good'),
(6, 6, 'Brand F', 'L', 'Excellent'),
(7, 7, 'Brand G', 'M', 'Good'),
(8, 8, 'Brand H', 'S', 'Excellent'),
(9, 9, 'Brand I', 'M', 'Good'),
(10, 10, 'Brand J', 'L', 'Fair'),
(11, 11, 'Brand K', 'M', 'Excellent'),
(12, 12, 'Brand L', 'S', 'Good'),
(13, 13, 'Brand M', 'L', 'Excellent'),
(14, 14, 'Brand N', 'M', 'Good'),
(15, 15, 'Brand O', 'S', 'Excellent'),
(16, 1, 'Test Brand', 'M', 'Excellent');

-- Listings 1-15 are rental listings.
-- Listings 16-30 are resale listings.
INSERT INTO Listings
    (ListingID, ItemID, SellerID, ListingType, Price, Status)
VALUES
(1, 1, 6, 'RENTAL', 25.00, 'AVAILABLE'),
(2, 2, 7, 'RENTAL', 30.00, 'AVAILABLE'),
(3, 3, 8, 'RENTAL', 20.00, 'AVAILABLE'),
(4, 4, 9, 'RENTAL', 35.00, 'AVAILABLE'),
(5, 5, 10, 'RENTAL', 28.00, 'AVAILABLE'),
(6, 6, 6, 'RENTAL', 22.00, 'AVAILABLE'),
(7, 7, 7, 'RENTAL', 40.00, 'AVAILABLE'),
(8, 8, 8, 'RENTAL', 32.00, 'AVAILABLE'),
(9, 9, 9, 'RENTAL', 27.00, 'AVAILABLE'),
(10, 10, 10, 'RENTAL', 24.00, 'AVAILABLE'),
(11, 11, 6, 'RENTAL', 45.00, 'AVAILABLE'),
(12, 12, 7, 'RENTAL', 18.00, 'AVAILABLE'),
(13, 13, 8, 'RENTAL', 50.00, 'AVAILABLE'),
(14, 14, 9, 'RENTAL', 15.00, 'AVAILABLE'),
(15, 15, 10, 'RENTAL', 38.00, 'AVAILABLE'),

(16, 1, 6, 'SALE', 80.00, 'SOLD'),
(17, 2, 7, 'SALE', 120.00, 'SOLD'),
(18, 3, 8, 'SALE', 45.00, 'SOLD'),
(19, 4, 9, 'SALE', 60.00, 'SOLD'),
(20, 5, 10, 'SALE', 55.00, 'SOLD'),
(21, 6, 6, 'SALE', 70.00, 'SOLD'),
(22, 7, 7, 'SALE', 150.00, 'SOLD'),
(23, 8, 8, 'SALE', 65.00, 'SOLD'),
(24, 9, 9, 'SALE', 40.00, 'SOLD'),
(25, 10, 10, 'SALE', 35.00, 'SOLD'),
(26, 11, 6, 'SALE', 200.00, 'SOLD'),
(27, 12, 7, 'SALE', 30.00, 'SOLD'),
(28, 13, 8, 'SALE', 180.00, 'SOLD'),
(29, 14, 9, 'SALE', 25.00, 'SOLD'),
(30, 15, 10, 'SALE', 95.00, 'SOLD');

INSERT INTO Orders (OrderID, BuyerID, ListingID, OrderDate, Status) VALUES
(1, 1, 16, '2026-01-05', 'COMPLETED'),
(2, 2, 17, '2026-01-06', 'COMPLETED'),
(3, 3, 18, '2026-01-07', 'COMPLETED'),
(4, 4, 19, '2026-01-08', 'COMPLETED'),
(5, 5, 20, '2026-01-09', 'COMPLETED'),
(6, 1, 21, '2026-01-10', 'COMPLETED'),
(7, 2, 22, '2026-01-11', 'COMPLETED'),
(8, 3, 23, '2026-01-12', 'COMPLETED'),
(9, 4, 24, '2026-01-13', 'COMPLETED'),
(10, 5, 25, '2026-01-14', 'COMPLETED'),
(11, 1, 26, '2026-01-15', 'COMPLETED'),
(12, 2, 27, '2026-01-16', 'COMPLETED'),
(13, 3, 28, '2026-01-17', 'COMPLETED'),
(14, 4, 29, '2026-01-18', 'COMPLETED'),
(15, 5, 30, '2026-01-19', 'COMPLETED');

INSERT INTO Rentals
    (RentalID, ListingID, RenterID, StartDate, DueDate, RentalStatus, LateFee)
VALUES
(1, 1, 11, '2026-02-01', '2026-02-05', 'RETURNED', 0.00),
(2, 2, 12, '2026-02-02', '2026-02-06', 'RETURNED', 5.00),
(3, 3, 13, '2026-02-03', '2026-02-07', 'RETURNED', 0.00),
(4, 4, 1, '2026-02-04', '2026-02-08', 'RETURNED', 10.00),
(5, 5, 2, '2026-02-05', '2026-02-09', 'RETURNED', 0.00),
(6, 6, 3, '2026-02-06', '2026-02-10', 'RETURNED', 3.00),
(7, 7, 4, '2026-02-07', '2026-02-11', 'RETURNED', 0.00),
(8, 8, 5, '2026-02-08', '2026-02-12', 'RETURNED', 7.50),
(9, 9, 11, '2026-02-09', '2026-02-13', 'RETURNED', 0.00),
(10, 10, 12, '2026-02-10', '2026-02-14', 'RETURNED', 2.50),
(11, 11, 13, '2026-02-11', '2026-02-15', 'RETURNED', 0.00),
(12, 12, 1, '2026-02-12', '2026-02-16', 'RETURNED', 4.00),
(13, 13, 2, '2026-02-13', '2026-02-17', 'RETURNED', 0.00),
(14, 14, 3, '2026-02-14', '2026-02-18', 'RETURNED', 6.00),
(15, 15, 4, '2026-02-15', '2026-02-19', 'RETURNED', 0.00);

INSERT INTO Returns
    (ReturnID, RentalID, ReturnDate, ReturnCondition)
VALUES
(1, 1, '2026-02-05', 'Excellent'),
(2, 2, '2026-02-07', 'Good'),
(3, 3, '2026-02-07', 'Excellent'),
(4, 4, '2026-02-10', 'Good'),
(5, 5, '2026-02-09', 'Excellent'),
(6, 6, '2026-02-11', 'Good'),
(7, 7, '2026-02-11', 'Excellent'),
(8, 8, '2026-02-14', 'Fair'),
(9, 9, '2026-02-13', 'Excellent'),
(10, 10, '2026-02-15', 'Good'),
(11, 11, '2026-02-15', 'Excellent'),
(12, 12, '2026-02-17', 'Good'),
(13, 13, '2026-02-17', 'Excellent'),
(14, 14, '2026-02-20', 'Fair'),
(15, 15, '2026-02-19', 'Excellent');

INSERT INTO Reviews
    (ReviewID, ListingID, UserID, Rating, Description)
VALUES
(1, 1, 1, 5, 'The item was clean and matched the listing.'),
(2, 2, 2, 4, 'The item was in good condition.'),
(3, 3, 3, 5, 'The rental process was easy.'),
(4, 4, 4, 4, 'The clothing fit well.'),
(5, 5, 5, 5, 'The item looked like the photos.'),
(6, 6, 11, 4, 'The item was comfortable to wear.'),
(7, 7, 12, 5, 'The quality was excellent.'),
(8, 8, 13, 3, 'The item had minor signs of wear.'),
(9, 9, 1, 4, 'The seller provided accurate details.'),
(10, 10, 2, 5, 'The item was ready on time.'),
(11, 11, 3, 4, 'The return process was simple.'),
(12, 12, 4, 5, 'The clothing was clean and reusable.'),
(13, 13, 5, 5, 'The item was high quality.'),
(14, 14, 11, 4, 'The listing information was helpful.'),
(15, 15, 12, 5, 'I would rent from this seller again.');

INSERT INTO Payments
    (PaymentID, OrderID, Amount, PaymentDate, PaymentStatus)
VALUES
(1, 1, 80.00, '2026-01-05', 'COMPLETED'),
(2, 2, 120.00, '2026-01-06', 'COMPLETED'),
(3, 3, 45.00, '2026-01-07', 'COMPLETED'),
(4, 4, 60.00, '2026-01-08', 'COMPLETED'),
(5, 5, 55.00, '2026-01-09', 'COMPLETED'),
(6, 6, 70.00, '2026-01-10', 'COMPLETED'),
(7, 7, 150.00, '2026-01-11', 'COMPLETED'),
(8, 8, 65.00, '2026-01-12', 'COMPLETED'),
(9, 9, 40.00, '2026-01-13', 'COMPLETED'),
(10, 10, 35.00, '2026-01-14', 'COMPLETED'),
(11, 11, 200.00, '2026-01-15', 'COMPLETED'),
(12, 12, 30.00, '2026-01-16', 'COMPLETED'),
(13, 13, 180.00, '2026-01-17', 'COMPLETED'),
(14, 14, 25.00, '2026-01-18', 'COMPLETED'),
(15, 15, 95.00, '2026-01-19', 'COMPLETED');