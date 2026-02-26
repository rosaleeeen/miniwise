package com.rosaleens.miniwise.transfer.adapter.inbound;

import com.rosaleens.miniwise.api.dto.LedgerEntry;
import com.rosaleens.miniwise.api.dto.TransferRequest;
import com.rosaleens.miniwise.api.dto.TransferResult;
import com.rosaleens.miniwise.transfer.domain.service.TransferOutcome;
import com.rosaleens.miniwise.transfer.domain.service.TransferQueryService;
import com.rosaleens.miniwise.transfer.domain.service.TransferService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequiredArgsConstructor
public class TransferController {
    private final TransferService s;
    private final TransferQueryService tqs;

    @PostMapping("/api/v1/transfers")
    public ResponseEntity<TransferResult> transfer(@RequestHeader ("Idempotency-Key") UUID idemKey, @Valid @RequestBody TransferRequest r) {
        log.info("transfer_processing: idem={}  sender-account-id={}  receiver-account-id={}  amount-minor={}",
                idemKey, r.senderAccountId(), r.receiverAccountId(), r.amountMinor());

        TransferOutcome outcome = s.transfer(idemKey, r);

        HttpStatus status = outcome.created() ? HttpStatus.CREATED : HttpStatus.OK;

        return ResponseEntity.status(status).body(outcome.transferResult());
    }

    @GetMapping("/api/v1/transfers/{txnId}")
    public TransferResult getTransfer(@PathVariable UUID txnId) {
        return tqs.getTransferResultByTransactionId(txnId);
    }

    @GetMapping("/api/v1/accounts/{acctId}/balance")
    public long getBalance(@PathVariable UUID acctId) {
        return tqs.getAccountBalance(acctId);
    }

    @GetMapping("/api/v1/accounts/{acctId}/entries")
    public List<LedgerEntry> getEntries(@PathVariable UUID acctId) {
        return tqs.getAccountEntries(acctId);
    }
}
