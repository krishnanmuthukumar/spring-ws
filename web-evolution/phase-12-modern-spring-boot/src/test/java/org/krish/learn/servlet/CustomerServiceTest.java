package org.krish.learn.servlet;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {
    @Mock
    private CustomerRepository repository;

    @InjectMocks
    private CustomerService service;

    @Test
    void listsCustomersFromRepository() {
        List<Customer> customers = List.of(new Customer("Ari", "Example", "ari@example.test"));
        when(repository.findAll()).thenReturn(customers);

        assertSame(customers, service.getAllCustomers());
    }

    @Test
    void returnsCustomerWhenFoundAndNullWhenMissing() {
        Customer customer = new Customer("Ari", "Example", "ari@example.test");
        when(repository.findById(12L)).thenReturn(Optional.of(customer));
        when(repository.findById(13L)).thenReturn(Optional.empty());

        assertSame(customer, service.getCustomerById(12L));
        org.junit.jupiter.api.Assertions.assertNull(service.getCustomerById(13L));
    }

    @Test
    void savesNewCustomer() {
        Customer customer = new Customer("Ari", "Example", "ari@example.test");
        when(repository.save(customer)).thenReturn(customer);

        assertTrue(service.insertCustomer(customer).isPresent());
        verify(repository).save(customer);
    }
}
