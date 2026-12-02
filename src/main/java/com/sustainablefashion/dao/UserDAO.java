package com.sustainablefashion.dao;

import com.sustainablefashion.database.DatabaseConnection;
import com.sustainablefashion.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    /**
     * Adds a user to the database and assigns its generated ID.
     *
     * @param user the user to add
     * @throws SQLException if a database error occurs
     */
    public void addUser(User user) throws SQLException {
        String sql = """
            INSERT INTO Users (Name, Email, Role)
            VALUES (?, ?, ?)
        """;

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)
        ) {
            pstmt.setString(1, user.getName());
            pstmt.setString(2, user.getEmail());
            pstmt.setString(3, user.getRole());
            pstmt.executeUpdate();

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    user.setUserID(generatedKeys.getInt(1));
                }
            }
        }
    }

    /**
     * Retrieves a user by ID.
     *
     * @param userID the ID of the user
     * @return the matching user, or null if no user is found
     * @throws SQLException if a database error occurs
     */
    public User getUserByID(int userID) throws SQLException {
        String sql = """
            SELECT UserID, Name, Email, Role
            FROM Users
            WHERE UserID = ?
        """;

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setInt(1, userID);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }

        return null;
    }

    /**
     * Retrieves a user by email address.
     *
     * @param email the email address to search for
     * @return the matching user, or null if no user is found
     * @throws SQLException if a database error occurs
     */
    public User getUserByEmail(String email) throws SQLException {
        String sql = """
            SELECT UserID, Name, Email, Role
            FROM Users
            WHERE Email = ?
        """;

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setString(1, email);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }

        return null;
    }

    /**
     * Retrieves all users.
     *
     * @return all users, or an empty list if none exist
     * @throws SQLException if a database error occurs
     */
    public List<User> getAllUsers() throws SQLException {
        String sql = """
            SELECT UserID, Name, Email, Role
            FROM Users
            ORDER BY UserID
        """;

        List<User> users = new ArrayList<>();

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery()
        ) {
            while (rs.next()) {
                users.add(mapRow(rs));
            }
        }

        return users;
    }

    /**
     * Checks whether another table references a user.
     *
     * @param userID the ID of the user to check
     * @return true if listings, orders, rentals, or reviews reference the user
     * @throws SQLException if a database error occurs
     */
    public boolean hasUserReferences(int userID) throws SQLException {
        String sql = """
            SELECT 1 FROM Listings WHERE SellerID = ?
            UNION ALL
            SELECT 1 FROM Orders WHERE BuyerID = ?
            UNION ALL
            SELECT 1 FROM Rentals WHERE RenterID = ?
            UNION ALL
            SELECT 1 FROM Reviews WHERE UserID = ?
            LIMIT 1
        """;

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setInt(1, userID);
            pstmt.setInt(2, userID);
            pstmt.setInt(3, userID);
            pstmt.setInt(4, userID);

            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Updates an existing user.
     *
     * @param user the user containing updated values
     * @throws SQLException if a database error occurs
     */
    public void updateUser(User user) throws SQLException {
        String sql = """
            UPDATE Users
            SET Name = ?, Email = ?, Role = ?
            WHERE UserID = ?
        """;

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setString(1, user.getName());
            pstmt.setString(2, user.getEmail());
            pstmt.setString(3, user.getRole());
            pstmt.setInt(4, user.getUserID());
            pstmt.executeUpdate();
        }
    }

    /**
     * Deletes a user by ID.
     *
     * @param userID the ID of the user to delete
     * @throws SQLException if a database error occurs
     */
    public void deleteUser(int userID) throws SQLException {
        String sql = """
            DELETE FROM Users
            WHERE UserID = ?
        """;

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setInt(1, userID);
            pstmt.executeUpdate();
        }
    }

    private User mapRow(ResultSet rs) throws SQLException {
        return new User(
                rs.getInt("UserID"),
                rs.getString("Name"),
                rs.getString("Email"),
                rs.getString("Role")
        );
    }
}
