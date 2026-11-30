package org.krish.learn.servlet;

public class Accounts {
    private long accountId;
    private long customerId;
    private String accountNumber;
    private String account_type;
    private long balance;

    public Accounts(long accountId, String accountNumber, String account_type, long balance) {
        this.accountId = accountId;
        this.accountNumber = accountNumber;
        this.account_type = account_type;
        this.balance = balance;
    }

    public long getAccountId() {
        return accountId;
    }

    public void setAccountId(long accountId) {
        this.accountId = accountId;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public String getAccountType() {
        return account_type;
    }

    public void setAccountType(String account_type) {
        this.account_type = account_type;
    }

    public long getBalance() {
        return balance;
    }

    public void setBalance(long balance) {
        this.balance = balance;
    }
}