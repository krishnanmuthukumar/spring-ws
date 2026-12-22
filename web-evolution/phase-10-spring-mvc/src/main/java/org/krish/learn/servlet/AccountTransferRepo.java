package org.krish.learn.servlet;
import java.sql.SQLException;
import java.lang.IllegalStateException;

public interface AccountTransferRepo {
    public boolean transferFunds(long customerId, long fromAccountId, long toAccountId, long amount,
            String failAfterDebit) throws IllegalStateException, SQLException;

    public Long getAccountBalance(long accountId) throws IllegalStateException, SQLException;
}
