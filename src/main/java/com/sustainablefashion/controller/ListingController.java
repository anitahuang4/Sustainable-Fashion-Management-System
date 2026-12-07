package com.sustainablefashion.controller;

import com.sustainablefashion.model.Listing;
import com.sustainablefashion.service.ListingService;
import com.sustainablefashion.model.Category;
import com.sustainablefashion.service.CategoryService;
import com.sustainablefashion.model.ClothingItem;
import com.sustainablefashion.service.ClothingItemService;
import com.sustainablefashion.model.User;
import com.sustainablefashion.session.UserSession;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.sql.SQLException;
import javafx.util.StringConverter;

public class ListingController {

    private final ListingService listingService;
    private final CategoryService categoryService;
    private final ClothingItemService clothingItemService;
    private final TableView<Listing> listingTable;

    private final TextField itemIDField;
    private final TextField sellerIDField;
    private final ComboBox<String> listingTypeBox;
    private final TextField priceField;
    private final ComboBox<String> statusBox;

    private final TextField brandField;
    private final ComboBox<Category> categoryBox;
    private final ComboBox<String> sizeBox;
    private final ComboBox<String> conditionBox;
    private final ComboBox<String> createListingTypeBox;
    private final TextField createPriceField;

    public ListingController() {
        listingService = new ListingService();
        categoryService = new CategoryService();
        clothingItemService = new ClothingItemService();
        listingTable = new TableView<>();

        itemIDField = new TextField();
        sellerIDField = new TextField();
        itemIDField.setEditable(false);
        sellerIDField.setEditable(false);
        listingTypeBox = new ComboBox<>();
        priceField = new TextField();
        statusBox = new ComboBox<>();

        statusBox.getItems().addAll(
                "AVAILABLE",
                "RENTED",
                "SOLD",
                "INACTIVE"
        );

        statusBox.setValue("AVAILABLE");

        brandField = new TextField();
        categoryBox = new ComboBox<>();
        categoryBox.setConverter(new StringConverter<Category>() {
            @Override
            public String toString(Category category) {
                if (category == null) {
                    return "";
                }

                return category.getCategoryName();
            }

            @Override
            public Category fromString(String string) {
                return null;
            }
        });

        sizeBox = new ComboBox<>();
        conditionBox = new ComboBox<>();
        createListingTypeBox = new ComboBox<>();
        createPriceField = new TextField();
        createListingTypeBox.getItems().addAll("SALE", "RENTAL");
        createListingTypeBox.setValue("SALE");
        sizeBox.getItems().addAll(
            "XS", "S", "M", "L", "XL"
        );

        conditionBox.getItems().addAll(
            "Excellent", "Good", "Fair"
        );

        configureTable();
    }

    public Parent getView() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(15));

        Label title = new Label("Sustainable Fashion Listings");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        VBox topSection = new VBox(
                15,
                title,
                createListingSection()
        );

        root.setTop(topSection);

        root.setCenter(listingTable);
        BorderPane.setMargin(listingTable, new Insets(15, 0, 15, 0));

        VBox editSection = createEditSection();
        BorderPane.setMargin(editSection, new Insets(10, 0, 0, 0));

        root.setBottom(editSection);

        loadCategories();
        loadListings();

        return root;
    }

    private void configureTable() {
        TableColumn<Listing, Integer> listingIDColumn =
                new TableColumn<>("Listing ID");
        listingIDColumn.setCellValueFactory(data ->
                new SimpleObjectProperty<>(data.getValue().getListingID()));

        TableColumn<Listing, Integer> itemIDColumn =
                new TableColumn<>("Item ID");
        itemIDColumn.setCellValueFactory(data ->
                new SimpleObjectProperty<>(data.getValue().getItemID()));

        TableColumn<Listing, Integer> sellerIDColumn =
                new TableColumn<>("Seller ID");
        sellerIDColumn.setCellValueFactory(data ->
                new SimpleObjectProperty<>(data.getValue().getSellerID()));

        TableColumn<Listing, String> typeColumn =
                new TableColumn<>("Listing Type");
        typeColumn.setCellValueFactory(data ->
                new SimpleObjectProperty<>(data.getValue().getListingType()));

        TableColumn<Listing, BigDecimal> priceColumn =
                new TableColumn<>("Price");
        priceColumn.setCellValueFactory(data ->
                new SimpleObjectProperty<>(data.getValue().getPrice()));

        TableColumn<Listing, String> statusColumn =
                new TableColumn<>("Status");
        statusColumn.setCellValueFactory(data ->
                new SimpleObjectProperty<>(data.getValue().getStatus()));

        listingTable.getColumns().addAll(
                listingIDColumn,
                itemIDColumn,
                sellerIDColumn,
                typeColumn,
                priceColumn,
                statusColumn
        );

        listingTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        listingTable.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldListing, selectedListing) -> {
                    if (selectedListing != null) {
                        populateFields(selectedListing);
                    }
                });
    }

    private GridPane createEditForm() {
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);

        listingTypeBox.getItems().addAll("SALE", "RENTAL");
        listingTypeBox.setValue("SALE");

        form.add(new Label("Item ID:"), 0, 0);
        form.add(itemIDField, 1, 0);

        form.add(new Label("Seller ID:"), 2, 0);
        form.add(sellerIDField, 3, 0);

        form.add(new Label("Listing Type:"), 0, 1);
        form.add(listingTypeBox, 1, 1);

        form.add(new Label("Price:"), 2, 1);
        form.add(priceField, 3, 1);

        form.add(new Label("Status:"), 0, 2);
        form.add(statusBox, 1, 2);

        return form;
    }

    private VBox createEditSection() {
        Label heading = new Label("Edit Selected Listing");

        return new VBox(
                10,
                heading,
                createEditForm(),
                createButtonSection()
        );
        
    }

    private VBox createListingSection() {
        Label heading = new Label("Create New Listing");
        heading.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        Button addButton = new Button("Add Listing");
        addButton.setOnAction(event -> addListing());

        return new VBox(
                10,
                heading,
                createListingForm(),
                addButton
        );
    }

    private GridPane createListingForm() {
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);

        form.add(new Label("Brand:"), 0, 0);
        form.add(brandField, 1, 0);

        form.add(new Label("Category:"), 2, 0);
        form.add(categoryBox, 3, 0);

        form.add(new Label("Size:"), 0, 1);
        form.add(sizeBox, 1, 1);

        form.add(new Label("Condition:"), 2, 1);
        form.add(conditionBox, 3, 1);

        form.add(new Label("Listing Type:"), 0, 2);
        form.add(createListingTypeBox, 1, 2);

        form.add(new Label("Price:"), 2, 2);
        form.add(createPriceField, 3, 2);

        return form;
    }

    private HBox createButtonSection() {
        Button updateButton = new Button("Update Listing");
        Button deleteButton = new Button("Delete Listing");
        Button refreshButton = new Button("Refresh");
        Button clearButton = new Button("Clear");

        updateButton.setOnAction(event -> updateListing());
        deleteButton.setOnAction(event -> deleteListing());
        refreshButton.setOnAction(event -> loadListings());
        clearButton.setOnAction(event -> clearFields());

        HBox buttons = new HBox(
                10,
                updateButton,
                deleteButton,
                refreshButton,
                clearButton
        );

        return buttons;
    }

    private void loadListings() {
        try {
            listingTable.setItems(
                    FXCollections.observableArrayList(
                            listingService.getAllListings()
                    )
            );
        } catch (SQLException exception) {
            showError("Could not load listings", exception.getMessage());
        }
    }

    private void addListing() {
        try {
            Category category = categoryBox.getValue();

            if (category == null) {
                throw new IllegalArgumentException(
                        "Select a category."
                );
            }
            String brand = brandField.getText().trim();
            String size = sizeBox.getValue();
            String condition = conditionBox.getValue();

            ClothingItem item = new ClothingItem(
                0,
                category.getCategoryID(),
                brand,
                size,
                condition
            );
            clothingItemService.createClothingItem(item);
            item.getItemID();

            User currentUser = UserSession.getCurrentUser();

            if (currentUser == null) {
                throw new IllegalStateException(
                        "You must be logged in to create a listing."
                );
            }
            int sellerID = currentUser.getUserID();

            String listingType = createListingTypeBox.getValue();

            BigDecimal price = new BigDecimal(createPriceField.getText().trim());

            Listing listing = new Listing(
                    0,
                    item.getItemID(),
                    sellerID,
                    listingType,
                    price,
                    "AVAILABLE"
            );
            listingService.createListing(listing);

            showInformation("Listing added successfully.");
            clearCreateFields();
            loadListings();

        } catch (NumberFormatException exception) {
            showError("Invalid input",
                    "Price must be valid number.");
        } catch (IllegalArgumentException | SQLException exception) {
            showError("Could not add listing", exception.getMessage());
        }
    }

    private void updateListing() {
        Listing selectedListing =
                listingTable.getSelectionModel().getSelectedItem();

        if (selectedListing == null) {
            showError("No listing selected",
                    "Select a listing before updating it.");
            return;
        }

        try {
            Listing updatedListing =
                    readListingFromFields(selectedListing.getListingID());

            listingService.updateListing(updatedListing);

            showInformation("Listing updated successfully.");
            clearFields();
            loadListings();

        } catch (NumberFormatException exception) {
            showError("Invalid input",
                    "Item ID, Seller ID, and Price must be valid values.");
        } catch (IllegalArgumentException
                 | IllegalStateException
                 | SQLException exception) {
            showError("Could not update listing", exception.getMessage());
        }
    }

    private void deleteListing() {
        Listing selectedListing =
                listingTable.getSelectionModel().getSelectedItem();

        if (selectedListing == null) {
            showError("No listing selected",
                    "Select a listing before deleting it.");
            return;
        }

        try {
            listingService.deleteListing(selectedListing);

            showInformation("Listing deleted successfully.");
            clearFields();
            loadListings();

        } catch (IllegalArgumentException
                 | IllegalStateException
                 | SQLException exception) {
            showError("Could not delete listing", exception.getMessage());
        }
    }

    private Listing readListingFromFields(int listingID) {
        int itemID = Integer.parseInt(itemIDField.getText().trim());
        int sellerID = Integer.parseInt(sellerIDField.getText().trim());

        String listingType = listingTypeBox.getValue();

        if (listingType == null) {
            throw new IllegalArgumentException(
                    "Select a listing type."
            );
        }

        BigDecimal price =
                new BigDecimal(priceField.getText().trim());

        String status = statusBox.getValue();

        if (status == null) {
            throw new IllegalArgumentException(
                    "Select a listing status."
            );
        }

        return new Listing(
                listingID,
                itemID,
                sellerID,
                listingType,
                price,
                status
        );
    }

    private void loadCategories() {
        try {
            categoryBox.setItems(
                    FXCollections.observableArrayList(
                            categoryService.getAllCategories()
                    )
            );
        } catch (SQLException exception) {
            showError(
                    "Could not load categories",
                    exception.getMessage()
            );
        }
    }

    private void populateFields(Listing listing) {
        itemIDField.setText(String.valueOf(listing.getItemID()));
        sellerIDField.setText(String.valueOf(listing.getSellerID()));
        listingTypeBox.setValue(listing.getListingType());
        priceField.setText(listing.getPrice().toString());
        statusBox.setValue(listing.getStatus());
    }

    private void clearFields() {
        listingTable.getSelectionModel().clearSelection();
        itemIDField.clear();
        sellerIDField.clear();
        listingTypeBox.setValue("SALE");
        priceField.clear();
        statusBox.setValue("AVAILABLE");
    }

    private void clearCreateFields() {
        brandField.clear();
        categoryBox.setValue(null);
        sizeBox.setValue(null);
        conditionBox.setValue(null);
        createListingTypeBox.setValue("SALE");
        createPriceField.clear();
    }

    private void showInformation(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Success");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
