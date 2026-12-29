package org.krish.learn.servlet;

import java.net.URI;
import java.util.List;

import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/** REST endpoints for account resources. */
@RestController
@RequestMapping("/api/accounts")
public class AccountController {
    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<AccountResponse> createAccount(@Valid @RequestBody AccountForm form) {
        Account account = new Account(form.getCustomerId(), form.getAccountNumber(),
                form.getAccountType(), form.getBalance());
        Account created = accountService.insertAccount(account).orElseThrow();
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getAccountId())
                .toUri();
        return ResponseEntity.created(location).body(toResponse(created));
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public List<AccountResponse> getAccounts() {
        return accountService.getAccounts().stream().map(this::toResponse).toList();
    }

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<AccountResponse> getAccount(@PathVariable long id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Account ID must be positive.");
        }
        Account account = accountService.getAccountById(id);
        return account == null
                ? ResponseEntity.notFound().build()
                : ResponseEntity.ok(toResponse(account));
    }

    private AccountResponse toResponse(Account account) {
        return new AccountResponse(
                account.getAccountId(),
                account.getCustomerId(),
                account.getAccountNumber(),
                account.getAccountType(),
                account.getBalance());
    }
}
