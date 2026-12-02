package com.sustainablefashion.service;

import com.sustainablefashion.dao.CategoryDAO;
import com.sustainablefashion.dao.ClothingItemDAO;
import com.sustainablefashion.model.Category;
import com.sustainablefashion.model.ClothingItem;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;

public class ClothingItemService {

    private final ClothingItemDAO clothingItemDAO;
    private final CategoryDAO categoryDAO;

    public ClothingItemService() {
        this.clothingItemDAO = new ClothingItemDAO();
        this.categoryDAO = new CategoryDAO();
    }

    /**
     * Creates a clothing item after validating its fields and category.
     *
     * @param clothingItem the clothing item to create
     * @throws IllegalArgumentException if the item information is invalid or
     *                                  the category does not exist
     * @throws SQLException if a database error occurs
     */
    public void createClothingItem(ClothingItem clothingItem) throws SQLException {
        validateClothingItem(clothingItem);
        validateCategoryExists(clothingItem.getCategoryID());
        trimTextFields(clothingItem);
        clothingItemDAO.addClothingItem(clothingItem);
    }

    /**
     * Retrieves a clothing item by its ID.
     *
     * @param itemID the ID of the clothing item
     * @return the matching item, or null if no item is found
     * @throws SQLException if a database error occurs
     */
    public ClothingItem getClothingItemByID(int itemID) throws SQLException {
        return clothingItemDAO.getClothingItemByID(itemID);
    }

    /**
     * Retrieves all clothing items.
     *
     * @return all clothing items, or an empty list if none exist
     * @throws SQLException if a database error occurs
     */
    public List<ClothingItem> getAllClothingItems() throws SQLException {
        return clothingItemDAO.getAllClothingItems();
    }

    /**
     * Retrieves all clothing items in a category.
     *
     * @param categoryID the category ID to search for
     * @return matching clothing items, or an empty list if none exist
     * @throws SQLException if a database error occurs
     */
    public List<ClothingItem> getClothingItemsByCategoryID(int categoryID) throws SQLException {
        return clothingItemDAO.getClothingItemsByCategoryID(categoryID);
    }

    /**
     * Updates an existing clothing item after validating its fields and
     * category.
     *
     * @param clothingItem the clothing item containing updated information
     * @throws IllegalArgumentException if the item does not exist, the item
     *                                  information is invalid, or the category
     *                                  does not exist
     * @throws SQLException if a database error occurs
     */
    public void updateClothingItem(ClothingItem clothingItem) throws SQLException {
        validateClothingItem(clothingItem);

        ClothingItem existingItem = clothingItemDAO.getClothingItemByID(clothingItem.getItemID());

        if (existingItem == null) {
            throw new IllegalArgumentException("This clothing item does not exist.");
        }

        validateCategoryExists(clothingItem.getCategoryID());
        trimTextFields(clothingItem);
        clothingItemDAO.updateClothingItem(clothingItem);
    }

    /**
     * Deletes a clothing item if no listing references it.
     *
     * @param itemID the ID of the clothing item to delete
     * @throws IllegalArgumentException if the item does not exist
     * @throws IllegalStateException if a listing references the item
     * @throws SQLException if a database error occurs
     */
    public void deleteClothingItem(int itemID) throws SQLException {
        ClothingItem existingItem = clothingItemDAO.getClothingItemByID(itemID);

        if (existingItem == null) {
            throw new IllegalArgumentException("This clothing item does not exist.");
        }

        try {
            clothingItemDAO.deleteClothingItem(itemID);
        } catch (SQLIntegrityConstraintViolationException exception) {
            // Listings preserve item history, so referenced items cannot be deleted.
            throw new IllegalStateException("This clothing item cannot be deleted because a listing "
                            + "still references it.", exception);
        }
    }

    private void validateClothingItem(ClothingItem clothingItem) {
        if (clothingItem == null) {
            throw new IllegalArgumentException("Clothing item is required.");
        }

        if (clothingItem.getCategoryID() <= 0) {
            throw new IllegalArgumentException("Category ID is required.");
        }

        if (isBlank(clothingItem.getBrand())
                || isBlank(clothingItem.getSize())
                || isBlank(clothingItem.getCondition())) {
            throw new IllegalArgumentException("Brand, size, and condition are required.");
        }
    }

    private void validateCategoryExists(int categoryID) throws SQLException {
        Category category = categoryDAO.getCategoryByID(categoryID);

        if (category == null) {
            throw new IllegalArgumentException("The selected category does not exist.");
        }
    }

    private void trimTextFields(ClothingItem clothingItem) {
        clothingItem.setBrand(clothingItem.getBrand().trim());
        clothingItem.setSize(clothingItem.getSize().trim());
        clothingItem.setCondition(clothingItem.getCondition().trim());
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
