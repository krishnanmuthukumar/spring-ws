# Phase-03 - JDBC and Database Integration

## Exercise 1: Schema and Connection

Added `DatabaseConnection` utility class to manage JDBC connections. The class uses `DriverManager` to establish a connection to the PostgreSQL database. Connection credentials are stored in an environment variable or external configuration file to avoid hardcoding sensitive information.

The connection was successfully tested by executing a simple query to retrieve the customer count from the database. The schema for customers, accounts, and accounts_transaction was created using SQL scripts, ensuring that the database structure is ready for CRUD operations.

SQL scripts for creating the tables were added to schema.sql, and a seed script was added to populate the tables with initial data.

## Exercise 2: Customer CRUD

Implemented CRUD operations for the `Customer` entity using JDBC. The following endpoints  were added to the `CustomerServlet`:
- `GET /customer`: Retrieves a list of all customers in JSON format.
- `POST /customer`: Creates a new customer using data from the request body.
- `PUT /customer`: Updates an existing customer based on the provided ID and data in the request body.
- `DELETE /customer`: Deletes a customer based on the provided ID.
All database interactions use `PreparedStatement` to prevent SQL injection. Resources such as `Connection`,
    `PreparedStatement`, and `ResultSet` are managed using try-with-resources to ensure they are closed properly after use. Exceptions are handled gracefully, returning appropriate HTTP status codes and messages.`

## Exercise 3: Balance and Transfer

Added AccountServlet to handle balance inquiries and fund transfers between accounts. The servlet provides the following endpoints:
- `GET /account?accountId={id}`: Retrieves the balance for an account.
- `POST /account/transfer`: Transfers funds from one account to another. 

Overall, balance enquiry and transactional debit/credit are implemented, including commit and rollback handling. Transfer validation now rejects invalid account IDs, distinguishes missing accounts from insufficient funds, checks update counts, and supports failure injection between the debit and credit operations. `mvn test` completes successfully, but there are no automated tests validating these transaction requirements.

## Exercise 4: Connection Management

Created `AccountServletCP` as a pooled alternative to `AccountServlet`. `ConnectionPoolConfig` uses HikariCP with credentials supplied through `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD`; the existing `AccountServlet` remains unchanged as the per-operation `DriverManager` comparison. Both servlet implementations use try-with-resources, and `ConnectionPoolContextListener` closes the shared pool when the application is undeployed. The pooled endpoint is available at `/transfercp`.
