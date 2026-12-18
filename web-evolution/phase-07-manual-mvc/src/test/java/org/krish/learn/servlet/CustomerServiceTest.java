package org.krish.learn.servlet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.Test;
import org.krish.learn.servlet.Customer;
import org.krish.learn.servlet.CustomerRepository;
import org.krish.learn.servlet.CustomerService;

import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CustomerServiceTest {

    @Test
    void testGetCustomerById() throws Exception {
        Customer expectedCustomer = new Customer("John", "Doe", "john.doe@example.com");
        expectedCustomer.setCustomerId(1L);

        CustomerRepository customerRepository = new CustomerRepository() {
            @Override
            public Customer getCustomerById(long id) {
                return id == 1L ? expectedCustomer : null;
            }
        };

        CustomerService customerService = new CustomerService(customerRepository);

        Customer actualCustomer = customerService.getCustomerById(1L);

        assertNotNull(actualCustomer);
        assertEquals(expectedCustomer.getCustomerId(), actualCustomer.getCustomerId());
        assertEquals(expectedCustomer.getFirstName(), actualCustomer.getFirstName());
        assertEquals(expectedCustomer.getLastName(), actualCustomer.getLastName());
        assertEquals(expectedCustomer.getEmail(), actualCustomer.getEmail());
    }

    @Test
    void getAllCustomers() throws SQLException {
        CustomerRepository customerRepository = new CustomerRepository() {
            @Override
            public List<Customer> getAllCustomers() {
                return List.of(
                        new Customer("John", "Doe", "john.doe@example.com"),
                        new Customer("Jane", "Smith", "jane.smith@example.com"),
                        new Customer("Bob", "Johnson", "bob.johnson@example.com"));
            }
        };

        CustomerService customerService = new CustomerService(customerRepository);

        var customers = customerService.getAllCustomers();

        assertNotNull(customers);
        assertEquals(3, customers.size());
    }

    @Test
    void testInsertCustomer() throws SQLException {

        CustomerRepository customerRepository = new CustomerRepository() {
            @Override
            public Customer insertCustomer(Customer customer) {
                // Simulate successful insertion
                customer.setCustomerId(1L);
                return customer;
            }
        };

        CustomerService customerService = new CustomerService(customerRepository);

        Customer newCustomer = new Customer("Alice", "Williams", "alice.williams@example.com");

        Optional<Customer> insertedCustomer = customerService.insertCustomer(newCustomer);

        assertNotNull(insertedCustomer);
        assertTrue(insertedCustomer.isPresent());
        assertEquals(newCustomer.getCustomerId(), insertedCustomer.get().getCustomerId());
        assertEquals(newCustomer.getFirstName(), insertedCustomer.get().getFirstName());
        assertEquals(newCustomer.getLastName(), insertedCustomer.get().getLastName());
        assertEquals(newCustomer.getEmail(), insertedCustomer.get().getEmail());
    }

    @Test
    void updateCustomer() throws SQLException {
        CustomerRepository customerRepository = new CustomerRepository() {
            @Override
            public boolean updateCustomer(Customer customer) {
                // Simulate successful update
                return true;
            }
        };

        CustomerService customerService = new CustomerService(customerRepository);
        boolean result = customerService
                .updateCustomer(new Customer("Alice", "Williams", "alice.williams@example.com"));
        assertTrue(result);
    }

    @Test
    void deleteCustomer() throws SQLException {
        CustomerRepository customerRepository = new CustomerRepository() {
            @Override
            public boolean deleteCustomer(long customerId) {
                // Simulate successful deletion
                return true;
            }
        };

        CustomerService customerService = new CustomerService(customerRepository);
        boolean result = customerService.deleteCustomer(1L);
        assertTrue(result);
    }
}