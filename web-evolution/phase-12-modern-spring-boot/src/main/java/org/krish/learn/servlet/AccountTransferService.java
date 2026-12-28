package org.krish.learn.servlet;

import java.sql.SQLException;

/** Coordinates transfer requests and validates transfer-level rules. */
@org.springframework.stereotype.Service
public class AccountTransferService {
    private final AccountTransferRepo accountTransferRepository;


    public AccountTransferService(AccountTransferRepo accountTransferRepository) {
        this.accountTransferRepository = accountTransferRepository;
    }

    public boolean transferFunds(long customerId, long fromAccountId, long toAccountId, long amount, boolean failAfterDebit)
            throws SQLException, IllegalStateException {
        if (customerId <= 0 || fromAccountId <= 0 || toAccountId <= 0 || amount <= 0) {
            throw new IllegalArgumentException("Customer Id, Account IDs and amount must be greater than zero.");
        }
        if (fromAccountId == toAccountId) {
            throw new IllegalArgumentException("From and To account IDs cannot be the same.");
        }

        // The repository checks ownership and transfers funds in one transaction.
        return accountTransferRepository.transferFunds(customerId, fromAccountId, toAccountId, amount, failAfterDebit);
    }

    public Long getAccountBalance(long accountId) throws SQLException, IllegalStateException {
        return accountTransferRepository.getAccountBalance(accountId);
    }
}
