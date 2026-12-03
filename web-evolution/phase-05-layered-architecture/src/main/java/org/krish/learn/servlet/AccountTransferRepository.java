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

    public boolean transferFunds(long fromAccountBalance, long toAccountBalance, long fromAccountId, long toAccountId,
            String failAfterDebit)
            throws IllegalStateException, SQLException {

        try (Connection connection = DatabaseConnection.getConnection()) {
            try {
                connection.setAutoCommit(false);
                try (PreparedStatement statement = connection.prepareStatement(UPDATE_BALANCE_SQL)) {
                    updateBalance(connection, fromAccountBalance, fromAccountId);
                    if (Boolean.parseBoolean(failAfterDebit)) {
                        throw new SQLException("Failure injection requested after debit.");
                    }
                    updateBalance(toAccountBalance, toAccountId);
                    connection.commit();
                    return true;
                }
            } catch (SQLException e) {
                try {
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

    private boolean updateBalance(Connection connection, long balance, long accountId)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(UPDATE_BALANCE_SQL)) {
            statement.setLong(1, balance);
            statement.setLong(2, accountId);
            int result = statement.executeUpdate();
            if (result == 1) {
                return true;
            } else {
                throw new SQLException("Expected exactly one account balance to be updated.");
            }
        }
    }

    public Long findBalance(long accountId) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            try (PreparedStatement statement = connection.prepareStatement(ACCOUNT_BALANCE_SQL)) {
                statement.setLong(1, accountId);
                try (ResultSet result = statement.executeQuery()) {
                    return result.next() ? result.getLong("balance") : null;
                }
            }
        }

    }
}
