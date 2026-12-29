package org.krish.learn.servlet;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

/**
 * AccountService
 */
@Service
public class AccountService {

    
    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public Account getAccountById(long accountId) {
        return accountRepository.findById(accountId).orElse(null);
    }

    public List<Account> getAccounts() {
        return accountRepository.findAll();
    }

    public Optional<Account> insertAccount(Account account) {
        return Optional.of(accountRepository.save(account));
    }
}
