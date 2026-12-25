package org.krish.learn.servlet;

import java.sql.SQLException;
import java.util.List;

import org.springframework.stereotype.Service;

/**
 * AccountService
 */
@Service
public class AccountService {

    
    AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public Account getAccountById(long accountId) throws SQLException, IllegalStateException {
        return accountRepository.getAccountById(accountId);
    }

    public List<Account> getAccounts() throws SQLException, IllegalStateException {
        return accountRepository.getAccounts();
    }

    public void insertAccount(Account account) throws SQLException, IllegalStateException {
        accountRepository.insertAccount(account);
    }
}