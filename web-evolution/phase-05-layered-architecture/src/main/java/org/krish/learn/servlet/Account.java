package org.krish.learn.servlet;

enum AccountType {
    SAVINGS,
    CURRENT
}

public class Account {
    private long accountId;
    private long customerId;
    private String accountNumber;
    private AccountType account_type;
    private long balance;

    public Account(long customerId, String accountNumber, AccountType account_type, long balance) {
        if (customerId <= 0) {
            throw new IllegalArgumentException("Customer ID cannot be zero or negative");
        }
        if (accountNumber == null || accountNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Account number cannot be null or empty");
        }
        if (account_type == null) {
            throw new IllegalArgumentException("Account type cannot be null");
        }
        if (balance <= 0) {
            throw new IllegalArgumentException("Balance cannot be zero or negative");
        }

        this.customerId = customerId;
        this.accountNumber = accountNumber;
        this.account_type = account_type;
        this.balance = balance;
    }

    public void withdraw(long amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be positive");
        }
        if (amount > balance) {
            throw new IllegalArgumentException("Insufficient balance for withdrawal");
        }
        balance -= amount;
    }

    public void deposit(long amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Deposit amount must be positive");
        }
        balance += amount;
    }

    public long getAccountId() {
        return accountId;
    }

    public void setAccountId(long accountId) {
        if (accountId <= 0) {
            throw new IllegalArgumentException("Account ID must be a positive number");
        }
        this.accountId = accountId;
    }

    public long getCustomerId() {
        return customerId;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public AccountType getAccountType() {
        return account_type;
    }

    public long getBalance() {
        return balance;
    }

}