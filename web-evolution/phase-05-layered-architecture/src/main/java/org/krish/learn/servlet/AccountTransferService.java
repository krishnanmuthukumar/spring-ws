package org.krish.learn.servlet;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
/**
 * AccountTransferService
 */
public class AccountTransferService {

    AccountTransferRepository accountTransferRepository;

    AccountTransferService(AccountTransferRepository accountTransferRepository) {
        this.accountTransferRepository = accountTransferRepository;
    }

    public boolean transferFunds(long fromAccountId, long toAccountId, long amount) throws SQLException, IllegalStateException {
        
        if (fromAccountId <= 0 || toAccountId <= 0 || amount <= 0) {
            throw new IllegalArgumentException("Account IDs and amount must be greater than zero.");
        }
        if(fromAccountId == toAccountId) {
            throw new IllegalArgumentException("From and To account IDs cannot be the same.");
        }
        return accountTransferRepository.transferFunds(fromAccountId, toAccountId, amount);
    }

    public long getAccountBalance(long accountId) throws SQLException, IllegalStateException {
        return accountTransferRepository.getAccountBalance(accountId);
    }

}