package com.sustainablefashion.controller;

import com.sustainablefashion.model.Rental;
import com.sustainablefashion.service.RentalService;

import javafx.beans.property.SimpleObjectProperty;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.sql.Date;

/**
 * JavaFX controller for displaying and managing rentals.
 */
public class RentalController {

    private final RentalService rentalService;
    private final TableView<Rental> rentalTable;

    private final TextField listingIDField;
    private final TextField renterIDField;
    private final TextField startDateField;
    private final TextField dueDateField;

    /**
     * Creates the rental controller.
     */
    public RentalController() {
        rentalService = new RentalService();
        rentalTable = new TableView<>();

        listingIDField = new TextField();
        renterIDField = new TextField();
        startDateField = new TextField();
        dueDateField = new TextField();

        configureTable();
    }

    /**
     * Creates the JavaFX rental screen.
     *
     * @return the rental screen
     */
    public Parent getView() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(15));

        Label title = new Label("Rentals");
        title.setStyle(
                "-fx-font-size: 22px; -fx-font-weight: bold;"
        );

        root.setTop(new VBox(10, title, createInputForm()));
        root.setCenter(rentalTable);
        root.setBottom(createButtonSection());

        BorderPane.setMargin(
                rentalTable,
                new Insets(15, 0, 15, 0)
        );

        loadRentals();

        return root;
    }

    /**
     * Configures the columns displayed in the rental table.
     */
    private void configureTable() {
        TableColumn<Rental, Integer> rentalIDColumn =
                new TableColumn<>("Rental ID");
        rentalIDColumn.setCellValueFactory(data ->
                new SimpleObjectProperty<>(
                        data.getValue().getRentalID()
                )
        );

        TableColumn<Rental, Integer> listingIDColumn =
                new TableColumn<>("Listing ID");
        listingIDColumn.setCellValueFactory(data ->
                new SimpleObjectProperty<>(
                        data.getValue().getListingID()
                )
        );

        TableColumn<Rental, Integer> renterIDColumn =
                new TableColumn<>("Renter ID");
        renterIDColumn.setCellValueFactory(data ->
                new SimpleObjectProperty<>(
                        data.getValue().getRenterID()
                )
        );

        TableColumn<Rental, Date> startDateColumn =
                new TableColumn<>("Start Date");
        startDateColumn.setCellValueFactory(data ->
                new SimpleObjectProperty<>(
                        data.getValue().getStartDate()
                )
        );

        TableColumn<Rental, Date> dueDateColumn =
                new TableColumn<>("Due Date");
        dueDateColumn.setCellValueFactory(data ->
                new SimpleObjectProperty<>(
                        data.getValue().getDueDate()
                )
        );

        TableColumn<Rental, String> statusColumn =
                new TableColumn<>("Status");
        statusColumn.setCellValueFactory(data ->
                new SimpleObjectProperty<>(
                        data.getValue().getRentalStatus()
                )
        );

        TableColumn<Rental, BigDecimal> lateFeeColumn =
                new TableColumn<>("Late Fee");
        lateFeeColumn.setCellValueFactory(data ->
                new SimpleObjectProperty<>(
                        data.getValue().getLateFee()
                )
        );

        rentalTable.getColumns().addAll(
                rentalIDColumn,
                listingIDColumn,
                renterIDColumn,
                startDateColumn,
                dueDateColumn,
                statusColumn,
                lateFeeColumn
        );

        rentalTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        rentalTable.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldRental, selectedRental) -> {
                    if (selectedRental != null) {
                        populateFields(selectedRental);
                    }
                });
    }

    /**
     * Creates the rental input form.
     *
     * @return the input form
     */
    private GridPane createInputForm() {
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);

        form.add(new Label("Listing ID:"), 0, 0);
        form.add(listingIDField, 1, 0);

        form.add(new Label("Renter ID:"), 2, 0);
        form.add(renterIDField, 3, 0);

        form.add(
                new Label("Start Date (YYYY-MM-DD):"),
                0,
                1
        );
        form.add(startDateField, 1, 1);

        form.add(
                new Label("Due Date (YYYY-MM-DD):"),
                2,
                1
        );
        form.add(dueDateField, 3, 1);

        return form;
    }

    /**
     * Creates the rental action buttons.
     *
     * @return the button section
     */
    private HBox createButtonSection() {
        Button addButton = new Button("Create Rental");
        Button overdueButton = new Button("Mark Overdue");
        Button refreshButton = new Button("Refresh");

        addButton.setOnAction(event -> createRental());
        overdueButton.setOnAction(event -> markOverdue());
        refreshButton.setOnAction(event -> loadRentals());

        return new HBox(
                10,
                addButton,
                overdueButton,
                refreshButton
        );
    }

    /**
     * Loads rentals from the database into the table.
     */
    private void loadRentals() {
        try {
            rentalTable.getItems().setAll(
                    rentalService.getAllRentals()
            );
        } catch (Exception exception) {
            showError(
                    "Could not load rentals",
                    exception.getMessage()
            );
        }
    }

    /**
     * Creates a new rental from the input fields.
     */
    private void createRental() {
        try {
            int listingID = Integer.parseInt(
                    listingIDField.getText().trim()
            );

            int renterID = Integer.parseInt(
                    renterIDField.getText().trim()
            );

            Date startDate = Date.valueOf(
                    startDateField.getText().trim()
            );

            Date dueDate = Date.valueOf(
                    dueDateField.getText().trim()
            );

            Rental rental = new Rental(
                    0,
                    listingID,
                    renterID,
                    startDate,
                    dueDate,
                    "ACTIVE",
                    BigDecimal.ZERO
            );

            rentalService.createRental(rental);

            showInformation("Rental created successfully.");
            clearFields();
            loadRentals();

        } catch (Exception exception) {
            showError(
                    "Could not create rental",
                    exception.getMessage()
            );
        }
    }

    /**
     * Marks the selected rental as overdue.
     */
    private void markOverdue() {
        Rental selectedRental =
                rentalTable.getSelectionModel().getSelectedItem();

        if (selectedRental == null) {
            showError(
                    "No rental selected",
                    "Select a rental first."
            );
            return;
        }

        try {
            rentalService.markRentalOverdue(
                    selectedRental.getRentalID()
            );

            showInformation("Rental marked as overdue.");
            loadRentals();

        } catch (Exception exception) {
            showError(
                    "Could not update rental",
                    exception.getMessage()
            );
        }
    }

    /**
     * Places the selected rental into the input fields.
     */
    private void populateFields(Rental rental) {
        listingIDField.setText(
                String.valueOf(rental.getListingID())
        );

        renterIDField.setText(
                String.valueOf(rental.getRenterID())
        );

        startDateField.setText(
                rental.getStartDate().toString()
        );

        dueDateField.setText(
                rental.getDueDate().toString()
        );
    }

    /**
     * Clears the rental input fields.
     */
    private void clearFields() {
        listingIDField.clear();
        renterIDField.clear();
        startDateField.clear();
        dueDateField.clear();

        rentalTable.getSelectionModel().clearSelection();
    }

    /**
     * Displays an information message.
     */
    private void showInformation(String message) {
        Alert alert = new Alert(
                Alert.AlertType.INFORMATION
        );

        alert.setTitle("Success");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Displays an error message.
     */
    private void showError(String title, String message) {
        Alert alert = new Alert(
                Alert.AlertType.ERROR
        );

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
