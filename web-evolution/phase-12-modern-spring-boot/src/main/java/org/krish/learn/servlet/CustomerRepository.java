package org.krish.learn.servlet;

import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data persistence operations for customers. */
public interface CustomerRepository extends JpaRepository<Customer, Long> {
}
