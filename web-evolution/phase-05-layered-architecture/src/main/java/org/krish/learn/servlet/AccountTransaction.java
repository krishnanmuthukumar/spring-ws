package org.krish.learn.servlet;

enum TransactionType {
    WITHDRAWAL,
    DEPOSIT,
    TRANSFER
}

class AccountTransaction {
    private final Long accountId;
    private final TransactionType transactionType;
    private final long amount;

    public AccountTransaction(Long accountId, TransactionType transactionType, long amount) {
        if(accountId == null || accountId <= 0) {
            throw new IllegalArgumentException("Account ID must be a positive number");
        }
        if(transactionType == null) {
            throw new IllegalArgumentException("Transaction type cannot be null");
        }
        if(amount <= 0) {
            throw new IllegalArgumentException("Amount must be a positive number");
        }
        this.accountId = accountId;
        this.transactionType = transactionType;
        this.amount = amount;
    }

    public Long getAccountId() {
        return accountId;
    }

    public TransactionType getTransactionType() {
        return transactionType;
    }

    public long getAmount() {
        return amount;
    }
}

