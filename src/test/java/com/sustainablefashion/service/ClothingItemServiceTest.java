package com.sustainablefashion.service;

import com.sustainablefashion.dao.ClothingItemDAO;
import com.sustainablefashion.model.ClothingItem;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the business rules provided by ClothingItemService.
 */
public class ClothingItemServiceTest {

    private ClothingItemService clothingItemService;
    private ClothingItemDAO clothingItemDAO;
    private Integer testItemID;

    /**
     * Creates the service and DAO before each test.
     */
    @BeforeEach
    void setUp() {
        clothingItemService = new ClothingItemService();
        clothingItemDAO = new ClothingItemDAO();
        testItemID = null;
    }

    /**
     * Deletes the temporary clothing item after each test.
     */
    @AfterEach
    void tearDown() throws Exception {
        if (testItemID != null) {
            ClothingItem clothingItem =
                    clothingItemDAO.getClothingItemByID(testItemID);

            if (clothingItem != null) {
                clothingItemDAO.deleteClothingItem(testItemID);
            }
        }
    }

    /**
     * Tests that null clothing items are rejected.
     */
    @Test
    void createClothingItemRejectsNullItem() {
        assertThrows(
                IllegalArgumentException.class,
                () -> clothingItemService.createClothingItem(null)
        );
    }

    /**
     * Tests that a missing category is rejected.
     */
    @Test
    void createClothingItemRejectsMissingCategory() {
        ClothingItem clothingItem = new ClothingItem(
                0,
                9999999,
                "Temporary Brand",
                "M",
                "Good"
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> clothingItemService.createClothingItem(clothingItem)
        );
    }

    /**
     * Tests that a blank brand is rejected.
     */
    @Test
    void createClothingItemRejectsBlankBrand() {
        ClothingItem clothingItem = new ClothingItem(
                0,
                1,
                "   ",
                "M",
                "Good"
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> clothingItemService.createClothingItem(clothingItem)
        );
    }

    /**
     * Tests that a valid clothing item can be created.
     */
    @Test
    void createClothingItemAcceptsValidItem() throws Exception {
        ClothingItem clothingItem = new ClothingItem(
                0,
                1,
                "Temporary Brand",
                "M",
                "Good"
        );

        clothingItemService.createClothingItem(clothingItem);
        testItemID = clothingItem.getItemID();

        assertTrue(testItemID > 0);
    }

    /**
     * Tests that updating a nonexistent clothing item is rejected.
     */
    @Test
    void updateClothingItemRejectsNonexistentItem() {
        ClothingItem clothingItem = new ClothingItem(
                9999999,
                1,
                "Temporary Brand",
                "M",
                "Good"
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> clothingItemService.updateClothingItem(clothingItem)
        );
    }

    /**
     * Tests updating a valid clothing item.
     */
    @Test
    void updateClothingItemUpdatesItem() throws Exception {
        ClothingItem clothingItem = new ClothingItem(
                0,
                1,
                "Temporary Brand",
                "M",
                "Good"
        );

        clothingItemService.createClothingItem(clothingItem);
        testItemID = clothingItem.getItemID();

        clothingItem.setBrand("Updated Brand");
        clothingItem.setCondition("Excellent");
        clothingItemService.updateClothingItem(clothingItem);

        ClothingItem updatedItem =
                clothingItemDAO.getClothingItemByID(testItemID);

        assertNotNull(updatedItem);
        assertEquals("Updated Brand", updatedItem.getBrand());
        assertEquals("Excellent", updatedItem.getCondition());
    }

    /**
     * Tests that deleting a nonexistent clothing item is rejected.
     */
    @Test
    void deleteClothingItemRejectsNonexistentItem() {
        assertThrows(
                IllegalArgumentException.class,
                () -> clothingItemService.deleteClothingItem(9999999)
        );
    }

    /**
     * Tests that a clothing item referenced by a listing cannot be deleted.
     */
    @Test
    void deleteClothingItemRejectsReferencedItem() {
        assertThrows(
                IllegalStateException.class,
                () -> clothingItemService.deleteClothingItem(1)
        );
    }

    /**
     * Tests that an unlisted clothing item can be deleted.
     */
    @Test
    void deleteClothingItemDeletesUnlistedItem() throws Exception {
        ClothingItem clothingItem = new ClothingItem(
                0,
                1,
                "Temporary Brand",
                "M",
                "Good"
        );

        clothingItemService.createClothingItem(clothingItem);
        testItemID = clothingItem.getItemID();

        clothingItemService.deleteClothingItem(testItemID);

        assertNull(clothingItemDAO.getClothingItemByID(testItemID));
    }
}
