package org.krish.learn.servlet;

import java.sql.SQLException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.Optional;

/**
 * CustomerService
 */
public class CustomerService {

    CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public Customer getCustomerById(long customerId) throws IllegalStateException, SQLException {
        return customerRepository.getCustomerById(customerId);
    }

    public List<Customer> getAllCustomers() throws IllegalStateException, SQLException {
        return customerRepository.getAllCustomers();
    }

    public Optional<Customer> insertCustomer(Customer customer) throws IllegalStateException, SQLException {
        customerRepository.insertCustomer(customer);
        return Optional.of(customer);
    }

    public boolean updateCustomer(Customer customer) throws IllegalStateException, SQLException {
        return customerRepository.updateCustomer(customer);
    }

    public boolean deleteCustomer(long customerId) throws IllegalStateException, SQLException {
        return customerRepository.deleteCustomer(customerId);
    }
}