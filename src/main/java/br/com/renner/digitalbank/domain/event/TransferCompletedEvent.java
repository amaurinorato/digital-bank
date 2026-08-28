package br.com.renner.digitalbank.domain.event;

import java.math.BigDecimal;
import java.time.Instant;

public record TransferCompletedEvent(
        Long sourceAccountId,
        Long destinationAccountId,
        String destinationAccountName,
        BigDecimal amount,
        Instant completedAt) { }
