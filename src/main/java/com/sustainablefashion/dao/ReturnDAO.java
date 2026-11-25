package com.sustainablefashion.dao;

import com.sustainablefashion.database.DatabaseConnection;
import com.sustainablefashion.model.ReturnRecord;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for SQL operations on the Returns table.
 */
public class ReturnDAO {

    /**
     * Inserts a new return record.
     *
     * @param returnRecord the return record to insert
     * @throws SQLException if a database error occurs
     */
    public void addReturn(ReturnRecord returnRecord)
            throws SQLException {

        String sql = """
                INSERT INTO Returns
                    (RentalID, ReturnDate, ReturnCondition)
                VALUES (?, ?, ?)
                """;

        try (
                Connection connection =
                        DatabaseConnection.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(
                                sql,
                                Statement.RETURN_GENERATED_KEYS
                        )
        ) {
            statement.setInt(1, returnRecord.getRentalID());
            statement.setDate(2, returnRecord.getReturnDate());
            statement.setString(
                    3,
                    returnRecord.getReturnCondition()
            );

            statement.executeUpdate();

            // Stores the generated ReturnID.
            try (ResultSet generatedKeys =
                         statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    returnRecord.setReturnID(
                            generatedKeys.getInt(1)
                    );
                }
            }
        }
    }

    /**
     * Retrieves a return record by its ID.
     *
     * @param returnID the ID of the return
     * @return the matching return record, or null if not found
     * @throws SQLException if a database error occurs
     */
    public ReturnRecord getReturnByID(int returnID)
            throws SQLException {

        String sql = """
                SELECT ReturnID, RentalID, ReturnDate, ReturnCondition
                FROM Returns
                WHERE ReturnID = ?
                """;

        try (
                Connection connection =
                        DatabaseConnection.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {
            statement.setInt(1, returnID);

            try (ResultSet resultSet =
                         statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapRow(resultSet);
                }
            }
        }

        return null;
    }

    /**
     * Retrieves the return record associated with a rental.
     *
     * @param rentalID the rental ID
     * @return the matching return record, or null if not found
     * @throws SQLException if a database error occurs
     */
    public ReturnRecord getReturnByRentalID(int rentalID)
            throws SQLException {

        String sql = """
                SELECT ReturnID, RentalID, ReturnDate, ReturnCondition
                FROM Returns
                WHERE RentalID = ?
                """;

        try (
                Connection connection =
                        DatabaseConnection.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {
            statement.setInt(1, rentalID);

            try (ResultSet resultSet =
                         statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapRow(resultSet);
                }
            }
        }

        return null;
    }

    /**
     * Retrieves all return records.
     *
     * @return a list of all returns
     * @throws SQLException if a database error occurs
     */
    public List<ReturnRecord> getAllReturns()
            throws SQLException {

        String sql = """
                SELECT ReturnID, RentalID, ReturnDate, ReturnCondition
                FROM Returns
                ORDER BY ReturnID
                """;

        List<ReturnRecord> returns = new ArrayList<>();

        try (
                Connection connection =
                        DatabaseConnection.getConnection();
                Statement statement =
                        connection.createStatement();
                ResultSet resultSet =
                        statement.executeQuery(sql)
        ) {
            while (resultSet.next()) {
                returns.add(mapRow(resultSet));
            }
        }

        return returns;
    }

    /**
     * Converts a database row into a ReturnRecord object.
     *
     * @param resultSet the result set containing a return row
     * @return a ReturnRecord object
     * @throws SQLException if a column cannot be read
     */
    private ReturnRecord mapRow(ResultSet resultSet)
            throws SQLException {

        return new ReturnRecord(
                resultSet.getInt("ReturnID"),
                resultSet.getInt("RentalID"),
                resultSet.getDate("ReturnDate"),
                resultSet.getString("ReturnCondition")
        );
    }
}
