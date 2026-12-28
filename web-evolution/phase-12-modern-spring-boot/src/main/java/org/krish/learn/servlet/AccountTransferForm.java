package org.krish.learn.servlet;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/** Request DTO for transferring funds between two accounts. */
public class AccountTransferForm {
    @NotNull(message = "Customer ID is required.")
    @Positive(message = "Customer ID must be positive.")
    private Long customerId;

    @NotNull(message = "Source account ID is required.")
    @Positive(message = "Source account ID must be positive.")
    private Long fromAccountId;

    @NotNull(message = "Destination account ID is required.")
    @Positive(message = "Destination account ID must be positive.")
    private Long toAccountId;

    @NotNull(message = "Transfer amount is required.")
    @Positive(message = "Transfer amount must be positive.")
    private Long amount;

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public Long getFromAccountId() {
        return fromAccountId;
    }

    public void setFromAccountId(Long fromAccountId) {
        this.fromAccountId = fromAccountId;
    }

    public Long getToAccountId() {
        return toAccountId;
    }

    public void setToAccountId(Long toAccountId) {
        this.toAccountId = toAccountId;
    }

    public Long getAmount() {
        return amount;
    }

    public void setAmount(Long amount) {
        this.amount = amount;
    }
}
