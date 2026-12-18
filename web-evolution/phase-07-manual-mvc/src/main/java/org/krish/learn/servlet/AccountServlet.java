package org.krish.learn.servlet;

import java.io.IOException;

import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.List;

public class AccountServlet extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(AccountServlet.class.getName());
    private static final long serialVersionUID = 1L;

    AccountService accountService;

    /** Builds the account business service used by account routes. */
    public AccountServlet() {
        this.accountService = new AccountService(new AccountRepository());
    }

    /** Runs account listing and returns the logical view name when successful. */
    public String handleGet(HandlerContext context) throws ServletException, IOException {
        doGet(context.request(), context.response());
        return (String) context.request().getAttribute(ManualDispatcherServlet.VIEW_NAME_ATTRIBUTE);
    }

    /** Runs account creation; the method writes its own response or redirect. */
    public String handlePost(HandlerContext context) throws ServletException, IOException {
        doPost(context.request(), context.response());
        return null;
    }

    /** Loads accounts and places them on the request for the dispatcher-resolved JSP. */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String id = request.getParameter("id");

        List<Account> accounts = new ArrayList<>();

        if (id != null && !id.isEmpty()) {
            long accountId;
            try {
                accountId = Long.parseLong(id);
            } catch (NumberFormatException e) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().println("Invalid Account ID format.");
                return;
            }
            if (accountId <= 0) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().println("Account ID must be a positive number.");
                return;
            }
            try {
                Account account = accountService.getAccountById(accountId);
                if (account != null) {
                    accounts.add(account);
                } else {
                    response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    response.getWriter().println("Account not found for ID: " + accountId);
                    return;
                }
            } catch (IllegalStateException e) {
                LOGGER.log(Level.SEVERE, "Database configuration is missing while retrieving accounts", e);
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.getWriter()
                        .println("Database configuration is missing. Check the application server environment.");
                return;
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "Unable to retrieve accounts", e);
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.getWriter().println("Unable to retrieve accounts");
                return;
            }
            request.setAttribute("accounts", accounts);
            request.setAttribute(ManualDispatcherServlet.VIEW_NAME_ATTRIBUTE, "account-list");
        } else {
            try {
                accounts = accountService.getAccounts();
            } catch (IllegalStateException e) {
                LOGGER.log(Level.SEVERE, "Database configuration is missing while retrieving accounts", e);
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.getWriter()
                        .println("Database configuration is missing. Check the application server environment.");
                return;
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "Unable to retrieve accounts", e);
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.getWriter().println("Unable to retrieve accounts");
                return;
            }
            request.setAttribute("accounts", accounts);
            request.setAttribute(ManualDispatcherServlet.VIEW_NAME_ATTRIBUTE, "account-list");
        }
    }

    /** Validates form fields and creates an account for the selected customer. */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Read form parameters
        String strCustomerId = request.getParameter("customer_id");
        String accountNumber = request.getParameter("account_number");
        String accountType = request.getParameter("account_type");
        String strBalance = request.getParameter("balance");

        if (strCustomerId == null || strCustomerId.isBlank() || accountNumber == null || accountNumber.isBlank()
                || accountType == null || accountType.isBlank() || strBalance == null || strBalance.isBlank()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().println("All fields are required.");
            return;
        }

        long customerId;
        long balance;
        try {
            customerId = Long.parseLong(strCustomerId.trim());
            balance = Long.parseLong(strBalance.trim());
        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().println("Customer ID and balance must be valid whole numbers.");
            return;
        }
        AccountType accountTypeEnum;
        try {
            accountTypeEnum = AccountType.valueOf(accountType.trim());
        } catch (IllegalArgumentException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().println("Invalid account type.");
            return;
        }

        final Account account;

        try {
            account = new Account(customerId, accountNumber, accountTypeEnum, balance);
        } catch (IllegalArgumentException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().println(e.getMessage());
            return;
        }

        try {
            accountService.insertAccount(account);
            response.sendRedirect(request.getContextPath() + "/accounts");
        } catch (IllegalStateException e) {
            LOGGER.log(Level.SEVERE, "Database configuration is missing while adding an account", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter()
                    .println("Database configuration is missing. Check the application server environment.");
            return;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Unable to add account", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().println("Unable to add account");
            return;
        }

    }
}
