package com.sustainablefashion.dao;

import com.sustainablefashion.database.DatabaseConnection;
import com.sustainablefashion.model.Rental;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for performing SQL operations on the Rentals table.
 */
public class RentalDAO {

    /**
     * Inserts a new rental into the database.
     *
     * @param rental the rental to insert
     * @throws SQLException if a database error occurs
     */
    public void addRental(Rental rental) throws SQLException {
        String sql = """
                INSERT INTO Rentals
                    (ListingID, RenterID, StartDate, DueDate,
                     RentalStatus, LateFee)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(
                        sql,
                        Statement.RETURN_GENERATED_KEYS
                )
        ) {
            // Sets the values for the INSERT statement.
            statement.setInt(1, rental.getListingID());
            statement.setInt(2, rental.getRenterID());
            statement.setDate(3, rental.getStartDate());
            statement.setDate(4, rental.getDueDate());
            statement.setString(5, rental.getRentalStatus());
            statement.setBigDecimal(6, rental.getLateFee());

            statement.executeUpdate();

            // Stores the automatically generated RentalID.
            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    rental.setRentalID(generatedKeys.getInt(1));
                }
            }
        }
    }

    /**
     * Retrieves a rental using its primary key.
     *
     * @param rentalID the ID of the rental
     * @return the matching rental, or null if it does not exist
     * @throws SQLException if a database error occurs
     */
    public Rental getRentalByID(int rentalID) throws SQLException {
        String sql = """
                SELECT RentalID, ListingID, RenterID, StartDate,
                       DueDate, RentalStatus, LateFee
                FROM Rentals
                WHERE RentalID = ?
                """;

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setInt(1, rentalID);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapRow(resultSet);
                }
            }
        }

        return null;
    }

    /**
     * Retrieves all rentals from the database.
     *
     * @return a list of all rentals
     * @throws SQLException if a database error occurs
     */
    public List<Rental> getAllRentals() throws SQLException {
        String sql = """
                SELECT RentalID, ListingID, RenterID, StartDate,
                       DueDate, RentalStatus, LateFee
                FROM Rentals
                ORDER BY RentalID
                """;

        List<Rental> rentals = new ArrayList<>();

        try (
                Connection connection = DatabaseConnection.getConnection();
                Statement statement = connection.createStatement();
                ResultSet resultSet = statement.executeQuery(sql)
        ) {
            // Converts each database row into a Rental object.
            while (resultSet.next()) {
                rentals.add(mapRow(resultSet));
            }
        }

        return rentals;
    }

    /**
     * Retrieves all rentals belonging to a specific renter.
     *
     * @param renterID the ID of the renter
     * @return a list of the renter's rentals
     * @throws SQLException if a database error occurs
     */
    public List<Rental> getRentalsByRenterID(int renterID)
            throws SQLException {

        String sql = """
                SELECT RentalID, ListingID, RenterID, StartDate,
                       DueDate, RentalStatus, LateFee
                FROM Rentals
                WHERE RenterID = ?
                ORDER BY RentalID
                """;

        List<Rental> rentals = new ArrayList<>();

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setInt(1, renterID);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    rentals.add(mapRow(resultSet));
                }
            }
        }

        return rentals;
    }

    /**
     * Finds an active or overdue rental for a listing.
     *
     * @param listingID the ID of the listing
     * @return the active rental, or null if none exists
     * @throws SQLException if a database error occurs
     */
    public Rental getActiveRentalByListingID(int listingID)
            throws SQLException {

        String sql = """
                SELECT RentalID, ListingID, RenterID, StartDate,
                       DueDate, RentalStatus, LateFee
                FROM Rentals
                WHERE ListingID = ?
                  AND RentalStatus IN ('ACTIVE', 'OVERDUE')
                """;

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setInt(1, listingID);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapRow(resultSet);
                }
            }
        }

        return null;
    }

    /**
     * Updates an existing rental.
     *
     * @param rental the rental containing updated information
     * @throws SQLException if a database error occurs
     */
    public void updateRental(Rental rental) throws SQLException {
        String sql = """
                UPDATE Rentals
                SET ListingID = ?, RenterID = ?, StartDate = ?,
                    DueDate = ?, RentalStatus = ?, LateFee = ?
                WHERE RentalID = ?
                """;

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            // Sets the updated rental values.
            statement.setInt(1, rental.getListingID());
            statement.setInt(2, rental.getRenterID());
            statement.setDate(3, rental.getStartDate());
            statement.setDate(4, rental.getDueDate());
            statement.setString(5, rental.getRentalStatus());
            statement.setBigDecimal(6, rental.getLateFee());
            statement.setInt(7, rental.getRentalID());

            statement.executeUpdate();
        }
    }

    /**
     * Deletes a rental using its primary key.
     *
     * @param rentalID the ID of the rental to delete
     * @throws SQLException if a database error occurs
     */
    public void deleteRental(int rentalID) throws SQLException {
        String sql = """
                DELETE FROM Rentals
                WHERE RentalID = ?
                """;

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setInt(1, rentalID);
            statement.executeUpdate();
        }
    }

    /**
     * Converts a database row into a Rental object.
     *
     * @param resultSet the result set containing a rental row
     * @return a Rental object
     * @throws SQLException if a column cannot be read
     */
    private Rental mapRow(ResultSet resultSet) throws SQLException {
        return new Rental(
                resultSet.getInt("RentalID"),
                resultSet.getInt("ListingID"),
                resultSet.getInt("RenterID"),
                resultSet.getDate("StartDate"),
                resultSet.getDate("DueDate"),
                resultSet.getString("RentalStatus"),
                resultSet.getBigDecimal("LateFee")
        );
    }
}
