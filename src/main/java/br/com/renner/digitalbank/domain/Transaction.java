package br.com.renner.digitalbank.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "transactions")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Transaction {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) private Account account;
    @Column(nullable = false) @Enumerated(EnumType.STRING) private TransactionType type;
    @Column(nullable = false, precision = 19, scale = 2) private BigDecimal amount;
    @Column(nullable = false) private Instant occurredAt;
    @Column(nullable = false) private String description;

    public Transaction(Account account, TransactionType type, BigDecimal amount, String description) {
        this.account = account; this.type = type; this.amount = amount; this.description = description; this.occurredAt = Instant.now();
    }
}
