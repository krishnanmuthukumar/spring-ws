package org.krish.learn.servlet;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/** Performs account transfers under pessimistic row locks in one transaction. */
@Repository
public class AccountTransferRepository implements AccountTransferRepo {
    @PersistenceContext
    private EntityManager entityManager;

    @Override
    @Transactional(readOnly = true)
    public Long getAccountBalance(long accountId) {
        Account account = entityManager.find(Account.class, accountId);
        return account == null ? null : account.getBalance();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean transferFunds(long customerId, long fromAccountId, long toAccountId, long amount,
            boolean failAfterDebit) {
        List<Account> lockedAccounts = entityManager.createQuery(
                        "select account from Account account "
                                + "where account.accountId in :accountIds "
                                + "order by account.accountId",
                        Account.class)
                .setParameter("accountIds", List.of(fromAccountId, toAccountId))
                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                .getResultList();

        Map<Long, Account> accountsById = lockedAccounts.stream()
                .collect(Collectors.toMap(Account::getAccountId, Function.identity()));
        Account source = accountsById.get(fromAccountId);
        Account destination = accountsById.get(toAccountId);
        if (source == null || destination == null) {
            throw new IllegalArgumentException("One or both accounts were not found.");
        }
        if (source.getCustomerId() != customerId) {
            throw new IllegalArgumentException("Source account does not belong to the customer.");
        }
        if (source.getBalance() < amount) {
            throw new IllegalArgumentException("Account balance is not sufficient to initiate transfer.");
        }

        source.withdraw(amount);
        if (failAfterDebit) {
            // Flush the debit first so rollback behavior can be exercised against the database.
            entityManager.flush();
            throw new IllegalStateException("Failure injection requested after debit.");
        }

        destination.deposit(amount);
        Instant transactionDate = Instant.now();
        entityManager.persist(new AccountTransaction(source.getAccountId(), TransactionType.DEBIT,
                amount, transactionDate));
        entityManager.persist(new AccountTransaction(destination.getAccountId(), TransactionType.CREDIT,
                amount, transactionDate));
        entityManager.flush();
        return true;
    }
}
