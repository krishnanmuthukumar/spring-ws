package org.krish.learn.servlet;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

/**
 * CustomerService
 */
@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public Customer getCustomerById(long customerId) {
        return customerRepository.findById(customerId).orElse(null);
    }

    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    public Optional<Customer> insertCustomer(Customer customer) {
        return Optional.of(customerRepository.save(customer));
    }

    public boolean updateCustomer(Customer customer) {
        if (!customerRepository.existsById(customer.getCustomerId())) {
            return false;
        }
        customerRepository.save(customer);
        return true;
    }

    public boolean deleteCustomer(long customerId) {
        if (!customerRepository.existsById(customerId)) {
            return false;
        }
        customerRepository.deleteById(customerId);
        return true;
    }
}
