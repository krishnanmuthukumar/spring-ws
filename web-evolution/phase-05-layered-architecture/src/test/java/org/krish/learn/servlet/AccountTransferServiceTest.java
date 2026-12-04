package org.krish.learn.servlet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.SQLException;

import org.junit.jupiter.api.Test;

class AccountTransferServiceTest {

    @Test
    void transfersFundsAndPassesCustomerIdToRepository() throws Exception {
        long[] transfer = new long[4];
        AccountTransferRepository repository = new AccountTransferRepository() {
            @Override
            public boolean transferFunds(long customerId, long fromId, long toId, long amount,
                    String failAfterDebit) {
                transfer[0] = customerId;
                transfer[1] = fromId;
                transfer[2] = toId;
                transfer[3] = amount;
                return true;
            }
        };

        boolean result = new AccountTransferService(repository).transferFunds(7L, 1L, 2L, 100L, "false");

        assertTrue(result);
        assertEquals(7L, transfer[0]);
        assertEquals(1L, transfer[1]);
        assertEquals(2L, transfer[2]);
        assertEquals(100L, transfer[3]);
    }

    @Test
    void rejectsTransferWhenRepositoryReportsCustomerDoesNotOwnSource() {
        AccountTransferRepository repository = new AccountTransferRepository() {
            @Override
            public boolean transferFunds(long customerId, long fromId, long toId, long amount,
                    String failAfterDebit) {
                throw new IllegalArgumentException("Source account does not belong to the customer.");
            }
        };

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new AccountTransferService(repository).transferFunds(8L, 1L, 2L, 100L, "false"));

        assertEquals("Source account does not belong to the customer.", exception.getMessage());
    }

    @Test
    void propagatesInsufficientFundsFailureFromRepository() {
        AccountTransferRepository repository = new AccountTransferRepository() {
            @Override
            public boolean transferFunds(long customerId, long fromId, long toId, long amount,
                    String failAfterDebit) throws SQLException {
                throw new SQLException("Account balance is not sufficient to initiate transfer.");
            }
        };

        SQLException exception = assertThrows(SQLException.class,
                () -> new AccountTransferService(repository).transferFunds(7L, 1L, 2L, 100L, "false"));

        assertEquals("Account balance is not sufficient to initiate transfer.", exception.getMessage());
    }

    @Test
    void rejectsNonPositiveCustomerAndAccountIdsAndAmount() {
        AccountTransferService service = new AccountTransferService(new AccountTransferRepository());

        assertThrows(IllegalArgumentException.class, () -> service.transferFunds(0L, 1L, 2L, 100L, "false"));
        assertThrows(IllegalArgumentException.class, () -> service.transferFunds(7L, 0L, 2L, 100L, "false"));
        assertThrows(IllegalArgumentException.class, () -> service.transferFunds(7L, 1L, -2L, 100L, "false"));
        assertThrows(IllegalArgumentException.class, () -> service.transferFunds(7L, 1L, 2L, 0L, "false"));
    }

    @Test
    void rejectsTransferToSameAccount() {
        AccountTransferService service = new AccountTransferService(new AccountTransferRepository());

        assertThrows(IllegalArgumentException.class, () -> service.transferFunds(7L, 1L, 1L, 100L, "false"));
    }

    @Test
    void returnsAccountBalanceFromRepository() throws Exception {
        AccountTransferRepository repository = new AccountTransferRepository() {
            @Override
            public Long getAccountBalance(long accountId) {
                return 1000L;
            }
        };

        Long balance = new AccountTransferService(repository).getAccountBalance(1L);

        assertEquals(1000L, balance);
    }
}
