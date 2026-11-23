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
- `POST /account/transfer`: Transfers funds from one account to another. 

### Further Evaluation

| Requirement | Status | Evaluation |
|---|---|---|
| Balance enquiry | Missing | No dedicated balance-enquiry operation; balances are only queried internally during transfer processing. |
| Debit and credit using one connection | Partial | Both updates use one connection, but transaction handling is absent. |
| Force failure between operations | Missing | No failure-injection mechanism exists. |
| Success commits | Not correctly implemented | `setAutoCommit(false)` and `commit()` are missing; JDBC autocommit means each update commits independently. |
| Failure rolls back both changes | Fails | No `rollback()` exists, so a failure after the debit can leave only the debit committed. |
| Insufficient funds rejected | Partial | A check exists, but a missing account is treated as insufficient funds and negative amounts are accepted. |

Overall, the basic transfer path exists, but the multi-row transaction and rollback demonstration remain incomplete. `mvn test` completes successfully, but there are no automated tests validating these transaction requirements.
