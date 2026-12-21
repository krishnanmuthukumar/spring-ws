package org.krish.learn.servlet;

import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Account request handlers; the dispatcher is responsible for sending their results. */
public class AccountServlet {
    private final AccountService accountService;

    public AccountServlet(AccountService accountService){
        this.accountService = accountService;
    }

    /** Lists all accounts or returns one matching the optional id query parameter. */
    public HandlerResult handleGet(HandlerContext context) throws Exception {
        String id = context.request().getParameter("id");
        List<Account> accounts;
        if (id == null || id.isBlank()) {
            accounts = accountService.getAccounts();
        } else {
            long accountId = parseId(id, "Account");
            Account account = accountService.getAccountById(accountId);
            if (account == null) {
                throw new RequestFailure(HttpServletResponse.SC_NOT_FOUND, "Account not found.");
            }
            accounts = List.of(account);
        }
        return HandlerResult.view("account-list", Map.of("accounts", accounts));
    }

    /** Validates the form, creates an account, then asks the dispatcher to redirect. */
    public HandlerResult handlePost(HandlerContext context) throws Exception {
        HttpServletRequest request = context.request();
        long customerId = parseId(required(request, "customer_id"), "Customer");
        String accountNumber = required(request, "account_number");
        String typeValue = required(request, "account_type");
        long balance = parseLong(required(request, "balance"), "Balance");

        AccountType type;
        try {
            type = AccountType.valueOf(typeValue);
        } catch (IllegalArgumentException e) {
            throw new RequestFailure(HttpServletResponse.SC_BAD_REQUEST, "Invalid account type.");
        }
        Account account = new Account(customerId, accountNumber, type, balance);
        accountService.insertAccount(account);
        return HandlerResult.redirect("/accounts");
    }

    /** Reads a nonblank form value or throws a client-safe HTTP 400 failure. */
    private static String required(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        if (value == null || value.isBlank()) {
            throw new RequestFailure(HttpServletResponse.SC_BAD_REQUEST, name + " is required.");
        }
        return value.trim();
    }

    /** Parses a positive identifier or throws a client-safe HTTP 400 failure. */
    private static long parseId(String value, String entity) {
        long id = parseLong(value, entity + " ID");
        if (id <= 0) {
            throw new RequestFailure(HttpServletResponse.SC_BAD_REQUEST, entity + " ID must be positive.");
        }
        return id;
    }

    /** Parses a whole number or throws a client-safe HTTP 400 failure. */
    private static long parseLong(String value, String field) {
        try {
            return Long.parseLong(value.trim());
        } catch (NumberFormatException e) {
            throw new RequestFailure(HttpServletResponse.SC_BAD_REQUEST, field + " must be a whole number.");
        }
    }
}
