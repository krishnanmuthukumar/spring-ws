package org.krish.learn.servlet;

import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data persistence operations for accounts. */
public interface AccountRepository extends JpaRepository<Account, Long> {
}
