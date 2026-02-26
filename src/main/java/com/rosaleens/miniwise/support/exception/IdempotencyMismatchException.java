package com.rosaleens.miniwise.support.exception;

import lombok.extern.slf4j.Slf4j;

import java.util.UUID;

@Slf4j
public class IdempotencyMismatchException extends RuntimeException {
    public IdempotencyMismatchException(UUID idemKey) {
        super("idempotency mismatch: " + idemKey);
    }
}
