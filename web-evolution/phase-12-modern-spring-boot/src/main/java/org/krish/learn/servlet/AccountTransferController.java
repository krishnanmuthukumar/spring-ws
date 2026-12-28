package org.krish.learn.servlet;

import java.sql.SQLException;

import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** REST endpoint for transferring funds between accounts. */
@RestController
@RequestMapping("/api/transfers")
public class AccountTransferController {
    private final AccountTransferService accountTransferService;

    public AccountTransferController(AccountTransferService accountTransferService) {
        this.accountTransferService = accountTransferService;
    }

    /**
     * Transfers funds atomically and returns 204 when both balance updates commit.
     * Invalid input returns 400; data access failures return 500.
     */
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> transferFunds(@Valid @RequestBody AccountTransferForm request)
            throws SQLException {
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
}
