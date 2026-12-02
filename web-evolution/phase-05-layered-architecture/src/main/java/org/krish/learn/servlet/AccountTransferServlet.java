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

public class AccountTransferServlet extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(AccountTransferServlet.class.getName());

   AccountTransferService accountTransferService;


   public AccountTransferServlet(AccountTransferService accountTransferService) {
        this.accountTransferService = accountTransferService;
    }

    /**
     * 
     */
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/plain");
        String accountId = request.getParameter("accountId");
        if (accountId == null || accountId.isBlank()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().println("Account ID is required for fetching balance.");
            return;
        }
        long accId;
        try {
            accId = Long.parseLong(accountId);
        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().println("Invalid account ID format.");
            return;
        }

        if (accId <= 0) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().println("Account ID must be greater than zero.");
            return;
        }
        try {
            Long balance = accountTransferService.getAccountBalance(accId);
            if (balance == null) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                response.getWriter().println("Account not found.");
                return;
            }
            response.setStatus(HttpServletResponse.SC_OK);
            response.getWriter().println("Account Balance: " + balance);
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

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/plain");

        String fromId = request.getParameter("fromId");
        String toId = request.getParameter("toId");
        String amount = request.getParameter("amount");

        if (fromId == null || fromId.isBlank() || toId == null || toId.isBlank()
                || amount == null || amount.isBlank()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().println("fromId, toId, and amount are required.");
            return;
        }

        long fromAccountId;
        long toAccountId;
        long transferAmount;
        try {
            fromAccountId = Long.parseLong(fromId.trim());
            toAccountId = Long.parseLong(toId.trim());
            transferAmount = Long.parseLong(amount.trim());
        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().println("Invalid account ID or amount format.");
            return;
        }

        try {
            boolean success = accountTransferService.transferFunds(fromAccountId, toAccountId, transferAmount);
            if (success) {
                response.setStatus(HttpServletResponse.SC_OK);
                response.getWriter().println("Transfer successful.");
            } else {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.getWriter().println("Failed to transfer funds.");
            }
        } catch (IllegalStateException e) {
            LOGGER.log(Level.SEVERE, "Database configuration is missing while transferring funds", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter()
                    .println("Database configuration is missing. Check the application server environment.");
        } catch (IllegalArgumentException e) {
            LOGGER.log(Level.WARNING, "Invalid transfer request: {0}", e.getMessage());
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().println("Invalid transfer request: " + e.getMessage());
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Unable to transfer funds", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().println("Unable to transfer funds");
        }
    }
}
