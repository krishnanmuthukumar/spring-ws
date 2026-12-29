package org.krish.learn.servlet;

import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class AccountTransactionService {
    private final AccountTransactionRepository transactionRepository;

    public AccountTransactionService(AccountTransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public List<AccountTransaction> getAccountTransactions(long accountId) {
        if (accountId <= 0) {
            throw new IllegalArgumentException("Account ID must be positive.");
        }
        return transactionRepository.findByAccountIdOrderByTransactionDateAscTransactionIdAsc(accountId);
    }
}
