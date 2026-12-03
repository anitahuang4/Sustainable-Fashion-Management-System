package com.sustainablefashion.controller;

import com.sustainablefashion.model.Listing;
import com.sustainablefashion.service.ListingService;
import com.sustainablefashion.model.ClothingItem;
import com.sustainablefashion.service.ClothingItemService;
import com.sustainablefashion.model.Category;
import com.sustainablefashion.service.CategoryService;
import com.sustainablefashion.model.User;
import com.sustainablefashion.service.UserService;
import java.sql.SQLException;
import java.util.List;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.TilePane;

public class BrowseListingsController {

    private final ListingService listingService;
    private final ClothingItemService clothingItemService;
    private final CategoryService categoryService;
    private final UserService userService;

    private final TilePane listingsContainer;

    public BrowseListingsController() {
        listingService = new ListingService();
        clothingItemService = new ClothingItemService();
        categoryService = new CategoryService();
        userService = new UserService();

        listingsContainer = new TilePane();
        listingsContainer.setHgap(15);
        listingsContainer.setVgap(15);
        listingsContainer.setPrefColumns(3);
    }

    public Parent getView() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(15));

        Label title = new Label("Browse Listings");
        title.setStyle(
                "-fx-font-size: 22px; -fx-font-weight: bold;"
        );

        root.setTop(title);
        ScrollPane scrollPane = new ScrollPane(listingsContainer);
        scrollPane.setFitToWidth(true);

        root.setCenter(scrollPane);

        loadListings();

        return root;
    }

    private void loadListings() {
        try {
            List<Listing> listings =
                    listingService.getAvailableListings();

            listingsContainer.getChildren().clear();

            for (Listing listing : listings) {
                ClothingItem item = clothingItemService.getClothingItemByID(listing.getItemID());
                
                // Skips this listing if its clothing item cannot be found
                if (item == null) {
                    continue;
                }

                Category category = categoryService.getCategoryByID(item.getCategoryID());
                String categoryName;
                if (category != null) {
                    categoryName = category.getCategoryName();
                } else {
                    categoryName = "Unknown Category";
                }

                User seller = userService.getUserByID(listing.getSellerID());
                String sellerName;
                if (seller != null) {
                    sellerName = seller.getName();
                } else {
                    sellerName = "Unknown Seller";
                }

                VBox card = new VBox(8);
                card.setPadding(new Insets(15));
                card.setPrefWidth(250);
                card.setPrefHeight(180);

                card.setStyle("""
                    -fx-background-color: white;
                    -fx-border-color: #cccccc;
                    -fx-border-radius: 8;
                    -fx-background-radius: 8;
                """);
                

                Label brandLabel = new Label(item.getBrand());
                Label detailsLabel = new Label(categoryName + " • Size " + item.getSize());
                Label conditionLabel = new Label("Condition: " + item.getCondition());
                Label typeAndPriceLabel =
                        new Label(
                                listing.getListingType()
                                        + " • $"
                                        + listing.getPrice()
                        );
                Label sellerLabel = new Label("Seller: " + sellerName);

                brandLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
                typeAndPriceLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

                Button viewButton = new Button("View Listing");
                viewButton.setOnAction(event -> viewListing(listing));

                card.getChildren().addAll(
                        brandLabel,
                        detailsLabel,
                        conditionLabel,
                        typeAndPriceLabel,
                        sellerLabel,
                        viewButton
                );

                listingsContainer.getChildren().add(card);
            }
        } catch (SQLException exception) {
            // We'll improve error handling later
            exception.printStackTrace();
        }
    }

    private void viewListing(Listing listing) {
        System.out.println("View Listing ID: " + listing.getListingID());
    }
}
