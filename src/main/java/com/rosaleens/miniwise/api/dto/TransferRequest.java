package com.rosaleens.miniwise.api.dto;

import com.rosaleens.miniwise.support.exception.InvalidReceiverAccountException;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.UUID;

public record TransferRequest(
   @NotNull
   UUID senderAccountId,

   @NotNull
   UUID receiverAccountId,

   @Positive
   long amountMinor
) {
    public TransferRequest {
        if (senderAccountId.equals(receiverAccountId)) {
            throw new InvalidReceiverAccountException(receiverAccountId);
        }
    }
}
