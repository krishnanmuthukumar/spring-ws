package org.krish.learn.servlet;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class AccountServletCP extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(AccountServletCP.class.getName());
    private static final String ACCOUNT_BALANCE_SQL =
            "SELECT balance FROM accounts WHERE account_id = ?";
    private static final String UPDATE_BALANCE_SQL =
            "UPDATE accounts SET balance = ? WHERE account_id = ?";

    /**
     * 
     */
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/plain");
        String accountId = request.getParameter("accountId");
        if (accountId != null && !accountId.isEmpty()) {
            try {
                Long.parseLong(accountId);
            } catch (NumberFormatException e) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().println("Invalid account ID format.");
                return;
            }
            long accId = Long.parseLong(accountId);
            if (accId <= 0) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().println("Account ID must be greater than zero.");
                return;
            }
            try (Connection connection = ConnectionPoolConfig.getDataSource().getConnection();
                    PreparedStatement statement = connection.prepareStatement(ACCOUNT_BALANCE_SQL)) {
                statement.setLong(1, accId);
                try (ResultSet result = statement.executeQuery()) {
                    if (result.next()) {
                        long balance = result.getLong("balance");
                        response.setStatus(HttpServletResponse.SC_OK);
                        response.getWriter().println("Account Balance: " + balance);
                    } else {
                        response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                        response.getWriter().println("Account not found.");
                    }
                }
            } catch (IllegalStateException e) {
                LOGGER.log(Level.SEVERE, "Database configuration is missing while retrieving account", e);
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.getWriter()
                        .println("Database configuration is missing. Check the application server environment.");
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "Unable to retrieve account", e);
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.getWriter().println("Unable to retrieve account");
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/plain");
        String fromId = request.getParameter("fromId");
        String toId = request.getParameter("toId");
        String amount = request.getParameter("amount");

        if (fromId == null || fromId.isEmpty() || toId == null || toId.isEmpty()
                || amount == null || amount.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().println("fromId, toId, and amount are required.");
            return;
        }

        try {
            Long.parseLong(fromId);
            Long.parseLong(toId);
            Long.parseLong(amount);
        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().println("Invalid account ID or amount format.");
            return;
        }

        long fromAccountId = Long.parseLong(fromId);
        long toAccountId = Long.parseLong(toId);
        long transferAmount = Long.parseLong(amount);

        if (fromAccountId <= 0 || toAccountId <= 0) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().println("Account IDs must be greater than zero.");
            return;
        }
        if (fromAccountId == toAccountId) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().println("Source and destination accounts must be different.");
            return;
        }
        if (transferAmount <= 0) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().println("Transfer amount must be greater than zero.");
            return;
        }

        try (Connection connection = ConnectionPoolConfig.getDataSource().getConnection()) {
            try {
                connection.setAutoCommit(false);
                Long fromAccountBalance = findBalance(connection, fromAccountId);
                Long toAccountBalance = findBalance(connection, toAccountId);

                if (fromAccountBalance == null || toAccountBalance == null) {
                    connection.rollback();
                    response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    response.getWriter().println("Source or destination account was not found.");
                } else if (fromAccountBalance < transferAmount) {
                    connection.rollback();
                    response.setStatus(422);
                    response.getWriter().println("Account balance is not sufficient to initiate transfer.");
                } else {
                    long updatedToAccountBalance = Math.addExact(toAccountBalance, transferAmount);
                    long updatedFromAccountBalance = fromAccountBalance - transferAmount;

                    try (PreparedStatement statement = connection.prepareStatement(UPDATE_BALANCE_SQL)) {
                        updateBalance(statement, updatedFromAccountBalance, fromAccountId);
                         if (Boolean.parseBoolean(request.getParameter("failAfterDebit"))) {
                            throw new SQLException("Failure injection requested after debit.");
                        }
                        updateBalance(statement, updatedToAccountBalance, toAccountId);
                        connection.commit();
                        response.setStatus(HttpServletResponse.SC_OK);
                        response.getWriter().println("Transfer successful.");
                    }
                }
            } catch (SQLException e) {
                rollback(connection, e);
                throw e;
            }
        } catch (IllegalStateException e) {
            LOGGER.log(Level.SEVERE, "Database configuration is missing while retrieving accounts", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter()
                    .println("Database configuration is missing. Check the application server environment.");
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Unable to retrieve accounts", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().println("Unable to retrieve accounts");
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

    private static void updateBalance(PreparedStatement statement, long balance, long accountId)
            throws SQLException {
        statement.setLong(1, balance);
        statement.setLong(2, accountId);
        if (statement.executeUpdate() != 1) {
            throw new SQLException("Expected exactly one account balance to be updated.");
        }
    }

    private static void rollback(Connection connection, SQLException cause) {
        try {
            connection.rollback();
        } catch (SQLException rollbackException) {
            cause.addSuppressed(rollbackException);
            LOGGER.log(Level.SEVERE, "Failed to rollback transaction", rollbackException);
        }
    }
}
