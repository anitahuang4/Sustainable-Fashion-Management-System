package com.sustainablefashion.controller;

import com.sustainablefashion.model.Listing;
import com.sustainablefashion.service.ListingService;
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

public class ListingController {

    private final ListingService listingService;
    private final TableView<Listing> listingTable;

    private final TextField itemIDField;
    private final TextField sellerIDField;
    private final ComboBox<String> listingTypeBox;
    private final TextField priceField;
    private final TextField statusField;

    public ListingController() {
        listingService = new ListingService();
        listingTable = new TableView<>();

        itemIDField = new TextField();
        sellerIDField = new TextField();
        listingTypeBox = new ComboBox<>();
        priceField = new TextField();
        statusField = new TextField("AVAILABLE");

        configureTable();
    }

    public Parent getView() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(15));

        Label title = new Label("Sustainable Fashion Listings");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        VBox topSection = new VBox(10, title, createInputForm());
        root.setTop(topSection);

        root.setCenter(listingTable);
        BorderPane.setMargin(listingTable, new Insets(15, 0, 15, 0));

        root.setBottom(createButtonSection());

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

    private GridPane createInputForm() {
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
        form.add(statusField, 1, 2);

        return form;
    }

    private HBox createButtonSection() {
        Button addButton = new Button("Add Listing");
        Button updateButton = new Button("Update Listing");
        Button deleteButton = new Button("Delete Listing");
        Button refreshButton = new Button("Refresh");
        Button clearButton = new Button("Clear");

        addButton.setOnAction(event -> addListing());
        updateButton.setOnAction(event -> updateListing());
        deleteButton.setOnAction(event -> deleteListing());
        refreshButton.setOnAction(event -> loadListings());
        clearButton.setOnAction(event -> clearFields());

        HBox buttons = new HBox(
                10,
                addButton,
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
            Listing listing = readListingFromFields(0);

            listingService.createListing(listing);

            showInformation("Listing added successfully.");
            clearFields();
            loadListings();

        } catch (NumberFormatException exception) {
            showError("Invalid input",
                    "Item ID, Seller ID, and Price must be valid values.");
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

        String status = statusField.getText().trim();

        if (status.isEmpty()) {
            status = "AVAILABLE";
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

    private void populateFields(Listing listing) {
        itemIDField.setText(String.valueOf(listing.getItemID()));
        sellerIDField.setText(String.valueOf(listing.getSellerID()));
        listingTypeBox.setValue(listing.getListingType());
        priceField.setText(listing.getPrice().toString());
        statusField.setText(listing.getStatus());
    }

    private void clearFields() {
        listingTable.getSelectionModel().clearSelection();
        itemIDField.clear();
        sellerIDField.clear();
        listingTypeBox.setValue("SALE");
        priceField.clear();
        statusField.setText("AVAILABLE");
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
