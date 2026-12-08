package com.sustainablefashion.service;

import com.sustainablefashion.dao.CategoryDAO;
import com.sustainablefashion.model.Category;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the business rules provided by CategoryService.
 */
public class CategoryServiceTest {

    private CategoryService categoryService;
    private CategoryDAO categoryDAO;
    private Integer testCategoryID;

    /**
     * Creates the service and DAO before each test.
     */
    @BeforeEach
    void setUp() {
        categoryService = new CategoryService();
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
     * Tests that null categories are rejected.
     */
    @Test
    void createCategoryRejectsNullCategory() {
        assertThrows(
                IllegalArgumentException.class,
                () -> categoryService.createCategory(null)
        );
    }

    /**
     * Tests that blank category names are rejected.
     */
    @Test
    void createCategoryRejectsBlankName() {
        Category category = new Category(0, "   ");

        assertThrows(
                IllegalArgumentException.class,
                () -> categoryService.createCategory(category)
        );
    }

    /**
     * Tests that a valid category can be created.
     */
    @Test
    void createCategoryAcceptsValidCategory() throws Exception {
        Category category = new Category(
                0,
                "Temporary Category " + System.nanoTime()
        );

        categoryService.createCategory(category);
        testCategoryID = category.getCategoryID();

        assertTrue(testCategoryID > 0);
    }

    /**
     * Tests that updating a nonexistent category is rejected.
     */
    @Test
    void updateCategoryRejectsNonexistentCategory() {
        Category category = new Category(
                9999999,
                "Updated Category"
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> categoryService.updateCategory(category)
        );
    }

    /**
     * Tests updating a valid category.
     */
    @Test
    void updateCategoryUpdatesCategory() throws Exception {
        Category category = new Category(
                0,
                "Temporary Category " + System.nanoTime()
        );

        categoryService.createCategory(category);
        testCategoryID = category.getCategoryID();

        category.setCategoryName("Updated Category " + System.nanoTime());
        categoryService.updateCategory(category);

        Category updatedCategory =
                categoryDAO.getCategoryByID(testCategoryID);

        assertNotNull(updatedCategory);
        assertEquals(category.getCategoryName(),
                updatedCategory.getCategoryName());
    }

    /**
     * Tests that deleting a nonexistent category is rejected.
     */
    @Test
    void deleteCategoryRejectsNonexistentCategory() {
        assertThrows(
                IllegalArgumentException.class,
                () -> categoryService.deleteCategory(9999999)
        );
    }

    /**
     * Tests that an unused category can be deleted.
     */
    @Test
    void deleteCategoryDeletesUnusedCategory() throws Exception {
        Category category = new Category(
                0,
                "Temporary Category " + System.nanoTime()
        );

        categoryService.createCategory(category);
        testCategoryID = category.getCategoryID();

        categoryService.deleteCategory(testCategoryID);

        assertNull(categoryDAO.getCategoryByID(testCategoryID));
    }

    /**
     * Tests that categories referenced by clothing items cannot be deleted.
     */
    @Test
    void deleteCategoryRejectsReferencedCategory() {
        assertThrows(
                IllegalStateException.class,
                () -> categoryService.deleteCategory(1)
        );
    }
}
