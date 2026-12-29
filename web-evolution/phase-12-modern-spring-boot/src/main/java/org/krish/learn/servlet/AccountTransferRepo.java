package org.krish.learn.servlet;

public interface AccountTransferRepo {
    public boolean transferFunds(long customerId, long fromAccountId, long toAccountId, long amount,
            boolean failAfterDebit);

    public Long getAccountBalance(long accountId);
}
