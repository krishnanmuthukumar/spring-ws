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

    private AccountTransferService accountTransferService;

    public AccountTransferServlet() {
         BeanContainer container = new BeanContainer();

        container.register(
            AccountTransferRepo.class,
            new AccountTransferRepository()
        );

        container.register(
            AccountTransferService.class,
            new AccountTransferService(
                container.getBean(AccountTransferRepo.class)
            )
        );

        this.accountTransferService = container.getBean(AccountTransferService.class);
    }
    /**
     * 
     */
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/transfer.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/plain");
        String customerId = request.getParameter("customerId");
        String fromId = request.getParameter("fromId");
        String toId = request.getParameter("toId");
        String amount = request.getParameter("amount");
        String failAfterDebit = request.getParameter("failAfterDebit");

        if (customerId == null || customerId.isBlank() || fromId == null || fromId.isBlank() || toId == null || toId.isBlank()
                || amount == null || amount.isBlank()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().println("customer Id, fromId, toId, and amount are required.");
            return;
        }

        if(failAfterDebit == null || failAfterDebit.isBlank()) {
            failAfterDebit = "false"; // Default to false if not provided
        }

        long fromCustomerId;
        long fromAccountId;
        long toAccountId;
        long transferAmount;
        try {
            fromCustomerId = Long.parseLong(customerId.trim());
            fromAccountId = Long.parseLong(fromId.trim());
            toAccountId = Long.parseLong(toId.trim());
            transferAmount = Long.parseLong(amount.trim());
        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().println("Invalid account ID or amount format.");
            return;
        }

        try {
            boolean success = accountTransferService.transferFunds(fromCustomerId, fromAccountId, toAccountId, transferAmount, failAfterDebit);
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
