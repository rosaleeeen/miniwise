package com.rosaleens.miniwise.transfer.domain.service;

import com.rosaleens.miniwise.api.dto.LedgerEntry;
import com.rosaleens.miniwise.api.dto.TransferResult;
import com.rosaleens.miniwise.transfer.adapter.outbound.persistence.AccountRepository;
import com.rosaleens.miniwise.transfer.adapter.outbound.persistence.EntryRepository;
import com.rosaleens.miniwise.transfer.adapter.outbound.persistence.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TransferQueryService {
    private final AccountRepository ar;
    private final TransactionRepository tr;
    private final EntryRepository er;

    public TransferResult getTransferResultByTransactionId(UUID txnId) {
        return tr.getTransferResultByTransactionId(txnId);
    }

    public long getAccountBalance(UUID acctId) {
        return ar.retrieveBalance(acctId);
    }

    public List<LedgerEntry> getAccountEntries(UUID acctId) {
        return er.retrieveAccountLedger(acctId);
    }
}
