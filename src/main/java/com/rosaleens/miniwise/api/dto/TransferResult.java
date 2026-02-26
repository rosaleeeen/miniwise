package com.rosaleens.miniwise.api.dto;

import com.rosaleens.miniwise.transfer.adapter.outbound.persistence.TransactionRepository;

import java.util.UUID;

public record TransferResult(
        UUID txnId,
        TransactionRepository.TransactionStatus status,
        long amountMinor
) {}
