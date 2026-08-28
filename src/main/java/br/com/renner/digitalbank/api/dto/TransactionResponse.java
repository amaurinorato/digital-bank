package br.com.renner.digitalbank.api.dto;
import br.com.renner.digitalbank.domain.Transaction;
import br.com.renner.digitalbank.domain.TransactionType;
import java.math.BigDecimal;
import java.time.Instant;
public record TransactionResponse(Long id, TransactionType type, BigDecimal amount, Instant occurredAt, String description) {
    public static TransactionResponse from(Transaction t) { return new TransactionResponse(t.getId(), t.getType(), t.getAmount(), t.getOccurredAt(), t.getDescription()); }
}
