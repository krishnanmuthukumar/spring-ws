package org.krish.learn.servlet;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "accounts")
public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "account_id")
    private long accountId;

    @Column(name = "customer_id", nullable = false)
    private long customerId;

    @Column(name = "account_number", nullable = false, unique = true, length = 40)
    private String accountNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "account_type", nullable = false, length = 20)
    private AccountType accountType;

    @Column(nullable = false)
    private long balance;

    protected Account() {
        // Required by JPA.
    }

    public Account(long customerId, String accountNumber, AccountType accountType, long balance) {
        if (customerId <= 0) {
            throw new IllegalArgumentException("Customer ID cannot be zero or negative");
        }
        if (accountNumber == null || accountNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Account number cannot be null or empty");
        }
        if (accountType == null) {
            throw new IllegalArgumentException("Account type cannot be null");
        }
        if (balance <= 0) {
            throw new IllegalArgumentException("Balance cannot be zero or negative");
        }

        this.customerId = customerId;
        this.accountNumber = accountNumber;
        this.accountType = accountType;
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
        balance = Math.addExact(balance, amount);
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

    public void setCustomerId(long customerId) {
        if (customerId <= 0) {
            throw new IllegalArgumentException("Customer ID must be a positive number");
        }
        this.customerId = customerId;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public AccountType getAccountType() {
        return accountType;
    }

    public long getBalance() {
        return balance;
    }

}
