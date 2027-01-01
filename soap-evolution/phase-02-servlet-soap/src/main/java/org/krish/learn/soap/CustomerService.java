package org.krish.learn.soap;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/** Small in-memory implementation used to make SOAP dispatch visible. */
public final class CustomerService {
    private final ConcurrentHashMap<Integer, Customer> customers = new ConcurrentHashMap<>();
    private final AtomicInteger nextId = new AtomicInteger(1);

    public Customer create(String firstname, String lastname, String email) {
        int id = nextId.getAndIncrement();
        Customer customer = new Customer(id, firstname, lastname, email);
        customers.put(id, customer);
        return customer;
    }

    public Optional<Customer> get(int customerId) {
        return Optional.ofNullable(customers.get(customerId));
    }

    public Optional<Customer> update(Customer customer) {
        return Optional.ofNullable(customers.computeIfPresent(customer.customerId(), (id, existing) -> customer));
    }

    public boolean delete(int customerId) {
        return customers.remove(customerId) != null;
    }
}
