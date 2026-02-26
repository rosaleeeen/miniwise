package com.rosaleens.miniwise.support.exception;

import java.util.UUID;

public class InvalidReceiverAccountException extends RuntimeException {
    public InvalidReceiverAccountException(UUID receiverAccountId) {
        super("invalid receiver account id: " + receiverAccountId + ".");
    }
}
