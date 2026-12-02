package com.sustainablefashion.service;

import com.sustainablefashion.dao.CategoryDAO;
import com.sustainablefashion.dao.ClothingItemDAO;
import com.sustainablefashion.model.Category;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;

public class CategoryService {

    private final CategoryDAO categoryDAO;
    private final ClothingItemDAO clothingItemDAO;

    public CategoryService() {
        this.categoryDAO = new CategoryDAO();
        this.clothingItemDAO = new ClothingItemDAO();
    }

    /**
     * Creates a category after validating its name.
     *
     * @param category the category to create
     * @throws IllegalArgumentException if the category or name is invalid
     * @throws SQLException if a database error occurs
     */
    public void createCategory(Category category) throws SQLException {
        validateCategoryName(category);
        category.setCategoryName(category.getCategoryName().trim());
        categoryDAO.addCategory(category);
    }

    /**
     * Retrieves a category by its ID.
     *
     * @param categoryID the ID of the category to retrieve
     * @return the matching category, or null if no category is found
     * @throws SQLException if a database error occurs
     */
    public Category getCategoryByID(int categoryID) throws SQLException {
        return categoryDAO.getCategoryByID(categoryID);
    }

    /**
     * Retrieves all categories.
     *
     * @return all categories, or an empty list if none exist
     * @throws SQLException if a database error occurs
     */
    public List<Category> getAllCategories() throws SQLException {
        return categoryDAO.getAllCategories();
    }

    /**
     * Updates an existing category after validating its name.
     *
     * @param category the category containing updated information
     * @throws IllegalArgumentException if the category does not exist or
     *                                  the name is invalid
     * @throws SQLException if a database error occurs
     */
    public void updateCategory(Category category) throws SQLException {
        validateCategoryName(category);

        Category existingCategory = categoryDAO.getCategoryByID(
                category.getCategoryID()
        );

        if (existingCategory == null) {
            throw new IllegalArgumentException("This category does not exist.");
        }

        category.setCategoryName(category.getCategoryName().trim());
        categoryDAO.updateCategory(category);
    }

    /**
     * Deletes a category only when no clothing items reference it.
     *
     * @param categoryID the ID of the category to delete
     * @throws IllegalArgumentException if the category does not exist
     * @throws IllegalStateException if clothing items reference the category
     * @throws SQLException if a database error occurs
     */
    public void deleteCategory(int categoryID) throws SQLException {
        Category existingCategory = categoryDAO.getCategoryByID(categoryID);

        if (existingCategory == null) {
            throw new IllegalArgumentException("This category does not exist.");
        }

        if (clothingItemDAO.hasClothingItemsByCategoryID(categoryID)) {
            throw new IllegalStateException("This category cannot be deleted because clothing items "
                            + "still reference it.");
        }

        try {
            categoryDAO.deleteCategory(categoryID);
        } catch (SQLIntegrityConstraintViolationException exception) {
            // Protects against a clothing item being added after the pre-check.
            throw new IllegalStateException(
                    "This category cannot be deleted because clothing items "
                            + "still reference it.", exception);
        }
    }

    private void validateCategoryName(Category category) {
        if (category == null
                || category.getCategoryName() == null
                || category.getCategoryName().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Category name is required."
            );
        }
    }
}
