package org.krish.learn.servlet;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

/** Read operations for persisted account transaction history. */
public interface AccountTransactionRepository extends JpaRepository<AccountTransaction, Long> {
    List<AccountTransaction> findByAccountIdOrderByTransactionDateAscTransactionIdAsc(long accountId);
}
