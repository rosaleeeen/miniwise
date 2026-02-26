package com.rosaleens.miniwise.support.exception;

import java.util.UUID;

public class InsufficientFundsException extends RuntimeException {
    public InsufficientFundsException(UUID senderAccountId, long amountMinor) {
        super("insufficient funds: account " + senderAccountId + " cannot withdraw $" + (amountMinor / 10) + ".");
    }
}
