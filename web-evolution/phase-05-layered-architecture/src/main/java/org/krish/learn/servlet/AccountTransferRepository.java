package org.krish.learn.servlet;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.util.logging.Level;
import java.util.logging.Logger;

public class AccountTransferRepository {

    private static final Logger LOGGER = Logger.getLogger(AccountTransferRepository.class.getName());

    private static final String ACCOUNT_BALANCE_SQL = "SELECT balance FROM accounts WHERE account_id = ?";
    private static final String UPDATE_BALANCE_SQL = "UPDATE accounts SET balance = ? WHERE account_id = ?";

    public Long getAccountBalance(long accountId) throws IllegalStateException, SQLException {

        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(ACCOUNT_BALANCE_SQL)) {
            statement.setLong(1, accountId);
            try (var resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getLong("balance");
                }
                return null;
            }
        }
    }

    public boolean transferFunds(long fromAccountId, long toAccountId, long amount)
            throws IllegalStateException, SQLException {

        if (fromAccountId <= 0 || toAccountId <= 0) {
           throw new IllegalArgumentException("Account IDs must be greater than zero.");
        }
        if (fromAccountId == toAccountId) {
            throw new IllegalArgumentException("Source and destination accounts must be different.");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Transfer amount must be greater than zero.");
        }

        try (Connection connection = DatabaseConnection.getConnection()) {
            try {
                connection.setAutoCommit(false);
                Long fromAccountBalance = findBalance(connection, fromAccountId);
                Long toAccountBalance = findBalance(connection, toAccountId);

                if (fromAccountBalance == null || toAccountBalance == null) {
                    connection.rollback();
                    throw new SQLException("One or both accounts not found for transfer.");
                } else if (fromAccountBalance < amount) {
                    connection.rollback();
                    throw new SQLException("Account balance is not sufficient to initiate transfer.");
                } else {
                    long updatedToAccountBalance = Math.addExact(toAccountBalance, amount);
                    long updatedFromAccountBalance = fromAccountBalance - amount;

                    try (PreparedStatement statement = connection.prepareStatement(UPDATE_BALANCE_SQL)) {
                        updateBalance(statement, updatedFromAccountBalance, fromAccountId);
                        // if (Boolean.parseBoolean(request.getParameter("failAfterDebit"))) {
                        // throw new SQLException("Failure injection requested after debit.");
                        // }
                        updateBalance(statement, updatedToAccountBalance, toAccountId);
                        connection.commit();
                        return true;
                    }
                }
            } catch (SQLException e) {
                try{
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    e.addSuppressed(rollbackException);
                    LOGGER.log(Level.SEVERE, "Failed to rollback transaction", rollbackException);
                }
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    

    private static void updateBalance(PreparedStatement statement, long balance, long accountId)
            throws SQLException {
        statement.setLong(1, balance);
        statement.setLong(2, accountId);
        if (statement.executeUpdate() != 1) {
            throw new SQLException("Expected exactly one account balance to be updated.");
        }
    }

    

    private static Long findBalance(Connection connection, long accountId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(ACCOUNT_BALANCE_SQL)) {
            statement.setLong(1, accountId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getLong("balance") : null;
            }
        }
    }
}
