package org.krish.learn.servlet;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** Web input model for account creation. */
public class AccountForm {
    @NotNull(message = "Customer ID is required.")
    @Positive(message = "Customer ID must be positive.")
    private Long customerId;

    @NotBlank(message = "Account number is required.")
    @Size(max = 40, message = "Account number must be at most 40 characters.")
    private String accountNumber;

    @NotNull(message = "Choose an account type.")
    private AccountType accountType;

    @NotNull(message = "Balance is required.")
    @Positive(message = "Balance must be greater than zero.")
    private Long balance;

    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public String getAccountNumber() { return accountNumber; }
    public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }
    public AccountType getAccountType() { return accountType; }
    public void setAccountType(AccountType accountType) { this.accountType = accountType; }
    public Long getBalance() { return balance; }
    public void setBalance(Long balance) { this.balance = balance; }
}
