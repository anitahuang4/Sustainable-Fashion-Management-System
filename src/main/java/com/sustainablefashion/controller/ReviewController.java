package com.sustainablefashion.controller;

import com.sustainablefashion.model.Review;
import com.sustainablefashion.service.ReviewService;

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

/**
 * JavaFX controller for displaying and managing reviews.
 */
public class ReviewController {

    private final ReviewService reviewService;
    private final TableView<Review> reviewTable;

    private final TextField listingIDField;
    private final TextField userIDField;
    private final TextField ratingField;
    private final TextField descriptionField;

    /**
     * Creates the review controller.
     */
    public ReviewController() {
        reviewService = new ReviewService();
        reviewTable = new TableView<>();

        listingIDField = new TextField();
        userIDField = new TextField();
        ratingField = new TextField();
        descriptionField = new TextField();

        configureTable();
    }

    /**
     * Creates the JavaFX review screen.
     *
     * @return the review screen
     */
    public Parent getView() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(15));

        Label title = new Label("Reviews");
        title.setStyle(
                "-fx-font-size: 22px; -fx-font-weight: bold;"
        );

        root.setTop(new VBox(10, title, createInputForm()));
        root.setCenter(reviewTable);
        root.setBottom(createButtonSection());

        BorderPane.setMargin(
                reviewTable,
                new Insets(15, 0, 15, 0)
        );

        loadReviews();

        return root;
    }

    /**
     * Configures the review table columns.
     */
    private void configureTable() {
        TableColumn<Review, Integer> reviewIDColumn =
                new TableColumn<>("Review ID");
        reviewIDColumn.setCellValueFactory(data ->
                new SimpleObjectProperty<>(
                        data.getValue().getReviewID()
                )
        );

        TableColumn<Review, Integer> listingIDColumn =
                new TableColumn<>("Listing ID");
        listingIDColumn.setCellValueFactory(data ->
                new SimpleObjectProperty<>(
                        data.getValue().getListingID()
                )
        );

        TableColumn<Review, Integer> userIDColumn =
                new TableColumn<>("User ID");
        userIDColumn.setCellValueFactory(data ->
                new SimpleObjectProperty<>(
                        data.getValue().getUserID()
                )
        );

        TableColumn<Review, Integer> ratingColumn =
                new TableColumn<>("Rating");
        ratingColumn.setCellValueFactory(data ->
                new SimpleObjectProperty<>(
                        data.getValue().getRating()
                )
        );

        TableColumn<Review, String> descriptionColumn =
                new TableColumn<>("Description");
        descriptionColumn.setCellValueFactory(data ->
                new SimpleObjectProperty<>(
                        data.getValue().getDescription()
                )
        );

        reviewTable.getColumns().addAll(
                reviewIDColumn,
                listingIDColumn,
                userIDColumn,
                ratingColumn,
                descriptionColumn
        );

        reviewTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        reviewTable.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldReview, selectedReview) -> {
                    if (selectedReview != null) {
                        populateFields(selectedReview);
                    }
                });
    }

    /**
     * Creates the review input form.
     *
     * @return the input form
     */
    private GridPane createInputForm() {
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);

        form.add(new Label("Listing ID:"), 0, 0);
        form.add(listingIDField, 1, 0);

        form.add(new Label("User ID:"), 2, 0);
        form.add(userIDField, 3, 0);

        form.add(new Label("Rating (1-5):"), 0, 1);
        form.add(ratingField, 1, 1);

        form.add(new Label("Description:"), 2, 1);
        form.add(descriptionField, 3, 1);

        return form;
    }

    /**
     * Creates the review action buttons.
     *
     * @return the button section
     */
    private HBox createButtonSection() {
        Button addButton = new Button("Add Review");
        Button updateButton = new Button("Update");
        Button deleteButton = new Button("Delete");
        Button refreshButton = new Button("Refresh");

        addButton.setOnAction(event -> addReview());
        updateButton.setOnAction(event -> updateReview());
        deleteButton.setOnAction(event -> deleteReview());
        refreshButton.setOnAction(event -> loadReviews());

        return new HBox(
                10,
                addButton,
                updateButton,
                deleteButton,
                refreshButton
        );
    }

    /**
     * Loads reviews into the table.
     */
    private void loadReviews() {
        try {
            reviewTable.getItems().setAll(
                    reviewService.getAllReviews()
            );
        } catch (Exception exception) {
            showError(
                    "Could not load reviews",
                    exception.getMessage()
            );
        }
    }

    /**
     * Adds a review using the input fields.
     */
    private void addReview() {
        try {
            Review review = readReviewFromFields(0);

            reviewService.createReview(review);

            showInformation("Review added successfully.");
            clearFields();
            loadReviews();

        } catch (Exception exception) {
            showError(
                    "Could not add review",
                    exception.getMessage()
            );
        }
    }

    /**
     * Updates the selected review.
     */
    private void updateReview() {
        Review selectedReview =
                reviewTable.getSelectionModel().getSelectedItem();

        if (selectedReview == null) {
            showError(
                    "No review selected",
                    "Select a review before updating it."
            );
            return;
        }

        try {
            Review review =
                    readReviewFromFields(selectedReview.getReviewID());

            reviewService.updateReview(review);

            showInformation("Review updated successfully.");
            clearFields();
            loadReviews();

        } catch (Exception exception) {
            showError(
                    "Could not update review",
                    exception.getMessage()
            );
        }
    }

    /**
     * Deletes the selected review.
     */
    private void deleteReview() {
        Review selectedReview =
                reviewTable.getSelectionModel().getSelectedItem();

        if (selectedReview == null) {
            showError(
                    "No review selected",
                    "Select a review before deleting it."
            );
            return;
        }

        try {
            reviewService.deleteReview(
                    selectedReview.getReviewID()
            );

            showInformation("Review deleted successfully.");
            clearFields();
            loadReviews();

        } catch (Exception exception) {
            showError(
                    "Could not delete review",
                    exception.getMessage()
            );
        }
    }

    /**
     * Reads review information from the form fields.
     *
     * @param reviewID the review ID
     * @return a Review object
     */
    private Review readReviewFromFields(int reviewID) {
        int listingID = Integer.parseInt(
                listingIDField.getText().trim()
        );

        int userID = Integer.parseInt(
                userIDField.getText().trim()
        );

        int rating = Integer.parseInt(
                ratingField.getText().trim()
        );

        String description =
                descriptionField.getText().trim();

        return new Review(
                reviewID,
                listingID,
                userID,
                rating,
                description
        );
    }

    /**
     * Places selected review values into the form fields.
     *
     * @param review the selected review
     */
    private void populateFields(Review review) {
        listingIDField.setText(
                String.valueOf(review.getListingID())
        );

        userIDField.setText(
                String.valueOf(review.getUserID())
        );

        ratingField.setText(
                String.valueOf(review.getRating())
        );

        descriptionField.setText(
                review.getDescription()
        );
    }

    /**
     * Clears the review form.
     */
    private void clearFields() {
        listingIDField.clear();
        userIDField.clear();
        ratingField.clear();
        descriptionField.clear();
        reviewTable.getSelectionModel().clearSelection();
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
