package com.sustainablefashion.service;

import com.sustainablefashion.dao.UserDAO;
import com.sustainablefashion.model.User;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the business rules provided by UserService.
 */
public class UserServiceTest {

    private UserService userService;
    private UserDAO userDAO;
    private Integer testUserID;

    /**
     * Creates the service and DAO before each test.
     */
    @BeforeEach
    void setUp() {
        userService = new UserService();
        userDAO = new UserDAO();
        testUserID = null;
    }

    /**
     * Deletes the temporary user after each test.
     */
    @AfterEach
    void tearDown() throws Exception {
        if (testUserID != null) {
            User user = userDAO.getUserByID(testUserID);

            if (user != null) {
                userDAO.deleteUser(testUserID);
            }
        }
    }

    /**
     * Tests that null users are rejected.
     */
    @Test
    void createUserRejectsNullUser() {
        assertThrows(
                IllegalArgumentException.class,
                () -> userService.createUser(null)
        );
    }

    /**
     * Tests that blank names are rejected.
     */
    @Test
    void createUserRejectsBlankName() {
        User user = new User(
                0,
                "   ",
                "temporary-" + System.nanoTime() + "@example.com"
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> userService.createUser(user)
        );
    }

    /**
     * Tests that blank emails are rejected.
     */
    @Test
    void createUserRejectsBlankEmail() {
        User user = new User(
                0,
                "Temporary User",
                "   "
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> userService.createUser(user)
        );
    }

    /**
     * Tests that a valid user can be created.
     */
    @Test
    void createUserAcceptsValidUser() throws Exception {
        User user = new User(
                0,
                "Temporary User",
                "temporary-" + System.nanoTime() + "@example.com"
        );

        userService.createUser(user);
        testUserID = user.getUserID();

        assertTrue(testUserID > 0);
    }

    /**
     * Tests that updating a nonexistent user is rejected.
     */
    @Test
    void updateUserRejectsNonexistentUser() {
        User user = new User(
                9999999,
                "Updated User",
                "updated-" + System.nanoTime() + "@example.com"
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> userService.updateUser(user)
        );
    }

    /**
     * Tests updating a valid user.
     */
    @Test
    void updateUserUpdatesUser() throws Exception {
        User user = new User(
                0,
                "Temporary User",
                "temporary-" + System.nanoTime() + "@example.com"
        );

        userService.createUser(user);
        testUserID = user.getUserID();

        user.setName("Updated User");
        user.setEmail("updated-" + System.nanoTime() + "@example.com");
        userService.updateUser(user);

        User updatedUser = userDAO.getUserByID(testUserID);

        assertNotNull(updatedUser);
        assertEquals("Updated User", updatedUser.getName());
        assertEquals(user.getEmail(), updatedUser.getEmail());
    }

    /**
     * Tests that deleting a nonexistent user is rejected.
     */
    @Test
    void deleteUserRejectsNonexistentUser() {
        assertThrows(
                IllegalArgumentException.class,
                () -> userService.deleteUser(9999999)
        );
    }

    /**
     * Tests that a user referenced by other records cannot be deleted.
     */
    @Test
    void deleteUserRejectsReferencedUser() {
        assertThrows(
                IllegalStateException.class,
                () -> userService.deleteUser(1)
        );
    }

    /**
     * Tests that an unreferenced user can be deleted.
     */
    @Test
    void deleteUserDeletesUnreferencedUser() throws Exception {
        User user = new User(
                0,
                "Temporary User",
                "temporary-" + System.nanoTime() + "@example.com"
        );

        userService.createUser(user);
        testUserID = user.getUserID();

        userService.deleteUser(testUserID);

        assertNull(userDAO.getUserByID(testUserID));
    }
}
