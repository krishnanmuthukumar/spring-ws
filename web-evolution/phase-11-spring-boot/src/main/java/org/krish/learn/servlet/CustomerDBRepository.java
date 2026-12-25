package org.krish.learn.servlet;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.springframework.stereotype.Repository;

@Repository
public class CustomerDBRepository implements CustomerRepository{

    private static final Logger LOGGER = Logger.getLogger(CustomerDBRepository.class.getName());

    @Override
    public Customer getCustomerById(long id) throws IllegalStateException, SQLException {

        String sql = "SELECT * FROM customer WHERE customer_id = ?";

        try (Connection connection = DatabaseConnection.getConnection()) {
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setLong(1, id);
                try (ResultSet result = statement.executeQuery()) {
                    if (result.next()) {
                        Customer customer = new Customer(result.getString("first_name"), result.getString("last_name"),
                                result.getString("email"));
                        customer.setCustomerId(id);
                        return customer;
                    } else {
                        return null;
                    }
                }
            }
        }
    }

    @Override
    public List<Customer> getAllCustomers() throws IllegalStateException, SQLException {
        String sql = "SELECT * FROM customer";
        List<Customer> customers = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection()) {
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                try (ResultSet result = statement.executeQuery()) {
                    while (result.next()) {
                        Customer customer = new Customer(result.getString("first_name"), result.getString("last_name"),
                                result.getString("email"));
                        customer.setCustomerId(result.getLong("customer_id"));
                        customers.add(customer);
                    }
                }
            }
        }
        return customers;
    }

    @Override
    public Customer insertCustomer(Customer customer) throws IllegalStateException, SQLException {
        String sql = "INSERT INTO customer (first_name, last_name, email) VALUES (?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection()) {
            try (PreparedStatement statement = connection.prepareStatement(sql,
                    PreparedStatement.RETURN_GENERATED_KEYS)) {
                statement.setString(1, customer.getFirstName());
                statement.setString(2, customer.getLastName());
                statement.setString(3, customer.getEmail());
                int rowsInserted = statement.executeUpdate();
                if (rowsInserted > 0) {
                    try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                        if (generatedKeys.next()) {
                            customer.setCustomerId(generatedKeys.getLong(1));
                        } else {
                            LOGGER.log(Level.SEVERE,
                                    "Failed to retrieve the generated customer ID after inserting customer: {0}",
                                    customer);
                            throw new SQLException("Failed to retrieve the generated customer ID.");
                        }
                    }
                    return customer;
                } else {
                    LOGGER.log(Level.SEVERE, "Failed to insert customer: {0}", customer);
                    throw new SQLException("Failed to insert customer into the database.");
                }
            }
        }
    }

    @Override
    public boolean updateCustomer(Customer customer) throws IllegalStateException, SQLException {
        String sql = "UPDATE customer SET first_name = ?, last_name = ?, email = ? WHERE customer_id = ?";

        try (Connection connection = DatabaseConnection.getConnection()) {
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, customer.getFirstName());
                statement.setString(2, customer.getLastName());
                statement.setString(3, customer.getEmail());
                statement.setLong(4, customer.getCustomerId());
                int rowsUpdated = statement.executeUpdate();
                if (rowsUpdated > 0) {
                    return true;
                } else {
                    LOGGER.log(Level.WARNING, "No customer found with ID: {0}", customer.getCustomerId());
                    return false;
                }
            }
        }
    }

    @Override
    public boolean deleteCustomer(long customerId) throws IllegalStateException, SQLException {
        String sql = "DELETE FROM customer WHERE customer_id = ?";

        try (Connection connection = DatabaseConnection.getConnection()) {
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setLong(1, customerId);
                int rowsDeleted = statement.executeUpdate();
                if (rowsDeleted > 0) {
                    return true;
                } else {
                    LOGGER.log(Level.WARNING, "No customer found with ID: {0}", customerId);
                    return false;
                }
            }
        }
    }
}