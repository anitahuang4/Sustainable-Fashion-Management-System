package com.sustainablefashion.dao;

import com.sustainablefashion.model.Category;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the database operations provided by CategoryDAO.
 */
public class CategoryDAOTest {

    private CategoryDAO categoryDAO;
    private Integer testCategoryID;

    /**
     * Creates a CategoryDAO before each test.
     */
    @BeforeEach
    void setUp() {
        categoryDAO = new CategoryDAO();
        testCategoryID = null;
    }

    /**
     * Deletes the temporary category after each test.
     */
    @AfterEach
    void tearDown() throws Exception {
        if (testCategoryID != null) {
            Category category =
                    categoryDAO.getCategoryByID(testCategoryID);

            if (category != null) {
                categoryDAO.deleteCategory(testCategoryID);
            }
        }
    }

    /**
     * Tests that all categories can be retrieved.
     */
    @Test
    void getAllCategoriesReturnsCategories() throws Exception {
        List<Category> categories = categoryDAO.getAllCategories();

        assertNotNull(categories);
        assertFalse(categories.isEmpty());
    }

    /**
     * Tests retrieving a category by its ID.
     */
    @Test
    void getCategoryByIDReturnsCategory() throws Exception {
        Category category = categoryDAO.getCategoryByID(1);

        assertNotNull(category);
        assertEquals(1, category.getCategoryID());
        assertEquals("Dresses", category.getCategoryName());
    }

    /**
     * Tests that a nonexistent category returns null.
     */
    @Test
    void getCategoryByIDReturnsNullWhenNotFound() throws Exception {
        Category category = categoryDAO.getCategoryByID(9999999);

        assertNull(category);
    }

    /**
     * Tests inserting a category and assigning its generated ID.
     */
    @Test
    void addCategoryAddsCategory() throws Exception {
        Category category = new Category(
                0,
                "Temporary Category " + System.nanoTime()
        );

        categoryDAO.addCategory(category);
        testCategoryID = category.getCategoryID();

        assertTrue(testCategoryID > 0);

        Category savedCategory =
                categoryDAO.getCategoryByID(testCategoryID);

        assertNotNull(savedCategory);
        assertEquals(category.getCategoryName(),
                savedCategory.getCategoryName());
    }

    /**
     * Tests updating a category.
     */
    @Test
    void updateCategoryUpdatesCategory() throws Exception {
        Category category = new Category(
                0,
                "Temporary Category " + System.nanoTime()
        );

        categoryDAO.addCategory(category);
        testCategoryID = category.getCategoryID();

        category.setCategoryName("Updated Category " + System.nanoTime());
        categoryDAO.updateCategory(category);

        Category updatedCategory =
                categoryDAO.getCategoryByID(testCategoryID);

        assertNotNull(updatedCategory);
        assertEquals(category.getCategoryName(),
                updatedCategory.getCategoryName());
    }

    /**
     * Tests deleting a category.
     */
    @Test
    void deleteCategoryDeletesCategory() throws Exception {
        Category category = new Category(
                0,
                "Temporary Category " + System.nanoTime()
        );

        categoryDAO.addCategory(category);
        testCategoryID = category.getCategoryID();

        categoryDAO.deleteCategory(testCategoryID);

        assertNull(categoryDAO.getCategoryByID(testCategoryID));
    }
}
