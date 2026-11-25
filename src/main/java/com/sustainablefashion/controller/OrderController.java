package com.sustainablefashion.controller;

import com.sustainablefashion.model.Order;
import com.sustainablefashion.service.OrderService;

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
 * JavaFX controller for displaying and managing orders.
 */
public class OrderController {

    private final OrderService orderService;
    private final TableView<Order> orderTable;

    private final TextField buyerIDField;
    private final TextField listingIDField;
    private final TextField orderDateField;

    /**
     * Creates the order controller.
     */
    public OrderController() {
        orderService = new OrderService();
        orderTable = new TableView<>();

        buyerIDField = new TextField();
        listingIDField = new TextField();
        orderDateField = new TextField();

        configureTable();
    }

    /**
     * Creates the JavaFX order screen.
     *
     * @return the order screen
     */
    public Parent getView() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(15));

        Label title = new Label("Orders");
        title.setStyle(
                "-fx-font-size: 22px; -fx-font-weight: bold;"
        );

        root.setTop(new VBox(10, title, createInputForm()));
        root.setCenter(orderTable);
        root.setBottom(createButtonSection());

        BorderPane.setMargin(
                orderTable,
                new Insets(15, 0, 15, 0)
        );

        loadOrders();

        return root;
    }

    /**
     * Configures the columns displayed in the order table.
     */
    private void configureTable() {
        TableColumn<Order, Integer> orderIDColumn =
                new TableColumn<>("Order ID");
        orderIDColumn.setCellValueFactory(data ->
                new SimpleObjectProperty<>(
                        data.getValue().getOrderID()
                )
        );

        TableColumn<Order, Integer> buyerIDColumn =
                new TableColumn<>("Buyer ID");
        buyerIDColumn.setCellValueFactory(data ->
                new SimpleObjectProperty<>(
                        data.getValue().getBuyerID()
                )
        );

        TableColumn<Order, Integer> listingIDColumn =
                new TableColumn<>("Listing ID");
        listingIDColumn.setCellValueFactory(data ->
                new SimpleObjectProperty<>(
                        data.getValue().getListingID()
                )
        );

        TableColumn<Order, Date> dateColumn =
                new TableColumn<>("Order Date");
        dateColumn.setCellValueFactory(data ->
                new SimpleObjectProperty<>(
                        data.getValue().getOrderDate()
                )
        );

        TableColumn<Order, String> statusColumn =
                new TableColumn<>("Status");
        statusColumn.setCellValueFactory(data ->
                new SimpleObjectProperty<>(
                        data.getValue().getStatus()
                )
        );

        orderTable.getColumns().addAll(
                orderIDColumn,
                buyerIDColumn,
                listingIDColumn,
                dateColumn,
                statusColumn
        );

        orderTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        orderTable.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldOrder, selectedOrder) -> {
                    if (selectedOrder != null) {
                        populateFields(selectedOrder);
                    }
                });
    }

    /**
     * Creates the order input form.
     *
     * @return the input form
     */
    private GridPane createInputForm() {
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);

        form.add(new Label("Buyer ID:"), 0, 0);
        form.add(buyerIDField, 1, 0);

        form.add(new Label("Listing ID:"), 2, 0);
        form.add(listingIDField, 3, 0);

        form.add(
                new Label("Order Date (YYYY-MM-DD):"),
                0,
                1
        );
        form.add(orderDateField, 1, 1);

        return form;
    }

    /**
     * Creates the order action buttons.
     *
     * @return the button section
     */
    private HBox createButtonSection() {
        Button addButton = new Button("Create Order");
        Button completeButton = new Button("Complete");
        Button cancelButton = new Button("Cancel");
        Button refreshButton = new Button("Refresh");

        addButton.setOnAction(event -> createOrder());
        completeButton.setOnAction(event -> completeOrder());
        cancelButton.setOnAction(event -> cancelOrder());
        refreshButton.setOnAction(event -> loadOrders());

        return new HBox(
                10,
                addButton,
                completeButton,
                cancelButton,
                refreshButton
        );
    }

    /**
     * Loads orders from the database into the table.
     */
    private void loadOrders() {
        try {
            orderTable.getItems().setAll(
                    orderService.getAllOrders()
            );
        } catch (Exception exception) {
            showError(
                    "Could not load orders",
                    exception.getMessage()
            );
        }
    }

    /**
     * Creates a new order using the input fields.
     */
    private void createOrder() {
        try {
            int buyerID = Integer.parseInt(
                    buyerIDField.getText().trim()
            );

            int listingID = Integer.parseInt(
                    listingIDField.getText().trim()
            );

            Date orderDate = Date.valueOf(
                    orderDateField.getText().trim()
            );

            Order order = new Order(
                    0,
                    buyerID,
                    listingID,
                    orderDate,
                    "PENDING"
            );

            orderService.createOrder(order);

            showInformation("Order created successfully.");
            clearFields();
            loadOrders();

        } catch (Exception exception) {
            showError(
                    "Could not create order",
                    exception.getMessage()
            );
        }
    }

    /**
     * Marks the selected order as completed.
     */
    private void completeOrder() {
        Order selectedOrder =
                orderTable.getSelectionModel().getSelectedItem();

        if (selectedOrder == null) {
            showError(
                    "No order selected",
                    "Select an order first."
            );
            return;
        }

        try {
            orderService.completeOrder(
                    selectedOrder.getOrderID()
            );

            showInformation("Order completed successfully.");
            loadOrders();

        } catch (Exception exception) {
            showError(
                    "Could not complete order",
                    exception.getMessage()
            );
        }
    }

    /**
     * Cancels the selected order.
     */
    private void cancelOrder() {
        Order selectedOrder =
                orderTable.getSelectionModel().getSelectedItem();

        if (selectedOrder == null) {
            showError(
                    "No order selected",
                    "Select an order first."
            );
            return;
        }

        try {
            orderService.cancelOrder(
                    selectedOrder.getOrderID()
            );

            showInformation("Order cancelled successfully.");
            loadOrders();

        } catch (Exception exception) {
            showError(
                    "Could not cancel order",
                    exception.getMessage()
            );
        }
    }

    /**
     * Places the selected order values into the input fields.
     */
    private void populateFields(Order order) {
        buyerIDField.setText(
                String.valueOf(order.getBuyerID())
        );

        listingIDField.setText(
                String.valueOf(order.getListingID())
        );

        orderDateField.setText(
                order.getOrderDate().toString()
        );
    }

    /**
     * Clears the input fields.
     */
    private void clearFields() {
        buyerIDField.clear();
        listingIDField.clear();
        orderDateField.clear();

        orderTable.getSelectionModel().clearSelection();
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
