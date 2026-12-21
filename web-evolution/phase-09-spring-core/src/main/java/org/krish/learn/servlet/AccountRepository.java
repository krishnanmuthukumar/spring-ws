package org.krish.learn.servlet;
import java.util.List;
import java.sql.SQLException;

/**
 * AccountRepository
 */
public interface AccountRepository {

    Account insertAccount(Account account) throws IllegalStateException, SQLException;

    Account getAccountById(long accountId) throws IllegalStateException, SQLException;

    List<Account> getAccounts() throws IllegalStateException, SQLException;
    
}