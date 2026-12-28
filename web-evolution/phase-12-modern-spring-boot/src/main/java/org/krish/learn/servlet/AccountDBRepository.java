package org.krish.learn.servlet;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Connection;
import java.sql.PreparedStatement;

import java.util.logging.Level;
import java.util.logging.Logger;

import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
class AccountDBRepository implements AccountRepository{
    private static final Logger LOGGER = Logger.getLogger(AccountRepository.class.getName());

    @Override
    public Account insertAccount(Account account) throws IllegalStateException, SQLException {
        // Logic to insert account into the database
        String sql = "INSERT INTO accounts (customer_id, account_number, account_type, balance) VALUES (?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection()) {
            try (PreparedStatement statement = connection.prepareStatement(sql,
                    PreparedStatement.RETURN_GENERATED_KEYS)) {
                statement.setLong(1, account.getCustomerId());
                statement.setString(2, account.getAccountNumber());
                statement.setString(3, account.getAccountType().name());
                statement.setLong(4, account.getBalance());
                int rowsInserted = statement.executeUpdate();
                if (rowsInserted > 0) {
                    try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                        if (generatedKeys.next()) {
                            account.setAccountId(generatedKeys.getLong(1));
                        } else {
                            LOGGER.log(Level.SEVERE,
                                    "Failed to retrieve the generated account ID after inserting account for customer ID: {0}",
                                    account.getCustomerId());
                            throw new SQLException("Failed to retrieve the generated account ID.");
                        }
                    }
                    return account;
                } else {
                    LOGGER.log(Level.SEVERE, "Failed to insert account for customer ID: {0}", account.getCustomerId());
                    throw new SQLException("Failed to insert account into the database.");
                }
            }
        }
    }

    @Override
    public Account getAccountById(long accountId) throws IllegalStateException, SQLException {
        // Logic to retrieve account from the database by ID
        String sql = "SELECT * FROM accounts WHERE account_id = ?";

        try (Connection connection = DatabaseConnection.getConnection()) {
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setLong(1, accountId);
                try (ResultSet resultSet = statement.executeQuery()) {
                    if (resultSet.next()) {
                        Account account = new Account(
                                resultSet.getLong("customer_id"),
                                resultSet.getString("account_number"),
                                AccountType.valueOf(resultSet.getString("account_type")),
                                resultSet.getLong("balance"));
                        account.setAccountId(resultSet.getLong("account_id"));
                        return account;
                    } else {
                        LOGGER.log(Level.WARNING, "No account found with ID: {0}", accountId);
                        return null;
                    }
                }
            }
        }
    }

    @Override
    public List<Account> getAccounts() throws IllegalStateException, SQLException {
        // Logic to retrieve accounts from the database by customer ID
        String sql = "SELECT * FROM accounts";
        List<Account> accounts = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection()) {
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                try (ResultSet resultSet = statement.executeQuery()) {
                    while (resultSet.next()) {
                        Account account = new Account(
                                resultSet.getLong("customer_id"),
                                resultSet.getString("account_number"),
                                AccountType.valueOf(resultSet.getString("account_type")),
                                resultSet.getLong("balance"));
                        account.setAccountId(resultSet.getLong("account_id"));
                        accounts.add(account);
                    }
                }
            }
        }
        return accounts;
    }
}