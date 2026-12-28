package org.krish.learn.servlet;

import java.sql.SQLException;
import java.util.List;

import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Spring MVC endpoints showing JSP views alongside JSON responses. */
@Controller
@RequestMapping("/api/accounts")
public class AccountController {
    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }


    /**
     * JSON create route, used to demonstrate @ControllerAdvice validation
     * errors.
     */
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<AccountResponse> createAccountJson(@Valid @RequestBody AccountForm form)
            throws SQLException {
        Account account = new Account(form.getCustomerId(), form.getAccountNumber(),
                form.getAccountType(), form.getBalance());
        AccountResponse insertedAccount = toResponse(accountService.insertAccount(account).get());
        return ResponseEntity.status(201).body(insertedAccount);
    }

    /** JSON collection: GET /accounts/api */
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public List<AccountResponse> accountsJson() throws SQLException {
        return accountService.getAccounts().stream().map(a -> toResponse(a)).toList();
    }

    /** JSON item: GET /accounts/api/123 */
    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<AccountResponse> accountJson(@PathVariable("id") long id) throws SQLException {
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
