package org.krish.learn.servlet;

/**
 * AccountResponse
 */
public record AccountResponse(long accountId,
        long customerId,
        String accountNumber,
        AccountType account_type,
        long balance) {
}