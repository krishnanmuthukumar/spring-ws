package org.krish.learn.servlet;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Immutable history entry for one account side of a transfer. */
@Entity
@Table(name = "accounts_transaction")
public class AccountTransaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "transaction_id")
    private long transactionId;

    @Column(name = "account_id", nullable = false)
    private long accountId;

    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type", nullable = false, length = 20)
    private TransactionType type;

    @Column(nullable = false)
    private long amount;

    @Column(name = "transaction_date", nullable = false)
    private Instant transactionDate;

    protected AccountTransaction() {
        // Required by JPA.
    }

    public AccountTransaction(long accountId, TransactionType type, long amount, Instant transactionDate) {
        if (accountId <= 0) {
            throw new IllegalArgumentException("Account ID must be positive.");
        }
        if (type == null) {
            throw new IllegalArgumentException("Transaction type is required.");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Transaction amount must be positive.");
        }
        if (transactionDate == null) {
            throw new IllegalArgumentException("Transaction date is required.");
        }
        this.accountId = accountId;
        this.type = type;
        this.amount = amount;
        this.transactionDate = transactionDate;
    }

    public long getTransactionId() {
        return transactionId;
    }

    public long getAccountId() {
        return accountId;
    }

    public TransactionType getType() {
        return type;
    }

    public long getAmount() {
        return amount;
    }

    public Instant getTransactionDate() {
        return transactionDate;
    }
}
