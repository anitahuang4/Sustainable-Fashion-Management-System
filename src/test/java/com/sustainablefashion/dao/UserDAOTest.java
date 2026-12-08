package com.sustainablefashion.dao;

import com.sustainablefashion.model.User;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the database operations provided by UserDAO.
 */
public class UserDAOTest {

    private UserDAO userDAO;
    private Integer testUserID;

    /**
     * Creates a UserDAO before each test.
     */
    @BeforeEach
    void setUp() {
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
     * Tests that all users can be retrieved.
     */
    @Test
    void getAllUsersReturnsUsers() throws Exception {
        List<User> users = userDAO.getAllUsers();

        assertNotNull(users);
        assertFalse(users.isEmpty());
    }

    /**
     * Tests retrieving a user by ID.
     */
    @Test
    void getUserByIDReturnsUser() throws Exception {
        User user = userDAO.getUserByID(1);

        assertNotNull(user);
        assertEquals(1, user.getUserID());
        assertEquals("User One", user.getName());
        assertEquals("user1@example.com", user.getEmail());
    }

    /**
     * Tests retrieving a user by email.
     */
    @Test
    void getUserByEmailReturnsUser() throws Exception {
        User user = userDAO.getUserByEmail("user1@example.com");

        assertNotNull(user);
        assertEquals(1, user.getUserID());
        assertEquals("User One", user.getName());
    }

    /**
     * Tests that a nonexistent user ID returns null.
     */
    @Test
    void getUserByIDReturnsNullWhenNotFound() throws Exception {
        User user = userDAO.getUserByID(9999999);

        assertNull(user);
    }

    /**
     * Tests that a nonexistent email returns null.
     */
    @Test
    void getUserByEmailReturnsNullWhenNotFound() throws Exception {
        User user = userDAO.getUserByEmail(
                "missing-" + System.nanoTime() + "@example.com"
        );

        assertNull(user);
    }

    /**
     * Tests inserting a user and assigning its generated ID.
     */
    @Test
    void addUserAddsUser() throws Exception {
        User user = new User(
                0,
                "Temporary User",
                "temporary-" + System.nanoTime() + "@example.com"
        );

        userDAO.addUser(user);
        testUserID = user.getUserID();

        assertTrue(testUserID > 0);

        User savedUser = userDAO.getUserByID(testUserID);

        assertNotNull(savedUser);
        assertEquals(user.getName(), savedUser.getName());
        assertEquals(user.getEmail(), savedUser.getEmail());
    }

    /**
     * Tests that a user can be updated.
     */
    @Test
    void updateUserUpdatesUser() throws Exception {
        User user = new User(
                0,
                "Temporary User",
                "temporary-" + System.nanoTime() + "@example.com"
        );

        userDAO.addUser(user);
        testUserID = user.getUserID();

        user.setName("Updated User");
        user.setEmail("updated-" + System.nanoTime() + "@example.com");
        userDAO.updateUser(user);

        User updatedUser = userDAO.getUserByID(testUserID);

        assertNotNull(updatedUser);
        assertEquals("Updated User", updatedUser.getName());
        assertEquals(user.getEmail(), updatedUser.getEmail());
    }

    /**
     * Tests that references to a seeded user are detected.
     */
    @Test
    void hasUserReferencesReturnsTrueWhenReferenced() throws Exception {
        assertTrue(userDAO.hasUserReferences(1));
    }

    /**
     * Tests that an unused temporary user has no references.
     */
    @Test
    void hasUserReferencesReturnsFalseWhenNotReferenced()
            throws Exception {
        User user = new User(
                0,
                "Temporary User",
                "temporary-" + System.nanoTime() + "@example.com"
        );

        userDAO.addUser(user);
        testUserID = user.getUserID();

        assertFalse(userDAO.hasUserReferences(testUserID));
    }

    /**
     * Tests deleting a user.
     */
    @Test
    void deleteUserDeletesUser() throws Exception {
        User user = new User(
                0,
                "Temporary User",
                "temporary-" + System.nanoTime() + "@example.com"
        );

        userDAO.addUser(user);
        testUserID = user.getUserID();

        userDAO.deleteUser(testUserID);

        assertNull(userDAO.getUserByID(testUserID));
    }
}
