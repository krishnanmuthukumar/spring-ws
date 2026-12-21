package org.krish.learn.servlet;
import java.sql.SQLException;
import java.util.List;


/**
 * CustomerRepository
 */
public interface CustomerRepository {

    Customer getCustomerById(long id) throws IllegalStateException, SQLException;

    List<Customer> getAllCustomers() throws IllegalStateException, SQLException;

    Customer insertCustomer(Customer customer) throws IllegalStateException, SQLException; 

    boolean updateCustomer(Customer customer) throws IllegalStateException, SQLException;

    boolean deleteCustomer(long customerId) throws IllegalStateException, SQLException;
    
}