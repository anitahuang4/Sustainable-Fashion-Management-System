package com.sustainablefashion.service;

import com.sustainablefashion.dao.UserDAO;
import com.sustainablefashion.model.User;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;

public class UserService {

    private final UserDAO userDAO;

    public UserService() {
        this.userDAO = new UserDAO();
    }

    /**
     * Creates a user after validating the user information.
     *
     * @param user the user to create
     * @throws IllegalArgumentException if the user information is invalid
     * @throws SQLException if a database error occurs
     */
    public void createUser(User user) throws SQLException {
        validateUser(user);
        trimTextFields(user);
        userDAO.addUser(user);
    }

    /**
     * Retrieves a user by ID.
     *
     * @param userID the ID of the user
     * @return the matching user, or null if no user is found
     * @throws SQLException if a database error occurs
     */
    public User getUserByID(int userID) throws SQLException {
        return userDAO.getUserByID(userID);
    }

    /**
     * Retrieves a user by email address.
     *
     * @param email the email address to search for
     * @return the matching user, or null if no user is found
     * @throws SQLException if a database error occurs
     */
    public User getUserByEmail(String email) throws SQLException {
        if (isBlank(email)) {
            throw new IllegalArgumentException("Email is required.");
        }

        return userDAO.getUserByEmail(email.trim());
    }

    /**
     * Retrieves all users.
     *
     * @return all users, or an empty list if none exist
     * @throws SQLException if a database error occurs
     */
    public List<User> getAllUsers() throws SQLException {
        return userDAO.getAllUsers();
    }

    /**
     * Updates an existing user after validating the new information.
     *
     * @param user the user containing updated information
     * @throws IllegalArgumentException if the user does not exist or the
     *                                  information is invalid
     * @throws SQLException if a database error occurs
     */
    public void updateUser(User user) throws SQLException {
        validateUser(user);

        User existingUser = userDAO.getUserByID(user.getUserID());
        if (existingUser == null) {
            throw new IllegalArgumentException("This user does not exist.");
        }

        trimTextFields(user);
        userDAO.updateUser(user);
    }

    /**
     * Deletes a user only when no other records reference the user.
     *
     * @param userID the ID of the user to delete
     * @throws IllegalArgumentException if the user does not exist
     * @throws IllegalStateException if another record references the user
     * @throws SQLException if a database error occurs
     */
    public void deleteUser(int userID) throws SQLException {
        User existingUser = userDAO.getUserByID(userID);
        if (existingUser == null) {
            throw new IllegalArgumentException("This user does not exist.");
        }

        if (userDAO.hasUserReferences(userID)) {
            throw new IllegalStateException("This user cannot be deleted because other records "
                            + "still reference the user.");
        }

        try {
            userDAO.deleteUser(userID);
        } catch (SQLIntegrityConstraintViolationException exception) {
            // Protects against a related record being created after the pre-check.
            throw new IllegalStateException("This user cannot be deleted because other records "
                            + "still reference the user.", exception);
        }
    }

    private void validateUser(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User is required.");
        }

        if (isBlank(user.getName())) {
            throw new IllegalArgumentException("Name is required.");
        }

        if (isBlank(user.getEmail())) {
            throw new IllegalArgumentException("Email is required.");
        }

        if (!"CUSTOMER".equals(user.getRole())
                && !"SELLER".equals(user.getRole())
                && !"RENTER".equals(user.getRole())
                && !"ADMIN".equals(user.getRole())) {
            throw new IllegalArgumentException("Invalid user role.");
        }
    }

    private void trimTextFields(User user) {
        user.setName(user.getName().trim());
        user.setEmail(user.getEmail().trim());
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
