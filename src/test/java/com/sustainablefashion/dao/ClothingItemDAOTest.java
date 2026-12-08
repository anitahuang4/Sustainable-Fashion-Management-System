package com.sustainablefashion.dao;

import com.sustainablefashion.model.ClothingItem;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the database operations provided by ClothingItemDAO.
 */
public class ClothingItemDAOTest {

    private ClothingItemDAO clothingItemDAO;
    private Integer testItemID;

    /**
     * Creates a ClothingItemDAO before each test.
     */
    @BeforeEach
    void setUp() {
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
     * Tests that all clothing items can be retrieved.
     */
    @Test
    void getAllClothingItemsReturnsClothingItems()
            throws Exception {
        List<ClothingItem> clothingItems =
                clothingItemDAO.getAllClothingItems();

        assertNotNull(clothingItems);
        assertFalse(clothingItems.isEmpty());
    }

    /**
     * Tests retrieving a clothing item by its ID.
     */
    @Test
    void getClothingItemByIDReturnsClothingItem()
            throws Exception {
        ClothingItem clothingItem =
                clothingItemDAO.getClothingItemByID(1);

        assertNotNull(clothingItem);
        assertEquals(1, clothingItem.getItemID());
        assertEquals(1, clothingItem.getCategoryID());
        assertEquals("Brand A", clothingItem.getBrand());
        assertEquals("S", clothingItem.getSize());
        assertEquals("Excellent", clothingItem.getCondition());
    }

    /**
     * Tests that a nonexistent clothing item returns null.
     */
    @Test
    void getClothingItemByIDReturnsNullWhenNotFound()
            throws Exception {
        ClothingItem clothingItem =
                clothingItemDAO.getClothingItemByID(9999999);

        assertNull(clothingItem);
    }

    /**
     * Tests retrieving clothing items by category.
     */
    @Test
    void getClothingItemsByCategoryIDReturnsClothingItems()
            throws Exception {
        List<ClothingItem> clothingItems =
                clothingItemDAO.getClothingItemsByCategoryID(1);

        assertNotNull(clothingItems);
        assertFalse(clothingItems.isEmpty());

        for (ClothingItem clothingItem : clothingItems) {
            assertEquals(1, clothingItem.getCategoryID());
        }
    }

    /**
     * Tests that a nonexistent category returns an empty list.
     */
    @Test
    void getClothingItemsByCategoryIDReturnsEmptyWhenNotFound()
            throws Exception {
        List<ClothingItem> clothingItems =
                clothingItemDAO.getClothingItemsByCategoryID(9999999);

        assertTrue(clothingItems.isEmpty());
    }

    /**
     * Tests the category reference check.
     */
    @Test
    void hasClothingItemsByCategoryIDReturnsTrueWhenReferenced()
            throws Exception {
        assertTrue(clothingItemDAO.hasClothingItemsByCategoryID(1));
    }

    /**
     * Tests that an unused category has no clothing-item references.
     */
    @Test
    void hasClothingItemsByCategoryIDReturnsFalseWhenNotReferenced()
            throws Exception {
        assertFalse(
                clothingItemDAO.hasClothingItemsByCategoryID(9999999)
        );
    }

    /**
     * Tests inserting a clothing item and assigning its generated ID.
     */
    @Test
    void addClothingItemAddsClothingItem() throws Exception {
        ClothingItem clothingItem = new ClothingItem(
                0,
                1,
                "Temporary Brand",
                "M",
                "Excellent"
        );

        clothingItemDAO.addClothingItem(clothingItem);
        testItemID = clothingItem.getItemID();

        assertTrue(testItemID > 0);

        ClothingItem savedClothingItem =
                clothingItemDAO.getClothingItemByID(testItemID);

        assertNotNull(savedClothingItem);
        assertEquals(clothingItem.getCategoryID(),
                savedClothingItem.getCategoryID());
        assertEquals(clothingItem.getBrand(),
                savedClothingItem.getBrand());
        assertEquals(clothingItem.getSize(),
                savedClothingItem.getSize());
        assertEquals(clothingItem.getCondition(),
                savedClothingItem.getCondition());
    }

    /**
     * Tests updating a clothing item.
     */
    @Test
    void updateClothingItemUpdatesClothingItem() throws Exception {
        ClothingItem clothingItem = new ClothingItem(
                0,
                1,
                "Temporary Brand",
                "M",
                "Good"
        );

        clothingItemDAO.addClothingItem(clothingItem);
        testItemID = clothingItem.getItemID();

        clothingItem.setBrand("Updated Brand");
        clothingItem.setCondition("Excellent");
        clothingItemDAO.updateClothingItem(clothingItem);

        ClothingItem updatedClothingItem =
                clothingItemDAO.getClothingItemByID(testItemID);

        assertNotNull(updatedClothingItem);
        assertEquals("Updated Brand", updatedClothingItem.getBrand());
        assertEquals("Excellent", updatedClothingItem.getCondition());
    }

    /**
     * Tests deleting a clothing item.
     */
    @Test
    void deleteClothingItemDeletesClothingItem() throws Exception {
        ClothingItem clothingItem = new ClothingItem(
                0,
                1,
                "Temporary Brand",
                "M",
                "Good"
        );

        clothingItemDAO.addClothingItem(clothingItem);
        testItemID = clothingItem.getItemID();

        clothingItemDAO.deleteClothingItem(testItemID);

        assertNull(clothingItemDAO.getClothingItemByID(testItemID));
    }
}
