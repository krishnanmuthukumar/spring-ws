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

public class AccountServlet extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(AccountServlet.class.getName());

    /**
     * 
     */
    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/plain");
        String fromId = request.getParameter("fromId");
        String toId = request.getParameter("toId");
        String amount = request.getParameter("amount");

        if ((fromId != null && !fromId.isEmpty()) || (toId != null && !toId.isEmpty()) || (amount != null && !amount.isEmpty())) {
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

            long fromAccountBalance = 0;
            String fromAccBalanceSql = "SELECT balance FROM accounts WHERE account_id = ?";

            long toAccountBalance = 0;
            String toAccBalanceSql = "SELECT balance FROM accounts WHERE account_id = ?";

            try (Connection connection = DatabaseConnection.getConnection()) {
                try (PreparedStatement statement = connection.prepareStatement(fromAccBalanceSql)) {
                    statement.setLong(1, fromAccountId);
                    try (ResultSet result = statement.executeQuery()) {
                        if (result.next()) {
                            fromAccountBalance = result.getLong("balance");
                        }
                    }
                }
                try (PreparedStatement statement = connection.prepareStatement(toAccBalanceSql)) {
                    statement.setLong(1, toAccountId);
                    try (ResultSet result = statement.executeQuery()) {
                        if (result.next()) {
                            toAccountBalance = result.getLong("balance");
                        }
                    }
                }
               
                if(fromAccountBalance == 0 || fromAccountBalance < transferAmount) {
                    response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    response.getWriter().println("Account balance is not sufficient to initiate transfer.");
                } else {
                    long updatedToAccountBalance = toAccountBalance + transferAmount;
                    long updatedFromAccountBalance = fromAccountBalance - transferAmount;
                    String updatedBalanceSql = "UPDATE accounts SET balance = ? WHERE account_id = ?";

                    try (PreparedStatement statement = connection.prepareStatement(updatedBalanceSql)) {
                        statement.setLong(1, updatedFromAccountBalance);
                        statement.setLong(2, fromAccountId);
                        statement.executeUpdate();
                    }
                    try (PreparedStatement statement = connection.prepareStatement(updatedBalanceSql)) {
                        statement.setLong(1, updatedToAccountBalance);
                        statement.setLong(2, toAccountId);
                        statement.executeUpdate();
                        response.setStatus(HttpServletResponse.SC_OK);
                        response.getWriter().println("Transfer successful.");
                    }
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
    }
}