package br.com.renner.digitalbank.api.dto;
import java.math.BigDecimal;
import java.time.Instant;
public record TransferResponse(Long sourceAccountId, Long destinationAccountId, BigDecimal amount, Instant completedAt) { }
