package com.rosaleens.miniwise.transfer.domain.service;

import com.rosaleens.miniwise.api.dto.TransferResult;

public record TransferOutcome(TransferResult transferResult, boolean created) {
}
