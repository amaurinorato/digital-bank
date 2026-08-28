package br.com.renner.digitalbank.repository;

import br.com.renner.digitalbank.domain.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByAccountIdOrderByOccurredAtDesc(Long accountId);
}
