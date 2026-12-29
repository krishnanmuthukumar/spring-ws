package org.krish.learn.servlet;

import java.time.Instant;

/** API representation of an account history entry. */
public record AccountTransactionResponse(
        long transactionId,
        long accountId,
        TransactionType type,
        long amount,
        Instant transactionDate) {
}
