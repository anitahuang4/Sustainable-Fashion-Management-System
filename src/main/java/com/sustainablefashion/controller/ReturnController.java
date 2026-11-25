package com.sustainablefashion.controller;

import com.sustainablefashion.model.ReturnRecord;
import com.sustainablefashion.service.ReturnService;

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

import java.sql.Date;

/**
 * JavaFX controller for processing and displaying returns.
 */
public class ReturnController {

    private final ReturnService returnService;
    private final TableView<ReturnRecord> returnTable;

    private final TextField rentalIDField;
    private final TextField returnDateField;
    private final TextField returnConditionField;

    /**
     * Creates the return controller.
     */
    public ReturnController() {
        returnService = new ReturnService();
        returnTable = new TableView<>();

        rentalIDField = new TextField();
        returnDateField = new TextField();
        returnConditionField = new TextField();

        configureTable();
    }

    /**
     * Creates the JavaFX return screen.
     *
     * @return the return screen
     */
    public Parent getView() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(15));

        Label title = new Label("Rental Returns");
        title.setStyle(
                "-fx-font-size: 22px; -fx-font-weight: bold;"
        );

        root.setTop(new VBox(10, title, createInputForm()));
        root.setCenter(returnTable);
        root.setBottom(createButtonSection());

        BorderPane.setMargin(
                returnTable,
                new Insets(15, 0, 15, 0)
        );

        loadReturns();

        return root;
    }

    /**
     * Configures the columns displayed in the return table.
     */
    private void configureTable() {
        TableColumn<ReturnRecord, Integer> returnIDColumn =
                new TableColumn<>("Return ID");
        returnIDColumn.setCellValueFactory(data ->
                new SimpleObjectProperty<>(
                        data.getValue().getReturnID()
                )
        );

        TableColumn<ReturnRecord, Integer> rentalIDColumn =
                new TableColumn<>("Rental ID");
        rentalIDColumn.setCellValueFactory(data ->
                new SimpleObjectProperty<>(
                        data.getValue().getRentalID()
                )
        );

        TableColumn<ReturnRecord, Date> dateColumn =
                new TableColumn<>("Return Date");
        dateColumn.setCellValueFactory(data ->
                new SimpleObjectProperty<>(
                        data.getValue().getReturnDate()
                )
        );

        TableColumn<ReturnRecord, String> conditionColumn =
                new TableColumn<>("Return Condition");
        conditionColumn.setCellValueFactory(data ->
                new SimpleObjectProperty<>(
                        data.getValue().getReturnCondition()
                )
        );

        returnTable.getColumns().addAll(
                returnIDColumn,
                rentalIDColumn,
                dateColumn,
                conditionColumn
        );

        returnTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );
    }

    /**
     * Creates the return input form.
     *
     * @return the input form
     */
    private GridPane createInputForm() {
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);

        form.add(new Label("Rental ID:"), 0, 0);
        form.add(rentalIDField, 1, 0);

        form.add(
                new Label("Return Date (YYYY-MM-DD):"),
                2,
                0
        );
        form.add(returnDateField, 3, 0);

        form.add(new Label("Condition:"), 0, 1);
        form.add(returnConditionField, 1, 1);

        return form;
    }

    /**
     * Creates the return action buttons.
     *
     * @return the button section
     */
    private HBox createButtonSection() {
        Button processButton = new Button("Process Return");
        Button refreshButton = new Button("Refresh");

        processButton.setOnAction(event -> processReturn());
        refreshButton.setOnAction(event -> loadReturns());

        return new HBox(
                10,
                processButton,
                refreshButton
        );
    }

    /**
     * Loads return records into the table.
     */
    private void loadReturns() {
        try {
            returnTable.getItems().setAll(
                    returnService.getAllReturns()
            );
        } catch (Exception exception) {
            showError(
                    "Could not load returns",
                    exception.getMessage()
            );
        }
    }

    /**
     * Processes a rental return using the input fields.
     */
    private void processReturn() {
        try {
            int rentalID = Integer.parseInt(
                    rentalIDField.getText().trim()
            );

            Date returnDate = Date.valueOf(
                    returnDateField.getText().trim()
            );

            String condition =
                    returnConditionField.getText().trim();

            ReturnRecord returnRecord = new ReturnRecord(
                    0,
                    rentalID,
                    returnDate,
                    condition
            );

            returnService.processReturn(returnRecord);

            showInformation("Return processed successfully.");
            clearFields();
            loadReturns();

        } catch (Exception exception) {
            showError(
                    "Could not process return",
                    exception.getMessage()
            );
        }
    }

    /**
     * Clears the return input fields.
     */
    private void clearFields() {
        rentalIDField.clear();
        returnDateField.clear();
        returnConditionField.clear();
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
