package org.krish.learn.servlet;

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

/** REST endpoints for transfers and the account history those transfers create. */
@RestController
@RequestMapping("/api")
public class AccountTransferController {
    private final AccountTransferService accountTransferService;
    private final AccountService accountService;
    private final AccountTransactionService transactionService;

    public AccountTransferController(AccountTransferService accountTransferService,
            AccountService accountService, AccountTransactionService transactionService) {
        this.accountTransferService = accountTransferService;
        this.accountService = accountService;
        this.transactionService = transactionService;
    }

    /**
     * Transfers funds atomically and returns 204 when both balance updates commit.
     * Invalid input returns 400; data access failures return 500.
     */
    @PostMapping(value = "/transfers", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> transferFunds(@Valid @RequestBody AccountTransferForm request) {
        boolean transferred = accountTransferService.transferFunds(
                request.getCustomerId(),
                request.getFromAccountId(),
                request.getToAccountId(),
                request.getAmount(),
                false);

        if (!transferred) {
            throw new IllegalStateException("The transfer was not completed.");
        }
        return ResponseEntity.noContent().build();
    }

    /** Returns the chronological history written by successful transfers for one account. */
    @GetMapping(value = "/accounts/{accountId}/transactions", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<AccountTransactionResponse>> getAccountTransactions(
            @PathVariable long accountId) {
        if (accountId <= 0) {
            throw new IllegalArgumentException("Account ID must be positive.");
        }
        if (accountService.getAccountById(accountId) == null) {
            return ResponseEntity.notFound().build();
        }
        List<AccountTransactionResponse> history = transactionService.getAccountTransactions(accountId)
                .stream()
                .map(transaction -> new AccountTransactionResponse(transaction.getTransactionId(),
                        transaction.getAccountId(), transaction.getType(), transaction.getAmount(),
                        transaction.getTransactionDate()))
                .toList();
        return ResponseEntity.ok(history);
    }
}
