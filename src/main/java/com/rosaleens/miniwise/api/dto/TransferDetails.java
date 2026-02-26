package com.rosaleens.miniwise.api.dto;

import java.util.UUID;

public record TransferDetails(
        UUID txnId,
        UUID senderAccountId,
        UUID receiverAccountId,
        long amountMinor
) {}
