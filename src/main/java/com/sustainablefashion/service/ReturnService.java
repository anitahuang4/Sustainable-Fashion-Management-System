package com.sustainablefashion.service;

import com.sustainablefashion.dao.ReturnDAO;
import com.sustainablefashion.dao.RentalDAO;
import com.sustainablefashion.model.Rental;
import com.sustainablefashion.model.ReturnRecord;

import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Service layer for validating and processing rental returns.
 */
public class ReturnService {

    private final ReturnDAO returnDAO;
    private final RentalDAO rentalDAO;
    private final RentalService rentalService;

    /**
     * Creates a ReturnService with the required DAO objects.
     */
    public ReturnService() {
        returnDAO = new ReturnDAO();
        rentalDAO = new RentalDAO();
        rentalService = new RentalService();
    }

    /**
     * Processes a rental return and updates the rental status.
     *
     * @param returnRecord the return information
     * @throws IllegalArgumentException if the return data is invalid
     * @throws IllegalStateException if the rental was already returned
     * @throws SQLException if a database error occurs
     */
    public void processReturn(ReturnRecord returnRecord)
            throws SQLException {

        if (returnRecord.getRentalID() <= 0) {
            throw new IllegalArgumentException(
                    "Rental ID is required."
            );
        }

        if (returnRecord.getReturnDate() == null) {
            returnRecord.setReturnDate(
                    Date.valueOf(LocalDate.now())
            );
        }

        if (returnRecord.getReturnCondition() == null
                || returnRecord.getReturnCondition()
                .trim()
                .isEmpty()) {
            throw new IllegalArgumentException(
                    "Return condition is required."
            );
        }

        Rental rental = rentalDAO.getRentalByID(
                returnRecord.getRentalID()
        );

        if (rental == null) {
            throw new IllegalArgumentException(
                    "The selected rental does not exist."
            );
        }

        ReturnRecord existingReturn =
                returnDAO.getReturnByRentalID(
                        returnRecord.getRentalID()
                );

        if (existingReturn != null) {
            throw new IllegalStateException(
                    "This rental has already been returned."
            );
        }

        // Saves the return record.
        returnDAO.addReturn(returnRecord);

        // Updates the related rental status.
        rentalService.markRentalReturned(
                returnRecord.getRentalID()
        );
    }

    /**
     * Retrieves all return records.
     *
     * @return a list of all returns
     * @throws SQLException if a database error occurs
     */
    public List<ReturnRecord> getAllReturns()
            throws SQLException {
        return returnDAO.getAllReturns();
    }

    /**
     * Retrieves a return record by ID.
     *
     * @param returnID the return ID
     * @return the matching return record, or null if not found
     * @throws SQLException if a database error occurs
     */
    public ReturnRecord getReturnByID(int returnID)
            throws SQLException {
        return returnDAO.getReturnByID(returnID);
    }
}
