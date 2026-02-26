package com.rosaleens.miniwise.transfer.domain.service;

import com.rosaleens.miniwise.AbstractIntegrationTest;
import com.rosaleens.miniwise.api.dto.TransferRequest;
import com.rosaleens.miniwise.api.dto.TransferResult;
import com.rosaleens.miniwise.transfer.adapter.outbound.persistence.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Testcontainers
@ActiveProfiles("test")
class TransferServiceTest extends AbstractIntegrationTest {

    @Autowired
    private TransferService transferService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void resetDb() {
        jdbcTemplate.execute("TRUNCATE TABLE accounts, transactions, entries, transfer_details RESTART IDENTITY CASCADE");
    }

    @Test
    void insertedTransactionCreatesNewTransactionResult() {

        String insertNewAccounts = "INSERT INTO accounts (id, owner_id, currency, kind, created_at, bal_minor) VALUES" +
                "('11111111-1111-1111-1111-111111111111', '22222222-2222-2222-2222-222222222222', 'GBP', 'USER', now(), 1000), " +
                "('33333333-3333-3333-3333-333333333333', '44444444-4444-4444-4444-444444444444', 'GBP', 'USER', now(), 0);";

        jdbcTemplate.update(insertNewAccounts);
        
        UUID idemKey = UUID.fromString("55555555-5555-5555-5555-555555555555");
        UUID transactionId = UUID.fromString("66666666-6666-6666-6666-666666666666");
        
        UUID senderAccountId = UUID.fromString("11111111-1111-1111-1111-111111111111");
        UUID receiverAccountId = UUID.fromString("33333333-3333-3333-3333-333333333333");

        UUID senderEntryId = UUID.fromString("77777777-7777-7777-7777-777777777777");
        UUID receiverEntryId = UUID.fromString("88888888-8888-8888-8888-888888888888");
        long amountMinor = 750;

        String kind = TransactionRepository.TransactionKind.TRANSFER.name();
        String status = TransactionRepository.TransactionStatus.PENDING.name();

        TransferRequest transferRequest = new TransferRequest(senderAccountId, receiverAccountId, amountMinor);

        TransferOutcome actualOutcome = transferService.transfer(idemKey, transferRequest);

        TransferResult expectedResult = new TransferResult(transactionId, TransactionRepository.TransactionStatus.POSTED, amountMinor);
        TransferOutcome expectedOutcome = new TransferOutcome(expectedResult, true);

        assertEquals(expectedOutcome, actualOutcome);
    }
}