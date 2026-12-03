package org.krish.learn.servlet;

import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.Optional;
/**
 * AccountTransferService
 */
public class AccountTransferService {

    Logger LOGGER = Logger.getLogger(AccountTransferService.class.getName());

    AccountTransferRepository accountTransferRepository;

    AccountTransferService(AccountTransferRepository accountTransferRepository) {
        this.accountTransferRepository = accountTransferRepository;
    }

    public boolean transferFunds(long fromAccountId, long toAccountId, long amount, String failAfterDebit)
            throws SQLException, IllegalStateException {

        if (fromAccountId <= 0 || toAccountId <= 0 || amount <= 0) {
            throw new IllegalArgumentException("Account IDs and amount must be greater than zero.");
        }
        if (fromAccountId == toAccountId) {
            throw new IllegalArgumentException("From and To account IDs cannot be the same.");
        }

        Long fromAccountBalance = accountTransferRepository.findBalance(fromAccountId);
        Long toAccountBalance = accountTransferRepository.findBalance(toAccountId);
        LOGGER.log(Level.INFO, "Retrieved balances - From Account ID: {0}, Balance: {1}; To Account ID: {2}, Balance: {3}",
                new Object[] { fromAccountId, fromAccountBalance, toAccountId, toAccountBalance });
        if (fromAccountBalance == null || toAccountBalance == null) {
            throw new SQLException("One or both accounts not found for transfer.");
        } else if (fromAccountBalance < amount) {
            throw new SQLException("Account balance is not sufficient to initiate transfer.");
        } else {
            long updatedToAccountBalance = Math.addExact(toAccountBalance, amount);
            long updatedFromAccountBalance = fromAccountBalance - amount;
            LOGGER.log(Level.INFO, "Updated balances - From Account ID: {0}, New Balance: {1}; To Account ID: {2}, New Balance: {3}",
                    new Object[] { fromAccountId, updatedFromAccountBalance, toAccountId, updatedToAccountBalance });
            return accountTransferRepository.transferFunds(updatedFromAccountBalance, updatedToAccountBalance, fromAccountId, toAccountId, failAfterDebit);
        }
    }

    public Long getAccountBalance(long accountId) throws SQLException, IllegalStateException {
        return accountTransferRepository.getAccountBalance(accountId);
    }

}