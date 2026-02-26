package com.rosaleens.miniwise.api.dto;

import java.time.Instant;
import java.util.UUID;

public record LedgerEntry(
        UUID ledgerId,
        UUID txnId,
        long amountMinor,
        Instant timeStamp
) {
}