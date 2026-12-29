package org.krish.learn.servlet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(AccountTransferRepository.class)
@Testcontainers(disabledWithoutDocker = true)
class PostgresRepositoryIntegrationTest {
    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private AccountTransferRepo transferRepository;

    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry properties) {
        properties.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        properties.add("spring.datasource.username", POSTGRES::getUsername);
        properties.add("spring.datasource.password", POSTGRES::getPassword);
    }

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void savesCustomerUsingTheFlywaySchema() {
        Customer saved = customerRepository.saveAndFlush(new Customer(
                "Ari", "Example", "ari-" + UUID.randomUUID() + "@example.test"));

        assertEquals(saved.getCustomerId(), customerRepository.findById(saved.getCustomerId()).orElseThrow().getCustomerId());
    }

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void transferCommitsBothBalanceChanges() {
        AccountPair pair = createAccountPair();

        transferRepository.transferFunds(pair.customerId(), pair.sourceId(), pair.destinationId(), 125L, false);

        assertEquals(875L, transferRepository.getAccountBalance(pair.sourceId()));
        assertEquals(625L, transferRepository.getAccountBalance(pair.destinationId()));
    }

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void failureAfterDebitRollsBackTheWholeTransfer() {
        AccountPair pair = createAccountPair();

        assertThrows(IllegalStateException.class, () -> transferRepository.transferFunds(
                pair.customerId(), pair.sourceId(), pair.destinationId(), 125L, true));
        assertEquals(1_000L, transferRepository.getAccountBalance(pair.sourceId()));
        assertEquals(500L, transferRepository.getAccountBalance(pair.destinationId()));
    }

    private AccountPair createAccountPair() {
        String suffix = UUID.randomUUID().toString().substring(0, 20);
        Customer customer = customerRepository.saveAndFlush(
                new Customer("Test", "Customer", "test-" + suffix + "@example.test"));
        Account source = accountRepository.saveAndFlush(
                new Account(customer.getCustomerId(), "source-" + suffix, AccountType.SAVINGS, 1_000L));
        Account destination = accountRepository.saveAndFlush(
                new Account(customer.getCustomerId(), "destination-" + suffix, AccountType.CURRENT, 500L));
        return new AccountPair(customer.getCustomerId(), source.getAccountId(), destination.getAccountId());
    }

    private record AccountPair(long customerId, long sourceId, long destinationId) { }
}
