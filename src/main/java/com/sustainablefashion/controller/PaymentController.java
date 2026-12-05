package com.sustainablefashion.controller;

import com.sustainablefashion.model.Payment;
import com.sustainablefashion.service.PaymentService;

import javafx.beans.property.SimpleObjectProperty;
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
import java.sql.Date;

/**
 * JavaFX controller for displaying and managing payments.
 */
public class PaymentController {

    private final PaymentService paymentService;
    private final TableView<Payment> paymentTable;

    private final TextField orderIDField;
    private final TextField amountField;
    private final TextField paymentDateField;
    private final ComboBox<String> statusBox;

    /**
     * Creates the payment controller.
     */
    public PaymentController() {
        paymentService = new PaymentService();
        paymentTable = new TableView<>();

        orderIDField = new TextField();
        amountField = new TextField();
        paymentDateField = new TextField();
        statusBox = new ComboBox<>();

        configureTable();
    }

    /**
     * Creates the JavaFX payment screen.
     *
     * @return the payment screen
     */
    public Parent getView() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(15));

        Label title = new Label("Payments");
        title.setStyle(
                "-fx-font-size: 22px; -fx-font-weight: bold;"
        );

        root.setTop(new VBox(10, title, createInputForm()));
        root.setCenter(paymentTable);
        root.setBottom(createButtonSection());

        BorderPane.setMargin(
                paymentTable,
                new Insets(15, 0, 15, 0)
        );

        loadPayments();

        return root;
    }

    /**
     * Configures the payment table columns.
     */
    private void configureTable() {
        TableColumn<Payment, Integer> paymentIDColumn =
                new TableColumn<>("Payment ID");
        paymentIDColumn.setCellValueFactory(data ->
                new SimpleObjectProperty<>(
                        data.getValue().getPaymentID()
                )
        );

        TableColumn<Payment, Integer> orderIDColumn =
                new TableColumn<>("Order ID");
        orderIDColumn.setCellValueFactory(data ->
                new SimpleObjectProperty<>(
                        data.getValue().getOrderID()
                )
        );

        TableColumn<Payment, BigDecimal> amountColumn =
                new TableColumn<>("Amount");
        amountColumn.setCellValueFactory(data ->
                new SimpleObjectProperty<>(
                        data.getValue().getAmount()
                )
        );

        TableColumn<Payment, Date> dateColumn =
                new TableColumn<>("Payment Date");
        dateColumn.setCellValueFactory(data ->
                new SimpleObjectProperty<>(
                        data.getValue().getPaymentDate()
                )
        );

        TableColumn<Payment, String> statusColumn =
                new TableColumn<>("Status");
        statusColumn.setCellValueFactory(data ->
                new SimpleObjectProperty<>(
                        data.getValue().getPaymentStatus()
                )
        );

        paymentTable.getColumns().addAll(
                paymentIDColumn,
                orderIDColumn,
                amountColumn,
                dateColumn,
                statusColumn
        );

        paymentTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        paymentTable.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldPayment, selectedPayment) -> {
                    if (selectedPayment != null) {
                        populateFields(selectedPayment);
                    }
                });
    }

    /**
     * Creates the payment input form.
     *
     * @return the input form
     */
    private GridPane createInputForm() {
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);

        statusBox.getItems().setAll(
                "PENDING",
                "COMPLETED",
                "FAILED",
                "REFUNDED"
        );
        statusBox.setValue("PENDING");

        form.add(new Label("Order ID:"), 0, 0);
        form.add(orderIDField, 1, 0);

        form.add(new Label("Amount:"), 2, 0);
        form.add(amountField, 3, 0);

        form.add(
                new Label("Payment Date (YYYY-MM-DD):"),
                0,
                1
        );
        form.add(paymentDateField, 1, 1);

        form.add(new Label("Payment Status:"), 2, 1);
        form.add(statusBox, 3, 1);

        return form;
    }

    /**
     * Creates the payment action buttons.
     *
     * @return the button section
     */
    private HBox createButtonSection() {
        Button addButton = new Button("Add Payment");
        Button updateButton = new Button("Update");
        Button deleteButton = new Button("Delete");
        Button refreshButton = new Button("Refresh");

        addButton.setOnAction(event -> addPayment());
        updateButton.setOnAction(event -> updatePayment());
        deleteButton.setOnAction(event -> deletePayment());
        refreshButton.setOnAction(event -> loadPayments());

        return new HBox(
                10,
                addButton,
                updateButton,
                deleteButton,
                refreshButton
        );
    }

    /**
     * Loads payments into the table.
     */
    private void loadPayments() {
        try {
            paymentTable.getItems().setAll(
                    paymentService.getAllPayments()
            );
        } catch (Exception exception) {
            showError(
                    "Could not load payments",
                    exception.getMessage()
            );
        }
    }

    /**
     * Adds a payment using the input fields.
     */
    private void addPayment() {
        try {
            Payment payment = readPaymentFromFields(0);

            paymentService.createPayment(payment);

            showInformation("Payment added successfully.");
            clearFields();
            loadPayments();

        } catch (Exception exception) {
            showError(
                    "Could not add payment",
                    exception.getMessage()
            );
        }
    }

    /**
     * Updates the selected payment.
     */
    private void updatePayment() {
        Payment selectedPayment =
                paymentTable.getSelectionModel().getSelectedItem();

        if (selectedPayment == null) {
            showError(
                    "No payment selected",
                    "Select a payment before updating it."
            );
            return;
        }

        try {
            Payment payment =
                    readPaymentFromFields(selectedPayment.getPaymentID());

            paymentService.updatePayment(payment);

            showInformation("Payment updated successfully.");
            clearFields();
            loadPayments();

        } catch (Exception exception) {
            showError(
                    "Could not update payment",
                    exception.getMessage()
            );
        }
    }

    /**
     * Deletes the selected payment.
     */
    private void deletePayment() {
        Payment selectedPayment =
                paymentTable.getSelectionModel().getSelectedItem();

        if (selectedPayment == null) {
            showError(
                    "No payment selected",
                    "Select a payment before deleting it."
            );
            return;
        }

        try {
            paymentService.deletePayment(
                    selectedPayment.getPaymentID()
            );

            showInformation("Payment deleted successfully.");
            clearFields();
            loadPayments();

        } catch (Exception exception) {
            showError(
                    "Could not delete payment",
                    exception.getMessage()
            );
        }
    }

    /**
     * Reads payment values from the input fields.
     *
     * @param paymentID the payment ID
     * @return a Payment object
     */
    private Payment readPaymentFromFields(int paymentID) {
        int orderID = Integer.parseInt(
                orderIDField.getText().trim()
        );

        BigDecimal amount = new BigDecimal(
                amountField.getText().trim()
        );

        Date paymentDate = Date.valueOf(
                paymentDateField.getText().trim()
        );

        String status = statusBox.getValue();

        return new Payment(
                paymentID,
                orderID,
                amount,
                paymentDate,
                status
        );
    }

    /**
     * Places selected payment values into the form fields.
     *
     * @param payment the selected payment
     */
    private void populateFields(Payment payment) {
        orderIDField.setText(
                String.valueOf(payment.getOrderID())
        );

        amountField.setText(
                payment.getAmount().toString()
        );

        paymentDateField.setText(
                payment.getPaymentDate().toString()
        );

        statusBox.setValue(
                payment.getPaymentStatus()
        );
    }

    /**
     * Clears the payment form.
     */
    private void clearFields() {
        orderIDField.clear();
        amountField.clear();
        paymentDateField.clear();
        statusBox.setValue("PENDING");
        paymentTable.getSelectionModel().clearSelection();
    }

    /**
     * Displays a success message.
     *
     * @param message the message to display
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
     *
     * @param title the alert title
     * @param message the error message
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