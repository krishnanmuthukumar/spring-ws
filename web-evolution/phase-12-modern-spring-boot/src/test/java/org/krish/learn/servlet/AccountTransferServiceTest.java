package org.krish.learn.servlet;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AccountTransferServiceTest {
    @Mock
    private AccountTransferRepo repository;

    @InjectMocks
    private AccountTransferService service;

    @Test
    void delegatesValidTransferAndReturnsRepositoryResult() {
        when(repository.transferFunds(7L, 1L, 2L, 100L, false)).thenReturn(true);

        assertTrue(service.transferFunds(7L, 1L, 2L, 100L, false));
        verify(repository).transferFunds(7L, 1L, 2L, 100L, false);
    }

    @Test
    void propagatesRepositoryRejection() {
        when(repository.transferFunds(7L, 1L, 2L, 100L, false)).thenReturn(false);

        assertFalse(service.transferFunds(7L, 1L, 2L, 100L, false));
    }

    @Test
    void rejectsInvalidIdsAmountAndSameAccountBeforeRepositoryCall() {
        assertThrows(IllegalArgumentException.class, () -> service.transferFunds(0L, 1L, 2L, 10L, false));
        assertThrows(IllegalArgumentException.class, () -> service.transferFunds(7L, 1L, 1L, 10L, false));
        assertThrows(IllegalArgumentException.class, () -> service.transferFunds(7L, 1L, 2L, 0L, false));
    }
}
