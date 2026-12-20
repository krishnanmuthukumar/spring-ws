package org.krish.learn.servlet;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Performs transfer reads and writes within a single database transaction. */
@org.springframework.stereotype.Repository
public class AccountTransferRepository implements AccountTransferRepo{
    private static final Logger LOGGER = Logger.getLogger(AccountTransferRepository.class.getName());

    private static final String ACCOUNT_BALANCE_SQL = "SELECT balance FROM accounts WHERE account_id = ?";
    private static final String LOCK_ACCOUNT_SQL =
            "SELECT customer_id, balance FROM accounts WHERE account_id = ? FOR UPDATE";
    private static final String UPDATE_BALANCE_SQL = "UPDATE accounts SET balance = ? WHERE account_id = ?";

    @Override
    public Long getAccountBalance(long accountId) throws IllegalStateException, SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(ACCOUNT_BALANCE_SQL)) {
            statement.setLong(1, accountId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? resultSet.getLong("balance") : null;
            }
        }
    }

    @Override
    public boolean transferFunds(long customerId, long fromAccountId, long toAccountId, long amount,
            String failAfterDebit) throws IllegalStateException, SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                // Lock both rows in account-ID order to reduce deadlocks for opposite transfers.
                long firstId = Math.min(fromAccountId, toAccountId);
                long secondId = Math.max(fromAccountId, toAccountId);
                AccountState firstAccount = findAccount(connection, firstId);
                AccountState secondAccount = findAccount(connection, secondId);
                if (firstAccount == null || secondAccount == null) {
                    throw new SQLException("One or both accounts not found for transfer.");
                }

                AccountState source = fromAccountId == firstId ? firstAccount : secondAccount;
                AccountState destination = toAccountId == firstId ? firstAccount : secondAccount;
                if (source.customerId() != customerId) {
                    throw new IllegalArgumentException("Source account does not belong to the customer.");
                }
                if (source.balance() < amount) {
                    throw new SQLException("Account balance is not sufficient to initiate transfer.");
                }

                final long updatedDestinationBalance;
                try {
                    updatedDestinationBalance = Math.addExact(destination.balance(), amount);
                } catch (ArithmeticException e) {
                    throw new SQLException("Destination account balance would overflow.", e);
                }
                long updatedSourceBalance = source.balance() - amount;

                updateBalance(connection, updatedSourceBalance, fromAccountId);
                if (Boolean.parseBoolean(failAfterDebit)) {
                    throw new SQLException("Failure injection requested after debit.");
                }
                updateBalance(connection, updatedDestinationBalance, toAccountId);
                connection.commit();
                return true;
            } catch (SQLException | RuntimeException e) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    e.addSuppressed(rollbackException);
                    LOGGER.log(Level.SEVERE, "Failed to rollback transfer transaction", rollbackException);
                }
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    private static AccountState findAccount(Connection connection, long accountId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(LOCK_ACCOUNT_SQL)) {
            statement.setLong(1, accountId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next()
                        ? new AccountState(resultSet.getLong("customer_id"), resultSet.getLong("balance"))
                        : null;
            }
        }
    }

    private static void updateBalance(Connection connection, long balance, long accountId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(UPDATE_BALANCE_SQL)) {
            statement.setLong(1, balance);
            statement.setLong(2, accountId);
            if (statement.executeUpdate() != 1) {
                throw new SQLException("Expected exactly one account balance to be updated.");
            }
        }
    }

    private record AccountState(long customerId, long balance) { }
}
