package com.rosaleens.miniwise.transfer.domain.service;

import com.rosaleens.miniwise.transfer.adapter.outbound.persistence.AccountRepository;
import com.rosaleens.miniwise.transfer.adapter.outbound.persistence.EntryRepository;
import com.rosaleens.miniwise.transfer.adapter.outbound.persistence.TransactionRepository;
import com.rosaleens.miniwise.transfer.adapter.outbound.persistence.TransferDetailsRepository;
import com.rosaleens.miniwise.api.dto.ExistingTransaction;
import com.rosaleens.miniwise.api.dto.TransferDetails;
import com.rosaleens.miniwise.api.dto.TransferRequest;
import com.rosaleens.miniwise.api.dto.TransferResult;
import com.rosaleens.miniwise.support.exception.IdempotencyMismatchException;
import com.rosaleens.miniwise.support.exception.InsufficientFundsException;
import com.rosaleens.miniwise.support.exception.InvalidReceiverAccountException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
public class TransferService {
    private final AccountRepository ar;
    private final TransactionRepository tr;
    private final EntryRepository er;
    private final TransferDetailsRepository tdr;

    public TransferService(AccountRepository ar, TransactionRepository tr, EntryRepository er, TransferDetailsRepository tdr) {
        this.ar = ar;
        this.tr = tr;
        this.er = er;
        this.tdr = tdr;
    }

    @Transactional
    public TransferOutcome transfer (UUID idemKey, TransferRequest transferRequest) {
        // generated IDs
        UUID txnId = UUID.randomUUID();
        UUID senderEntryId = UUID.randomUUID();
        UUID receiverEntryId = UUID.randomUUID();

        // IDs from request
        UUID senderAccountId = transferRequest.senderAccountId();
        UUID receiverAccountId = transferRequest.receiverAccountId();
        long amountMinor = transferRequest.amountMinor();

        // constants
        String kind = TransactionRepository.TransactionKind.TRANSFER.name();
        String status = TransactionRepository.TransactionStatus.PENDING.name();


        // try INSERT header
        try {
            tr.insertNewTransaction(txnId, idemKey, status, kind);
            tdr.insertNewTransferDetails(txnId, senderAccountId, receiverAccountId, amountMinor);
        }
        // catch duplicate idemKey
        catch (DataIntegrityViolationException e) {
            ExistingTransaction existing = tr.loadPrevTransaction(idemKey);
            TransferDetails td = tdr.loadPrevTransactionDetails(existing.txnId());

            if (amountMinor != td.amountMinor() || !senderAccountId.equals(td.senderAccountId()) || !receiverAccountId.equals(td.receiverAccountId())) {
                throw new IdempotencyMismatchException(idemKey);
            }
            log.info("transfer_reloaded: idem={}  txn-id={}  status={}  amount-minor={}", idemKey, txnId, status, amountMinor);

            return new TransferOutcome(new TransferResult(existing.txnId(), existing.status(), td.amountMinor()), false);
        }

        if (ar.debitIfSufficientFunds(senderAccountId, amountMinor) == 0) {
            throw new InsufficientFundsException(senderAccountId, amountMinor);
        }

        if (ar.credit(receiverAccountId, amountMinor) == 0) {
            throw new InvalidReceiverAccountException(receiverAccountId);
        }

        er.addLedgerEntry(senderEntryId, senderAccountId, txnId, -amountMinor);
        er.addLedgerEntry(receiverEntryId, receiverAccountId, txnId, amountMinor);

        tr.updatePostedTransactionStatus(txnId);
        status = TransactionRepository.TransactionStatus.POSTED.name();
        log.info("transfer_completed: idem={}  txn-id={}  status={}  amount-minor={}", idemKey, txnId, status, amountMinor);

        return new TransferOutcome(new TransferResult(txnId, TransactionRepository.TransactionStatus.POSTED, amountMinor), true);
    }
}
