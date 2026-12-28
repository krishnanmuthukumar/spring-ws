// package org.krish.learn.servlet;

// import static org.junit.jupiter.api.Assertions.assertEquals;
// import static org.junit.jupiter.api.Assertions.assertNotNull;
// import static org.junit.jupiter.api.Assertions.assertTrue;

// import java.sql.SQLException;
// import java.util.List;
// import java.util.Optional;

// import org.junit.jupiter.api.Test;

// class CustomerServiceTest {

//     @Test
//     void getCustomerById() throws SQLException {
//         Customer expected = new Customer("John", "Doe", "john.doe@example.com");
//         expected.setCustomerId(1L);
//         CustomerRepository repository = new StubCustomerRepository() {
//             @Override
//             public Customer getCustomerById(long id) {
//                 return id == 1L ? expected : null;
//             }
//         };

//         Customer actual = new CustomerService(repository).getCustomerById(1L);

//         assertNotNull(actual);
//         assertEquals(expected.getCustomerId(), actual.getCustomerId());
//         assertEquals(expected.getFirstName(), actual.getFirstName());
//         assertEquals(expected.getLastName(), actual.getLastName());
//         assertEquals(expected.getEmail(), actual.getEmail());
//     }

//     @Test
//     void getAllCustomers() throws SQLException {
//         List<Customer> expected = List.of(
//                 new Customer("John", "Doe", "john.doe@example.com"),
//                 new Customer("Jane", "Smith", "jane.smith@example.com"),
//                 new Customer("Bob", "Johnson", "bob.johnson@example.com"));
//         CustomerRepository repository = new StubCustomerRepository() {
//             @Override
//             public List<Customer> getAllCustomers() {
//                 return expected;
//             }
//         };

//         List<Customer> actual = new CustomerService(repository).getAllCustomers();

//         assertNotNull(actual);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void insertCustomer() throws SQLException {
//         CustomerRepository repository = new StubCustomerRepository() {
//             @Override
//             public Customer insertCustomer(Customer customer) {
//                 customer.setCustomerId(1L);
//                 return customer;
//             }
//         };
//         Customer customer = new Customer("Alice", "Williams", "alice.williams@example.com");

//         Optional<Customer> inserted = new CustomerService(repository).insertCustomer(customer);

//         assertTrue(inserted.isPresent());
//         assertEquals(1L, inserted.get().getCustomerId());
//         assertEquals(customer.getFirstName(), inserted.get().getFirstName());
//         assertEquals(customer.getLastName(), inserted.get().getLastName());
//         assertEquals(customer.getEmail(), inserted.get().getEmail());
//     }

//     @Test
//     void updateCustomer() throws SQLException {
//         CustomerRepository repository = new StubCustomerRepository() {
//             @Override
//             public boolean updateCustomer(Customer customer) {
//                 return true;
//             }
//         };

//         assertTrue(new CustomerService(repository).updateCustomer(
//                 new Customer("Alice", "Williams", "alice.williams@example.com")));
//     }

//     @Test
//     void deleteCustomer() throws SQLException {
//         CustomerRepository repository = new StubCustomerRepository() {
//             @Override
//             public boolean deleteCustomer(long customerId) {
//                 return true;
//             }
//         };

//         assertTrue(new CustomerService(repository).deleteCustomer(1L));
//     }

//     private abstract static class StubCustomerRepository implements CustomerRepository {
//         @Override
//         public Customer getCustomerById(long id) {
//             return null;
//         }

//         @Override
//         public List<Customer> getAllCustomers() {
//             return List.of();
//         }

//         @Override
//         public Customer insertCustomer(Customer customer) {
//             return customer;
//         }

//         @Override
//         public boolean updateCustomer(Customer customer) {
//             return false;
//         }

//         @Override
//         public boolean deleteCustomer(long customerId) {
//             return false;
//         }
//     }
// }
